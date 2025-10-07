package com.cerner.fsi.oen.test.xds;

import ihe.iti.xds_b._2007.RetrieveDocumentSetRequestType;

import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import oasis.names.tc.ebxml_regrep.xsd.query._3.AdhocQueryRequest;

import org.hl7.v3.PRPAIN201309UV02;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.context.ContextConfiguration;

import com.cerner.common.codes.uid.CodeUIDAssistant;
import com.cerner.fsi.common.constants.datamap.ErrorReltnParentEntityName;
import com.cerner.fsi.common.constants.datamap.SiCodeSetEnum;
import com.cerner.fsi.common.constants.query.SiQueryPersonReltnQueryStatusEnum;
import com.cerner.fsi.common.dataaccess.SiOIDDataAccessManager;
import com.cerner.fsi.common.dataaccess.SiQueryPersonReltnAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiOIDList;
import com.cerner.fsi.common.dataaccess.object.SiQueryPersonReltn;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.test.xds.service.DocumentRegistryServiceImpl;
import com.cerner.fsi.oen.test.xds.service.DocumentRepositoryServiceImpl;
import com.cerner.fsi.oen.test.xds.service.PIXManagerServiceImpl;
import com.cerner.fsi.oen.test.xds.util.XdsTestUtils;
import com.cerner.fsi.xds.common.XDSCompositeValueObject;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSCode;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSMetaDataTestHelper;
import com.cerner.fsi.xds.common.metadata.query.XDSDocumentEntryStatus;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQuery;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQueryIdentifier;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQueryParamName;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
import com.cerner.mid.core.ContributorSystemMID;
import com.cerner.mid.person.PersonMID;
import com.cerner.mid.user.UserMID;
import com.cerner.msvc.testing.code.assisted.InboundCodeValueAliasAssistant;
import com.cerner.msvc.testing.code.maintainer.CodeValueBuilder;
import com.cerner.msvc.testing.code.maintainer.CodeValueMaintainer;
import com.cerner.msvc.testing.code.type.CodeHelper;
import com.cerner.system.code.CodeDirectory;
import com.cerner.system.code.CodeUID;
import com.cerner.system.util.ImmutableDate;

@ContextConfiguration(locations = { "/spring/oen-test-xds.xml", "/spring/oen-test-xds-cxf-registry.xml",
      "/spring/oen-test-xds-cxf-repository.xml", "/spring/oen-test-xds-cxf-pix-manager.xml" })
public class XdsRegistryStoredQueryTest extends BaseXdsTest
{
   private static final String TEMPLATE_INPUT_FILE_NAME_QUERY = "oen-test-xds-query-template-input.xml";

   private static final String TEMPLATE_INPUT_FILE_NAME_RETRIEVE = "oen-test-xds-retrieve-template-input.xml";

   private static final String TEST_CHANNEL_NAME_QUERY = "TestXdsRegistryStoredQueryOutbound";

   private static final String TEST_CHANNEL_NAME_RETRIEVE = "TestXdsRetrieveOutbound";

   private static final String ATTACHMENT_NAME = "/small.txt";

   private long siXdocQueryPersonReltnId;

   @Override
   protected String[] getTemplateInputFileNames()
   {
      return new String[] { TEMPLATE_INPUT_FILE_NAME_QUERY, TEMPLATE_INPUT_FILE_NAME_RETRIEVE, TEMPLATE_INPUT_FILE_NAME_PIX };
   }

   @Override
   protected String getPrimaryTestChannelName()
   {
      return TEST_CHANNEL_NAME_QUERY;
   }

   @Override
   protected String[] getInvolvedChannelNames()
   {
      return new String[] { TEST_CHANNEL_NAME_QUERY, TEST_CHANNEL_NAME_RETRIEVE, TEST_CHANNEL_NAME_PIX };
   }

   @Before
   @Override
   public void setUp() throws Exception
   {
      assertOid(OID_IHE);
      assertOid(OID_LOINC);

      ensureInboundAliases();

      super.setUp();

      siXdocQueryPersonReltnId = insertParentSiXdocQueryPersonReltn();
   }

   @After
   @Override
   public void tearDown() throws Exception
   {
      deleteSiXdocQueryPersonReltn();

      siXdocQueryPersonReltnId = 0;

      super.tearDown();
   }

