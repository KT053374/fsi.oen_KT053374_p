package com.cerner.fsi.oen.plugin.step.xds.error;

import com.cerner.fsi.common.dataaccess.SiErrorReltnDataAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiErrorObject;
import com.cerner.fsi.oen.common.header.millennium.MillenniumXdocMessageHeaderConstants;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3MessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3NegativeQueryResponseTranslatedException;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryConstants;
import com.cerner.fsi.oen.plugin.step.xds.metadata.XdsMetadataException;
import com.cerner.fsi.oen.plugin.step.xds.metadata.XdsTranslateMetadataException;
import com.cerner.fsi.oen.plugin.step.xds.pix.XdsPixManagerQueryResponseException;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.XdsCorruptDocumentException;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.XdsDocumentException;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.XdsMessageLevelDocumentException;
import com.cerner.fsi.oen.plugin.step.xds.transform.XdsTransformException;
import com.cerner.fsi.oen.plugin.step.xml.InvalidXmlNamespaceException;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlAcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlMessageHeaderConstants;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.internal.matchers.CapturingMatcher;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.HashMap;
import java.util.Map;

import static com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants.XdsQueryMessageHeaderConstants;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-xds-test.xml")
public class XdsErrorLogStepTest extends BaseStep
        implements MillenniumXdocMessageHeaderConstants, EbXmlMessageHeaderConstants, XdsQueryMessageHeaderConstants, Hl7v3MessageHeaderConstants
{
    private final static int INDEX_ZERO_OF_SI_ERROR_OBJECT = 0;
    private final static int INDEX_ONE_OF_SI_ERROR_OBJECT = 1;
    private final static int INDEX_TWO_OF_SI_ERROR_OBJECT = 2;
    private final static int INDEX_THREE_OF_SI_ERROR_OBJECT = 3;
    private final static int INDEX_FOUR_OF_SI_ERROR_OBJECT = 4;
    private final static String ERROR_CODES_NF = "NF";
    private final static String ERROR_CODES_QE = "QE";
    private final static String ERROR_CODES_OK = "OK";
    private final static String ERROR_CODES_LENGTH_LESS_THAN_50
            = "0123456789";
    private final static String ERROR_CODES_LENGTH_EQUALS_50
            = "01234567890123456789012345678901234567890123456789";
    private final static String ERROR_CODES_LENGTH_EQUALS_60
            = "012345678901234567890123456789012345678901234567890123456789";
    private final static String ERROR_CODES_LENGTH_EQUALS_100
            = "01234567890123456789012345678901234567890123456789" +
            "01234567890123456789012345678901234567890123456789";
    private final static String ERROR_CODES_EMPTY = " ";
    private final static String ERROR_CODES_GEN_MSG_ERR = "GEN_PROC_ERR";
    private final static String ERROR_TEXT_INSTANCE_ONE = "error_text_1";
    private final static String ERROR_TEXT_INSTANCE_TWO = "error_text_2";
    private final static String ERROR_TEXT_INSTANCE_THREE = "error_text_3";
    private final static String ERROR_TEXT_INSTANCE_FOUR  = "error_text_4";
    private final static String ERROR_TEXT_INSTANCE_FIVE = "error_text_5";
    private final static String ERROR_TEXT_INSTANCE_SIX = "No match found";
    private final static String ERROR_TEXT_INSTANCE_SEVEN = "Query parameter error";
    private final static Number siXdocQueryPersonReltnId = 999999999;

    private SiErrorReltnDataAccessManager mockErrorReltnDataAccessManager;
    private XdsErrorLogStep spyStep;
    private final Map<String, Object> messageHeaders = new HashMap<>();
    private final CapturingMatcher<SiErrorObject> capturingMatcherSiErrorObject = new CapturingMatcher<>();

    @Before
    public void setUp()
    {
        mockErrorReltnDataAccessManager = Mockito.mock(SiErrorReltnDataAccessManager.class);

        Mockito.when(mockErrorReltnDataAccessManager.writeSiErrorReltn
                (Mockito.argThat(capturingMatcherSiErrorObject)))
                .thenReturn(888888L);
    }

    @Test
    public void testLoggingErrorsWithVariousErrorCodes() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        MessageLevelEvent mockEbXmlAcknowledgmentReceivedEvent = Mockito.mock(EbXmlAcknowledgmentReceivedEvent.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);

        Mockito.when(mockEbXmlAcknowledgmentReceivedEvent.getMessageContext())
                .thenReturn(mockMessageContext);

        //MessageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //errorCodes and errorMessages setting
        String[] errorCodes = {ERROR_CODES_LENGTH_LESS_THAN_50, ERROR_CODES_LENGTH_EQUALS_50,
                ERROR_CODES_LENGTH_EQUALS_60, ERROR_CODES_LENGTH_EQUALS_100, ERROR_CODES_EMPTY};
        
        Mockito.when(mockMessageHeaders.get(EbXmlMessageHeaderConstants.MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES))
                .thenReturn((errorCodes));

        String[] errorMessages = {ERROR_TEXT_INSTANCE_ONE, ERROR_TEXT_INSTANCE_TWO,
                ERROR_TEXT_INSTANCE_THREE, ERROR_TEXT_INSTANCE_FOUR, ERROR_TEXT_INSTANCE_FIVE};
        
        Mockito.when(mockMessageHeaders.get(EbXmlMessageHeaderConstants.MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODE_CONTEXTS))
                .thenReturn((errorMessages));

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockEbXmlAcknowledgmentReceivedEvent.getOenContext()).thenReturn(mockOenContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockEbXmlAcknowledgmentReceivedEvent);

        spyStep.handleEvent(mockEbXmlAcknowledgmentReceivedEvent);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_LESS_THAN_50, ERROR_TEXT_INSTANCE_ONE, INDEX_ZERO_OF_SI_ERROR_OBJECT);
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_TWO, INDEX_ONE_OF_SI_ERROR_OBJECT);
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_THREE, INDEX_TWO_OF_SI_ERROR_OBJECT);
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_FOUR, INDEX_THREE_OF_SI_ERROR_OBJECT);
        validateErrorCodeText(ERROR_CODES_EMPTY, ERROR_TEXT_INSTANCE_FIVE, INDEX_FOUR_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingXdsTransformErrors() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        XdsTransformException mockXdsTransformException = Mockito.mock(XdsTransformException.class);

        FlowMessageContext mockMessageContext = Mockito.mock(FlowMessageContext.class);

        Mockito.when(mockXdsTransformException.getMessageContext())
                .thenReturn((mockMessageContext));

        //MessageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);

        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        messageHeaders.put(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID, 12345L);

        //errorCodes and errorMessages setting
        Mockito.when((mockXdsTransformException)
                .getRootCauseErrorMnemonic()).
                thenReturn(ERROR_CODES_LENGTH_LESS_THAN_50);

        Mockito.when((mockXdsTransformException)
                .getMessage())
                .thenReturn(ERROR_TEXT_INSTANCE_ONE);

        Mockito.when(mockXdsTransformException.getMessageContext())
                .thenReturn(mockMessageContext);

        // XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockXdsTransformException);

        spyStep.handleEvent(mockXdsTransformException);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_LESS_THAN_50, ERROR_TEXT_INSTANCE_ONE, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingEbXmlErrors() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        MessageLevelEvent mockEbXmlAcknowledgmentReceivedEvent = Mockito.mock(EbXmlAcknowledgmentReceivedEvent.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);

        Mockito.when(mockEbXmlAcknowledgmentReceivedEvent.getMessageContext())
                .thenReturn(mockMessageContext);

        //MessageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //errorCodes and errorMessages setting
        String[] errorCodes = {ERROR_CODES_LENGTH_EQUALS_100, ERROR_CODES_LENGTH_EQUALS_50,
                ERROR_CODES_LENGTH_LESS_THAN_50};
        
        Mockito.when(mockMessageHeaders.get(EbXmlMessageHeaderConstants.MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES))
                .thenReturn((errorCodes));

        String[] errorMessages = {ERROR_TEXT_INSTANCE_ONE, ERROR_TEXT_INSTANCE_TWO, ERROR_TEXT_INSTANCE_THREE};
        
        Mockito.when(mockMessageHeaders.get(EbXmlMessageHeaderConstants.MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODE_CONTEXTS))
                .thenReturn((errorMessages));

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockEbXmlAcknowledgmentReceivedEvent.getOenContext()).thenReturn(mockOenContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockEbXmlAcknowledgmentReceivedEvent);

        spyStep.handleEvent(mockEbXmlAcknowledgmentReceivedEvent);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_ONE, INDEX_ZERO_OF_SI_ERROR_OBJECT);
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_TWO, INDEX_ONE_OF_SI_ERROR_OBJECT);
        validateErrorCodeText(ERROR_CODES_LENGTH_LESS_THAN_50, ERROR_TEXT_INSTANCE_THREE, INDEX_TWO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingHl7v3ErrorsWithNullAckDetailTexts() throws OpenEngineException, InterruptedException 
    {
        //Event mocking
        MessageLevelEvent mockHl7v3NegativeQueryResponseTranslatedException = Mockito.mock(Hl7v3NegativeQueryResponseTranslatedException.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);
        Mockito.when(mockHl7v3NegativeQueryResponseTranslatedException.getMessageContext())
                .thenReturn(mockMessageContext);

        //messageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //ackDetailCodes/ackDetailTexts/ackDetailLocations  mocking
        String[] ackDetailCodes = {"ackDetailCodes 1"};
        String[] ackDetailTexts = null;
        String[] ackDetailLocations = {"ackDetailLocations 1"};

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_CODES))
                .thenReturn(ackDetailCodes);

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_TEXTS))
                .thenReturn(ackDetailTexts);

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_LOCATIONS))
                .thenReturn(ackDetailLocations);

        Mockito.when(((Hl7v3NegativeQueryResponseTranslatedException) mockHl7v3NegativeQueryResponseTranslatedException)
                .getResponseCode())
                .thenReturn(Hl7v3QueryConstants.QUERY_RESPONSE_CODE_NF);

        Mockito.when(((Hl7v3NegativeQueryResponseTranslatedException) mockHl7v3NegativeQueryResponseTranslatedException)
                .getDisposition())
                .thenReturn(ERROR_TEXT_INSTANCE_SIX);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockHl7v3NegativeQueryResponseTranslatedException.getOenContext()).thenReturn(mockOenContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockHl7v3NegativeQueryResponseTranslatedException);

        spyStep.handleEvent(mockHl7v3NegativeQueryResponseTranslatedException);

        //Validating
        validateErrorCodeText(ERROR_CODES_NF, ERROR_TEXT_INSTANCE_SIX, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingHl7v3ErrorsWithNullAckDetailLocations() throws OpenEngineException, InterruptedException 
    {
        //Event mocking
        MessageLevelEvent mockHl7v3NegativeQueryResponseTranslatedException = Mockito.mock(Hl7v3NegativeQueryResponseTranslatedException.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);

        Mockito.when(mockHl7v3NegativeQueryResponseTranslatedException.getMessageContext())
                .thenReturn(mockMessageContext);

        //messageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //ackDetailCodes/ackDetailTexts/ackDetailLocations  mocking
        String[] ackDetailCodes = {"ackDetailCodes 1"};
        String[] ackDetailTexts = {"ackDetailTexts 1"};
        String[] ackDetailLocations = null;
        
        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_CODES))
                .thenReturn(ackDetailCodes);

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_TEXTS))
                .thenReturn(ackDetailTexts);

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_LOCATIONS))
                .thenReturn(ackDetailLocations);

        Mockito.when(((Hl7v3NegativeQueryResponseTranslatedException) mockHl7v3NegativeQueryResponseTranslatedException)
                .getResponseCode())
                .thenReturn(Hl7v3QueryConstants.QUERY_RESPONSE_CODE_QE);

        Mockito.when(((Hl7v3NegativeQueryResponseTranslatedException) mockHl7v3NegativeQueryResponseTranslatedException)
                .getDisposition())
                .thenReturn(ERROR_TEXT_INSTANCE_SIX);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockHl7v3NegativeQueryResponseTranslatedException.getOenContext()).thenReturn(mockOenContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockHl7v3NegativeQueryResponseTranslatedException);

        spyStep.handleEvent(mockHl7v3NegativeQueryResponseTranslatedException);

        //Validating
        validateErrorCodeText(ERROR_CODES_QE, ERROR_TEXT_INSTANCE_SEVEN, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingHl7v3Errors() throws OpenEngineException, InterruptedException 
    {
        //Event mocking
        MessageLevelEvent mockHl7v3NegativeQueryResponseTranslatedException = Mockito.mock(Hl7v3NegativeQueryResponseTranslatedException.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);
        Mockito.when(mockHl7v3NegativeQueryResponseTranslatedException.getMessageContext())
                .thenReturn(mockMessageContext);

        //messageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //ackDetailCodes/ackDetailTexts/ackDetailLocations  mocking
        String[] ackDetailCodes = {"ackDetailCodes 1", "ackDetailCodes  2"};
        String[] ackDetailTexts = {"ackDetailTexts 1", "ackDetailTexts 2"};
        String[] ackDetailLocations = {"ackDetailLocations 1", "ackDetailLocations 2"};

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_CODES))
                .thenReturn(ackDetailCodes);

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_TEXTS))
                .thenReturn(ackDetailTexts);

        Mockito.when(mockMessageHeaders.get(Hl7v3MessageHeaderConstants.MESSAGE_HEADER_HL7V3_ACKNOWLEDGMENT_DETAIL_LOCATIONS))
                .thenReturn(ackDetailLocations);

        Mockito.when(((Hl7v3NegativeQueryResponseTranslatedException) mockHl7v3NegativeQueryResponseTranslatedException)
                .getResponseCode())
                .thenReturn(ERROR_CODES_OK);

        Mockito.when(((Hl7v3NegativeQueryResponseTranslatedException) mockHl7v3NegativeQueryResponseTranslatedException)
                .getDisposition())
                .thenReturn(null);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockHl7v3NegativeQueryResponseTranslatedException.getOenContext()).thenReturn(mockOenContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockHl7v3NegativeQueryResponseTranslatedException);

        spyStep.handleEvent(mockHl7v3NegativeQueryResponseTranslatedException);

        //Validating
        validateErrorCodeText(ERROR_CODES_OK, null, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingPixResponseErrors() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        MessageLevelEvent mockXdsPixManagerQueryResponseException = Mockito.mock(XdsPixManagerQueryResponseException.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);

        Mockito.when(mockXdsPixManagerQueryResponseException.getMessageContext())
                .thenReturn(mockMessageContext);

        //MessageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //errorCodes and errorMessages setting
        Mockito.when(((XdsPixManagerQueryResponseException) (mockXdsPixManagerQueryResponseException)).getRootCauseErrorMnemonic()).
                thenReturn(ERROR_CODES_LENGTH_LESS_THAN_50);

        Mockito.when(((XdsPixManagerQueryResponseException) (mockXdsPixManagerQueryResponseException)).getMessage())
                .thenReturn(ERROR_TEXT_INSTANCE_ONE);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockXdsPixManagerQueryResponseException);

        spyStep.handleEvent(mockXdsPixManagerQueryResponseException);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_LESS_THAN_50, ERROR_TEXT_INSTANCE_ONE, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingTranslateMetadataErrors() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        MessageLevelEvent mockXdsTranslateMetadataException = Mockito.mock(XdsTranslateMetadataException.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);

        Mockito.when(mockXdsTranslateMetadataException.getMessageContext())
                .thenReturn(mockMessageContext);

        //MessageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //errorCodes and errorMessages setting
        Mockito.when(((XdsTranslateMetadataException) (mockXdsTranslateMetadataException)).getRootCauseErrorMnemonic())
                .thenReturn(ERROR_CODES_LENGTH_EQUALS_60);
        Mockito.when(((XdsTranslateMetadataException) (mockXdsTranslateMetadataException)).getMessage())
                .thenReturn(ERROR_TEXT_INSTANCE_ONE);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockXdsTranslateMetadataException.getOenContext()).thenReturn(mockOenContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockXdsTranslateMetadataException);

        spyStep.handleEvent(mockXdsTranslateMetadataException);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_ONE, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingMetadataErrors() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        MessageLevelEvent mockXdsMetadataException = Mockito.mock(XdsMetadataException.class);

        AckMessageContext mockMessageContext = Mockito.mock(AckMessageContext.class);

        Mockito.when(mockXdsMetadataException.getMessageContext()).thenReturn(mockMessageContext);

        //MessageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);
        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //errorCodes and errorMessages setting
        Mockito.when(((XdsMetadataException) (mockXdsMetadataException)).getRootCauseErrorMnemonic())
                .thenReturn(ERROR_CODES_LENGTH_EQUALS_50);

        Mockito.when(((XdsMetadataException) (mockXdsMetadataException)).getMessage())
                .thenReturn(ERROR_TEXT_INSTANCE_ONE);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockXdsMetadataException.getOenContext()).thenReturn(mockOenContext);

        // XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockXdsMetadataException);

        spyStep.handleEvent(mockXdsMetadataException);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_ONE, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingDocumentErrors() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        XdsMessageLevelDocumentException mockXdsMessageLevelDocumentException
                = Mockito.mock(XdsMessageLevelDocumentException.class);

        //Document mocking
        XDSDocument xDSDocument = Mockito.mock(XDSDocument.class);
        Mockito.when(mockXdsMessageLevelDocumentException.getDocument()).thenReturn(xDSDocument);

        Mockito.when(xDSDocument.getSiXdocMetadataId()).thenReturn(2019010129L);

        //errorCodes and errorMessages setting
        Mockito.when(((XdsDocumentException) mockXdsMessageLevelDocumentException)
                .getRootCauseErrorMnemonic()).
                thenReturn(ERROR_CODES_LENGTH_EQUALS_60);

        Mockito.when(((XdsDocumentException) mockXdsMessageLevelDocumentException)
                .getMessage())
                .thenReturn(ERROR_TEXT_INSTANCE_FOUR);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockXdsMessageLevelDocumentException.getOenContext()).thenReturn(mockOenContext);

        //MessageContext mocking
        FlowMessageContext mockMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder()
                .headers(messageHeaders)
                .build();

        Mockito.when(mockXdsMessageLevelDocumentException.getMessageContext())
                .thenReturn(mockMessageContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockXdsMessageLevelDocumentException);

        spyStep.handleEvent(mockXdsMessageLevelDocumentException);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_EQUALS_50, ERROR_TEXT_INSTANCE_FOUR, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingXDSOnDemandDocumentErrors() throws OpenEngineException, InterruptedException
    {
        //Event mocking
        XdsCorruptDocumentException mockXdsCorruptDocumentException
                = Mockito.mock(XdsCorruptDocumentException.class);

        //Document mocking
        XDSOnDemandDocument xdsOnDemandDocument = Mockito.mock(XDSOnDemandDocument.class);
        Mockito.when(mockXdsCorruptDocumentException.getDocument()).thenReturn(xdsOnDemandDocument);

        Mockito.when(xdsOnDemandDocument.getInstanceSiXdocMetadataId()).thenReturn(777888999L);

        //errorCodes and errorMessages setting
        Mockito.when(((XdsDocumentException) mockXdsCorruptDocumentException)
                .getRootCauseErrorMnemonic()).
                thenReturn(ERROR_CODES_LENGTH_LESS_THAN_50);

        Mockito.when(((XdsDocumentException) mockXdsCorruptDocumentException)
                .getMessage())
                .thenReturn(ERROR_TEXT_INSTANCE_FOUR);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockXdsCorruptDocumentException.getOenContext()).thenReturn(mockOenContext);

        //MessageContext mocking
        FlowMessageContext mockMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder()
                .headers(messageHeaders)
                .build();

        Mockito.when(mockXdsCorruptDocumentException.getMessageContext())
                .thenReturn(mockMessageContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockXdsCorruptDocumentException);

        spyStep.handleEvent(mockXdsCorruptDocumentException);

        //Validating
        validateErrorCodeText(ERROR_CODES_LENGTH_LESS_THAN_50, ERROR_TEXT_INSTANCE_FOUR, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    @Test
    public void testLoggingGeneralErrors() throws OpenEngineException, InterruptedException 
    {   
        //Event mocking
        InvalidXmlNamespaceException mockInvalidXmlNamespaceException =
                Mockito.mock(InvalidXmlNamespaceException.class);

        FlowMessageContext mockMessageContext = Mockito.mock(FlowMessageContext.class);

        Mockito.when(mockInvalidXmlNamespaceException.getMessageContext())
                .thenReturn((mockMessageContext));

        //MessageHeaders mocking
        MessageHeaders mockMessageHeaders = Mockito.mock(MessageHeaders.class);

        Mockito.when(mockMessageContext.getMessageHeaders()).thenReturn(mockMessageHeaders);

        Mockito.when(mockMessageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID))
                .thenReturn(siXdocQueryPersonReltnId);

        //errorCodes and errorMessages setting
        Mockito.when(mockMessageHeaders.get(EbXmlMessageHeaderConstants.MESSAGE_HEADER_EBXML_RESPONSE_ERROR_CODES))
                .thenReturn((ERROR_CODES_LENGTH_EQUALS_60));

        Mockito.when(mockInvalidXmlNamespaceException.getMessage()).thenReturn(ERROR_TEXT_INSTANCE_FOUR);

        //OenContext mocking
        OenContext mockOenContext = Mockito.mock(OenContext.class);
        Mockito.when(mockInvalidXmlNamespaceException.getOenContext()).thenReturn(mockOenContext);

        //XdsErrorLogStep spy
        spyStep = Mockito.spy(new XdsErrorLogStep());

        Mockito.doReturn(mockErrorReltnDataAccessManager).when(spyStep)
                .getSiErrorReltnDataAccessManager(mockInvalidXmlNamespaceException);

        spyStep.handleEvent(mockInvalidXmlNamespaceException);

        //Validating
        validateErrorCodeText(ERROR_CODES_GEN_MSG_ERR, ERROR_TEXT_INSTANCE_FOUR, INDEX_ZERO_OF_SI_ERROR_OBJECT);
    }

    private void validateErrorCodeText(String expectedErrorCode, String expectedErrorText, int indexOfErrorObject)
    {
        SiErrorObject capturedSiErrorObject = capturingMatcherSiErrorObject.getAllValues().get(indexOfErrorObject);
        Assert.assertNotNull(capturedSiErrorObject);
        Assert.assertEquals(expectedErrorCode, capturedSiErrorObject.getErrorCode());
        Assert.assertEquals(expectedErrorText, capturedSiErrorObject.getErrorText());
    }
}