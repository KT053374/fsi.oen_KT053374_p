//package com.cerner.fsi.oen.plugin.step.xds.retrieve;
//
//import static org.junit.Assert.assertEquals;
//import static org.mockito.Mockito.verify;
//
//import java.io.FileNotFoundException;
//import java.io.IOException;
//
//import org.apache.commons.io.IOUtils;
//import org.apache.log4j.Appender;
//import org.apache.log4j.Level;
//import org.apache.log4j.LogManager;
//import org.apache.log4j.Logger;
//import org.apache.log4j.spi.LoggingEvent;
//import org.junit.After;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Captor;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//
//import com.cerner.fsi.common.constant.camm.ContentTypeKey;
//import com.cerner.fsi.oen.model.event.OpenEngineException;
//import com.cerner.fsi.oen.model.message.MessageContext;
//import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
//import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
//import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
//import com.cerner.fsi.xds.common.retrievedoc.XDSDocument.DocumentState;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations = "/spring/oen-plugin-step-xds-test.xml")
//public class XdsValidateDocumentStepTest
//{
//   // FIXME should be a retrieve XML.
//   private static final String DOCUMENT_RETRIEVE_RESPONSE_XML = "RegistryStoredQueryResponse.xml";
//   private XdsValidateDocumentStep testStep;
//   private static final String DOCUMENT_HASHSIZE = "a34b5f491555594120eb53f94a37c17bf98fbf1c";
//   private static final long DOCUMENT_SIZE = 8892;
//
//   private Logger logger;
//   @Mock
//   private Appender mockAppender;
//   @Captor
//   private ArgumentCaptor<LoggingEvent> captorLoggingEvent;
//
//   @Before
//   public void setUp() throws Exception
//   {
//      MockitoAnnotations.initMocks(this);
//      testStep = new XdsValidateDocumentStep();
//      logger = LogManager.getLogger(XdsValidateDocumentStep.class);
//      logger.addAppender(mockAppender);
//      logger.setLevel(Level.WARN);
//   }
//
//   @After
//   public void tearDown()
//   {
//      LogManager.getLogger(XdsValidateDocumentStep.class).removeAppender(mockAppender);
//   }
//
//   @Test
//   public void testHandleEvent_NoValidateHashOrSize() throws OpenEngineException, InterruptedException, FileNotFoundException,
//         IOException
//   {
//      testStep.setValidateHash(false);
//      testStep.setValidateSize(false);
//      XDSDocument document = responseDocument(null, 0);
//
//      // verify that document has been validated successfully.
//      Assert.assertEquals(DocumentState.VALIDATED, document.getState());
//   }
//
//   @Test
//   public void testHandleEvent_WithValidatedHashTrueAndWithNullHash() throws OpenEngineException, InterruptedException
//   {
//      testStep.setValidateHash(true);
//      testStep.setValidateSize(false);
//      XDSDocument document = responseDocument(null, 0);
//
//      // verify that document has been validated successfully.
//      Assert.assertEquals(DocumentState.VALIDATED, document.getState());
//
//      verify(mockAppender).doAppend(captorLoggingEvent.capture());
//      LoggingEvent loggingEvent = captorLoggingEvent.getValue();
//
//      assertEquals(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.no_document_hash", document.getHash()),
//            loggingEvent.getRenderedMessage());
//   }
//
//   @Test
//   public void testHandleEvent_WithHashValidatedHashTrueAndWithHashNegativeOne() throws OpenEngineException, InterruptedException
//   {
//      testStep.setValidateHash(true);
//      testStep.setValidateSize(false);
//      XDSDocument document = responseDocument("-1", 0);
//
//      // verify that document has been validated successfully.
//      Assert.assertEquals(DocumentState.VALIDATED, document.getState());
//
//      verify(mockAppender).doAppend(captorLoggingEvent.capture());
//      LoggingEvent loggingEvent = captorLoggingEvent.getValue();
//
//      assertEquals(OenXdsStepI18n.get("oen.step.xds.validate_size.warn.no_document_hash", document.getHash()),
//            loggingEvent.getRenderedMessage());
//   }
//
//   @Test
//   public void testHandleEvent_WithValidatedSize() throws OpenEngineException, InterruptedException
//   {
//      testStep.setValidateSize(true);
//      testStep.setValidateHash(false);
//      XDSDocument document = responseDocument(null, 0);
//
//      verify(mockAppender).doAppend(captorLoggingEvent.capture());
//      LoggingEvent loggingEvent = captorLoggingEvent.getValue();
//
//      Assert.assertEquals(DocumentState.VALIDATED, document.getState());
//      assertEquals(loggingEvent.getRenderedMessage(),
//            OenXdsStepI18n.get("oen.step.xds.validate_size.warn.no_document_size", document.getUniqueId()));
//   }
//
//   @Test
//   public void testHandleEvent_WithValidatedSizeAndHashBeingValid() throws OpenEngineException, InterruptedException
//   {
//
//      XDSDocument document = responseDocument(DOCUMENT_HASHSIZE, DOCUMENT_SIZE);
//      Assert.assertEquals(DocumentState.VALIDATED, document.getState());
//   }
//
//   private XDSDocument responseDocument(String hashValue, long size) throws OpenEngineException, InterruptedException
//   {
//      byte[] xmlContent = loadXDSDocument(DOCUMENT_RETRIEVE_RESPONSE_XML);
//
//      MessageContext context = new MessageContextTestHelper.FlowMessageContextBuilder().build();
//
//      XDSDocument document = new XDSDocument();
//      document.setDocument(xmlContent);
//      document.setContentTypeKey(ContentTypeKey.XDOC_CDA.name());
//      document.setHash(hashValue);
//      document.setSize(size);
//
//      // verify that current document state is not set.(default to QUERIED)
//      Assert.assertEquals(DocumentState.QUERIED, document.getState());
//
//      XdsMessageLevelDocumentEvent event = new XdsDocumentArchivedEvent(context, document);
//
//      testStep.handleEvent(event);
//      return document;
//   }
//
//   private static byte[] loadXDSDocument(String path)
//   {
//      try
//      {
//         return IOUtils.toByteArray(XdsValidateDocumentStepTest.class.getClassLoader().getResource(path));
//      }
//      catch (IOException e)
//      {
//         throw new RuntimeException(e);
//      }
//   }
//}