   @Test
   @Ignore
   public void testSuccessfulRegistryStoredQueryWithoutPIX() throws Exception
   {
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 1))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 0, 1, 2 }, 0));
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { 0, 1, 2 }, 0, 0, "text/xml", ATTACHMENT_NAME));

      enqueueMessage(createXDSQuerySet(TEST_PATIENT_IDENTIFIER, true));

      countDownMessages(new String[] { TEST_CHANNEL_NAME_QUERY, TEST_CHANNEL_NAME_RETRIEVE });

      // Verify that PIX was never called, the registry was called twice (once per query), and
      // the repository was called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService(), Mockito.never()).pixManagerPRPAIN201309UV02(
            Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(2)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.SUCCESS);
      assertNoSiErrorReltns();
   }

   @Test
   public void testSuccessfulRegistryStoredQueryWithoutRetrieve() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 1))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 0, 1, 2 }, 0));

      enqueueMessage(createXDSQuerySet(null, false));

      countDownMessages(new String[] { TEST_CHANNEL_NAME_PIX, TEST_CHANNEL_NAME_QUERY });

      // Verify that the PIX Manager was called once, the registry was called twice (once per
      // query), and the repository was never called.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(2)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.never()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.SUCCESS);
      assertNoSiErrorReltns();
   }

   @Test
   public void testSuccessfulRegistryStoredQueryWithPIXSuccess() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 1))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 0, 1, 2 }, 0));
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { 0, 1, 2 }, 0, 0, "text/xml", ATTACHMENT_NAME));

      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages();

      // Verify that the PIX Manager was called once, the registry was called twice (once per
      // query), and the repository was called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(2)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.SUCCESS);
      assertNoSiErrorReltns();
   }

   @Test
   public void testSuccessiveSuccessfulRegistryStoredQueryWithPIXSuccess() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 1))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 0, 1, 2 }, 0));
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { 0, 1, 2 }, 0, 0, "text/xml", ATTACHMENT_NAME));

      enqueueMessage(createXDSQuerySet(null, true));
      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages(2);

      // Verify that the PIX Manager was called twice, the registry was called four times (once per
      // query), but the repository was only called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService(), Mockito.times(2)).pixManagerPRPAIN201309UV02(
            Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(4)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.SUCCESS);
      assertNoSiErrorReltns();
   }

   @Test
   public void testSuccessfulRegistryStoredQueryWithMultipleHomeCommunities() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 3))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 0 }, 1))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 1 }, 2))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 2 }, 0));
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { 0, 1, 2 }, 0, 0, "text/xml", ATTACHMENT_NAME));

      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages();

      // Verify that the PIX Manager was called once, the registry was called four times (once for
      // the FindDocuments and three times for the GetDocumentsAndAssociations per each unique home
      // community id), and the repository was called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(4)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.SUCCESS);
      assertNoSiErrorReltns();
   }

   @Test
   public void testSuccessfulRegistryStoredQueryWithNoDocuments() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(0, 0));

      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages(new String[] { TEST_CHANNEL_NAME_PIX, TEST_CHANNEL_NAME_QUERY });

      // Verify that the PIX Manager was called once, the registry was called once (for the
      // FindDocuments, but no GetDocumentsAndAssociations since no documents will be returned), and
      // the repository was never called.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService()).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.never()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.SUCCESS);
      assertNoSiErrorReltns();
   }

   @Test
   public void testRegistryStoredQueryRetryErrorWithPIXSuccess() throws Exception
   {
      // PIX service will return a successful query response when called and the registry service
      // will return an XDSRegistryError, which is by default subscribed to retry steps. A
      // subsequent call to the registry service will return a successful response.
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFailedRegistryQueryResponse("XDSRegistryError"))
            .thenReturn(XdsTestUtils.createFailedRegistryQueryResponse("XDSRegistryError"))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 1))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 0, 1, 2 }, 0));
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { 0, 1, 2 }, 0, 0, "text/xml", ATTACHMENT_NAME));

      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages();

      // Verify that the PIX Manager was called once, the registry was called four times (once per
      // query and twice for the retries of the first query), and the repository was called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(4)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.SUCCESS);
      assertSiErrorReltns(new String[] { "XDSRegistryError", "XDSRegistryError" });
   }

   @Test
   public void testRegistryStoredQueryFailureWithPIXSuccess() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFailedRegistryQueryResponse("XDSRegistryMetadataError"));

      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages(new String[] { TEST_CHANNEL_NAME_PIX, TEST_CHANNEL_NAME_QUERY });

      // Verify that the PIX Manager and Registry Stored Query were called once each, and the
      // document repository was never called.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService()).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.never()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.FAILURE);
      assertSiErrorReltns(new String[] { "XDSRegistryMetadataError" });
   }

   @Test
   public void testRegistryStoredQueryFailureWithPIXFailure() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createFailedPixManagerQueryResponse());

      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages(new String[] { TEST_CHANNEL_NAME_PIX, TEST_CHANNEL_NAME_QUERY });

      // Verify that the PIX Manager was called once, but the other services were never called.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.never()).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.never()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.FAILURE);
      assertSiErrorReltns(new String[] { "QRY_INCMPLT_PARAMS" });
   }

   @Test
   public void testRegistryStoredQueryPartialSuccessWithPIXSuccess() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 1))
            .thenReturn(
                  XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(new int[] { 0, 1, 2 }, 0,
                        XdsEbXmlSchemaConstants.RESPONSE_STATUS_TYPE_PARTIAL_SUCCESS, "XDSRegistryError"));
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { 0, 1, 2 }, 0, 0, "text/xml", ATTACHMENT_NAME));

      enqueueMessage(createXDSQuerySet(null, true));

      countDownMessages();

      // Verify that the PIX Manager was called once, the registry was called twice (once per
      // query), and the repository was called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(2)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS);
      assertSiErrorReltns(new String[] { "XDSRegistryError" });
   }

   // Vish's test
   @Test
   public void testPartialSuccessWhenMissingRequiredFieldsRegistryStoredQueryWithoutRetrieve() throws Exception
   {
      XDSDocumentEntry[] documentEntries = new XDSDocumentEntry[] { XDSMetaDataTestHelper.createXDSDocumentEntry(null),
            XDSMetaDataTestHelper.createXDSDocumentEntry(null), XDSMetaDataTestHelper.createXDSDocumentEntry(null) };

      // first document entry should have event code and person id
      documentEntries[0].setEntryUUID("0");
      documentEntries[0].setUniqueId("0");
      documentEntries[0].setEventCodeList(Collections.singletonList(XDSMetaDataTestHelper.createXDSMetaDataCode("test",
            "testScheme", "testDisplay")));
      documentEntries[0].setPatientId(TEST_PATIENT_IDENTIFIER);

      // second document entry should have a missing format code.
      documentEntries[1].setEntryUUID("1");
      documentEntries[1].setUniqueId("1");
      documentEntries[1].setFormatCode(null);

      // last document entry should have a missing type code display but a valid format code.
      XDSCode typeCode = XDSMetaDataTestHelper.createXDSMetaDataCode("34104-0", "2.16.840.1.113883.6.1", null);
      XDSCode formatCode = XDSMetaDataTestHelper.createXDSMetaDataCode("urn:ihe:pcc:xphr:2007", "1.3.6.1.4.1.19376.1.2.3",
            "Exchange of Personal Health Records");
      documentEntries[2].setEntryUUID("2");
      documentEntries[2].setUniqueId("2");
      documentEntries[2].setTypeCode(typeCode);
      documentEntries[2].setFormatCode(formatCode);

      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegistryStoredQuery(Mockito.any(AdhocQueryRequest.class)))
            .thenReturn(XdsTestUtils.createFindDocumentsQueryResponse(3, 1))
            .thenReturn(XdsTestUtils.createGetDocumentsAndAssociationsQueryResponse(documentEntries));

      enqueueMessage(createXDSQuerySet(null, false));

      countDownMessages(new String[] { TEST_CHANNEL_NAME_PIX, TEST_CHANNEL_NAME_QUERY });

      // Verify that the PIX Manager was called once, the registry was called twice (once per
      // query), and the repository was never called.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(2)).documentRegistryRegistryStoredQuery(
            Mockito.any(AdhocQueryRequest.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.never()).documentRepositoryRetrieveDocumentSet(
            Mockito.any(RetrieveDocumentSetRequestType.class));

      assertQueryStatus(SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS);
      assertSiErrorReltns(new String[] { "DOC_META_TRLT_INCMPLT", "DOC_META_TRLT_INCMPLT", "DOC_META_TRLT_INCMPLT",
            "DOC_META_TRLT_INCMPLT", "DOC_META_TRLT_INCMPLT", "DOC_META_TRLT_INCMPLT" });
   }

   // TODO
   // @Test
   public void testPIXChannelRerouteOnWriteException() throws Exception
   {
      oenCoreTestUtils.mockWriteException("comchannel://" + TEST_CHANNEL_NAME_PIX + "/out");
      testSuccessfulRegistryStoredQueryWithPIXSuccess();
   }

   // TODO
   // @Test
   public void testRetrieveChannelRerouteOnWriteException() throws Exception
   {
      oenCoreTestUtils.mockWriteException("comchannel://" + TEST_CHANNEL_NAME_RETRIEVE + "/out");
      testSuccessfulRegistryStoredQueryWithPIXSuccess();
   }

   @Override
   protected void enqueueMessage(XDSValueObject valueObject) throws QueueException, IOException
   {
      Map<String, Serializable> headers = new HashMap<String, Serializable>();
      headers.put("oen.contributor_system_cd", TEST_CONTRIBUTOR_SYSTEM_CD);
      headers.put("oen.person_id", TEST_PERSON_ID);
      headers.put("oen.xds.si_xdoc_query_person_reltn_id", siXdocQueryPersonReltnId);
      headers.put("oen.hl7v3.transmission.receiver.roots", "9.9.9.9");
      headers.put("oen.hl7v3.transmission.receiver.telecoms", "http://test.com");
      headers.put("oen.hl7v3.transmission.sender.root", "8.8.8.8");
      headers.put("oen.xds.affinity_domain_oid", "1.2.3.4");

      super.enqueueMessage(headers, valueObject);
   }

   protected XDSCompositeValueObject createXDSQuerySet(String patientIdentifier, boolean retrieve)
   {
      List<XDSValueObject> valueObjects = new ArrayList<XDSValueObject>();

      // With no patient identifier, a PIX request will be needed.
      if (patientIdentifier == null)
      {
         valueObjects.add(createXDSPIXV3QueryRequest());
      }

      XDSRegistryQuery findDocumentsQuery = new XDSRegistryQuery();
      findDocumentsQuery.setReferencesOnly(true);
      findDocumentsQuery.setQueryIdentifier(XDSRegistryQueryIdentifier.FIND_DOCUMENTS);
      findDocumentsQuery.addQueryParam(XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_PATIENT_ID, patientIdentifier);
      findDocumentsQuery.addQueryParam(XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_STATUS,
            XDSDocumentEntryStatus.APPROVED.getUrn());

      XDSRegistryQuery getDocumentsAndAssociations = new XDSRegistryQuery();
      getDocumentsAndAssociations.setQueryIdentifier(XDSRegistryQueryIdentifier.GET_DOCUMENTS_AND_ASSOCIATIONS);
      getDocumentsAndAssociations.addQueryParam(XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_ENTRY_UUID, null);

      valueObjects.add(findDocumentsQuery);
      valueObjects.add(getDocumentsAndAssociations);

      if (retrieve)
      {
         valueObjects.add(new XDSRetrieveDocumentSet());
      }

      XDSCompositeValueObject querySet = new XDSCompositeValueObject();
      querySet.setValueObjects(valueObjects.toArray(new XDSValueObject[0]));

      return querySet;
   }

   private void assertQueryStatus(SiQueryPersonReltnQueryStatusEnum queryStatus)
   {
      final CodeUID queryStatusCode = new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.QueryStatusCode_4002658.getCodeSet())
            .getCode(queryStatus.getCdfMeaning())
            .getId());

      Assert.assertEquals(
            queryStatusCode.getValue(),
            ((BigDecimal) jdbcUtils.jdbcQuery(
                  "select query_status_cd from si_xdoc_query_person_reltn where si_xdoc_query_person_reltn_id = ?",
                  siXdocQueryPersonReltnId)
                  .get(0)
                  .get("QUERY_STATUS_CD")).intValue());
   }

   private void ensureInboundAliases()
   {
      InboundCodeValueAliasAssistant inboundCodeValueAliasAssistant = new InboundCodeValueAliasAssistant(TEST_DOMAIN);
      CodeValueMaintainer codeValueMaintainer = new CodeValueMaintainer(TEST_DOMAIN);

      // LOINC (34108-1) on codeset 72
      CodeUID loincContributorSourceCd = CodeHelper.getCodeUID(TEST_DOMAIN, 73, "LOINC");
      CodeUID eventCode = CodeUIDAssistant.newCodeUID(
            TEST_DOMAIN,
            codeValueMaintainer.createCodeValue(CodeValueBuilder.getBuilder(TEST_DOMAIN)
                  .withCodeSet((int) SiCodeSetEnum.EventCode_72.getCodeSet())
                  .withCDFMeaning(CDF_EVENT_72)));

      inboundCodeValueAliasAssistant.ensureCodeValueAlias(eventCode, XDS_TYPECODE_LOINC, loincContributorSourceCd);

      // IHE (urn:ihe:pcc:xphr:2007) on codeset 4002390
      CodeUID iheContributorSourceCd = CodeHelper.getCodeUID(TEST_DOMAIN, 73, "IHE");
      CodeUID outputContentTypeCode = CodeUIDAssistant.newCodeUID(
            TEST_DOMAIN,
            codeValueMaintainer.createCodeValue(CodeValueBuilder.getBuilder(TEST_DOMAIN)
                  .withCodeSet((int) SiCodeSetEnum.OutputContentType_4002390.getCodeSet())
                  .withCDFMeaning(CDF_OUTPUT_CONTENT_TYPE_4002390)));

      inboundCodeValueAliasAssistant.ensureCodeValueAlias(outputContentTypeCode, XDS_TYPECODE_LOINC, iheContributorSourceCd);
   }

   private void assertOid(String oid)
   {
      SiOIDDataAccessManager siOIDDataAccessManager = SiOIDDataAccessManager.getManager(TEST_DOMAIN);

      SiOIDList siOIDList = siOIDDataAccessManager.getOIDList(oid);
      Assert.assertNotNull("OID " + oid + " was not found.", siOIDList);
   }

   private void assertNoSiErrorReltns()
   {
      assertSiErrorReltns(new String[0]);
   }

   private void assertSiErrorReltns(String[] errorCodes)
   {
      assertSiErrorReltns(errorCodes, ErrorReltnParentEntityName.SI_XDOC_QUERY_PERSON_RELTN, siXdocQueryPersonReltnId);
   }

   private void deleteSiXdocQueryPersonReltn()
   {
      if (siXdocQueryPersonReltnId > 0)
      {
         jdbcUtils.jdbcUpdate("delete from si_xdoc_query_person_reltn where parent_query_prsn_reltn_id = ?",
               siXdocQueryPersonReltnId);
         jdbcUtils.jdbcUpdate("delete from si_xdoc_query_person_reltn where si_xdoc_query_person_reltn_id = ?",
               siXdocQueryPersonReltnId);
      }
   }

   private long insertParentSiXdocQueryPersonReltn()
   {
      CodeUID queryingStatusCode = new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.QueryStatusCode_4002658.getCodeSet())
            .getCode(SiQueryPersonReltnQueryStatusEnum.QUERYING.getCdfMeaning())
            .getId());

      SiQueryPersonReltnAccessManager siQueryPersonReltnAccessManager = SiQueryPersonReltnAccessManager.getManager(TEST_DOMAIN);

      SiQueryPersonReltn siQueryPersonReltn = new SiQueryPersonReltn(ContributorSystemMID.create(TEST_DOMAIN,
            TEST_CONTRIBUTOR_SYSTEM_CD), PersonMID.create(TEST_DOMAIN, TEST_PERSON_ID));
      siQueryPersonReltn.setMessageType("QueryForDocuments");
      siQueryPersonReltn.setQueryStatusCode(queryingStatusCode);
      siQueryPersonReltn.setQueryStartDate(new ImmutableDate());
      siQueryPersonReltn.setUserMID(UserMID.create(TEST_DOMAIN, 1));

      return siQueryPersonReltnAccessManager.writeSiQueryPersonReltn(siQueryPersonReltn);
   }
}