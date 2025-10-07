package com.cerner.fsi.oen.test.xds;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;
import ihe.iti.xds_b._2007.RetrieveDocumentSetRequestType;

import java.io.IOException;
import java.io.Serializable;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.context.ContextConfiguration;

import com.cerner.fsi.common.constants.datamap.DocumentActionStatusEnum;
import com.cerner.fsi.common.constants.datamap.DocumentRetrievalStatusEnum;
import com.cerner.fsi.common.constants.datamap.ErrorReltnParentEntityName;
import com.cerner.fsi.common.constants.datamap.SiCodeSetEnum;
import com.cerner.fsi.common.dataaccess.object.SiErrorObject;
import com.cerner.fsi.document.metadata.SiXDocMetadataDataAccessManager;
import com.cerner.fsi.document.metadata.access.SiXDocMetadataFullCriteria;
import com.cerner.fsi.document.metadata.object.SiXDocMetadataFull;
import com.cerner.fsi.document.metadata.object.SiXDocMetadataIds;
import com.cerner.fsi.document.metadata.object.XDSDocumentEntryType;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertionSet;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsDateInRangeAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsEqualAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsOptionallyValuedAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsValuedAssertion;
import com.cerner.fsi.oen.common.util.JUnit4AssertionUtils;
import com.cerner.fsi.oen.common.util.ReflectionUtils;
import com.cerner.fsi.oen.plugin.step.xds.retrieve.XdsCorruptDocumentException;
import com.cerner.fsi.oen.queue.model.QueueException;
import com.cerner.fsi.oen.test.xds.service.DocumentRepositoryServiceImpl;
import com.cerner.fsi.oen.test.xds.util.XdsTestUtils;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSCode;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSOnDemandDocument;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
import com.cerner.mid.person.PersonMID;
import com.cerner.system.code.CodeDirectory;
import com.cerner.system.code.CodeUID;
import com.cerner.system.util.ImmutableDate;

@ContextConfiguration(locations = { "/spring/oen-test-xds.xml", "/spring/oen-test-xds-cxf-repository.xml" })
public class XdsRetrieveDocumentSetTest extends BaseXdsTest
{
   protected static final String TEMPLATE_INPUT_FILE_NAME = "oen-test-xds-retrieve-template-input.xml";

   protected static final String TEST_CHANNEL_NAME_RETRIEVE = "TestXdsRetrieveOutbound";

   public static final String CDA_ATTACHMENT_NAME = "/cda_example.xml";

   public static final String CDA_TRUNCATED_ATTACHMENT_NAME = "/cda_truncated.xml";

   // same as cda_example but signals to call corruptDocument method
   public static final String CDA_CORRUPT_ATTACHMENT_NAME = "/cda_corrupt.xml";

   public static final String CDA_WRAPPED_ATTACHMENT_NAME = "/cda_wrapped.xml";

   protected static final String CONTENT_TYPE_XDOC_CDA = "XDOC_CDA";

   protected static final String CONTENT_TYPE_XDOC_NONCDA = "XDOC_NONCDA";

   protected static final String CONTENT_TYPE_EMBEDDED = "EMBEDDED";

   protected static final String MOCK_MEDIA_OBJECT_ID = "mockmediaid";

   private CodeUID failedRetrieveStatusCode;

   private CodeUID pdfOutputContentTypeCode;

   @Before
   public void initCodeValues()
   {
      failedRetrieveStatusCode = new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.DocumentRetrievalStatus_4002660.getCodeSet())
            .getCode(DocumentRetrievalStatusEnum.FAILED_RETR.getCdfMeaning())
            .getId());

      pdfOutputContentTypeCode = new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.DocumentFormat_23.getCodeSet())
            .getCode("PDF")
            .getId());
   }

   @Before
   @Override
   public void setUp() throws Exception
   {
      super.setUp();

      deleteSiXdocMetadata();
      assertEmptySiXdocMetadata();
   }

   @After
   public void tearDown() throws Exception
   {
      super.tearDown();

      deleteSiXdocMetadata();
   }

   @Override
   protected String[] getTemplateInputFileNames()
   {
      return new String[] { TEMPLATE_INPUT_FILE_NAME };
   }

   @Override
   protected String getPrimaryTestChannelName()
   {
      return TEST_CHANNEL_NAME_RETRIEVE;
   }

   @Override
   protected String[] getInvolvedChannelNames()
   {
      return new String[] { TEST_CHANNEL_NAME_RETRIEVE };
   }

   @Test
   public void testSuccessfulRetrieveSingleCDADocument() throws Exception
   {
      new RetrieveQueriedDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .homeCommunityId(0)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 100 }))
      {
      }.run();
   }

   @Test
   public void testSuccessiveSuccessfulRetrieveSingleCDADocument_SameDocuments_Filtered() throws Exception
   {
      new RetrieveQueriedDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .homeCommunityId(0)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 100 }))
      {
         protected void run(XDSRetrieveDocumentSet queriedDocumentSet) throws Exception
         {
            // Enqueue same document set twice.
            enqueueMessage(queriedDocumentSet);
            enqueueMessage(queriedDocumentSet);

            countDownMessages(2);
         }

         protected void assertServices()
         {
            // Only one retrieval occurred, not two, because the second attempt was filtered.
            Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class));
         }

      }.run();
   }

   @Test
   public void testSuccessiveSuccessfulRetrieveSingleCDADocument_SameDocuments_AfterValidationFailure() throws Exception
   {
      new RetrieveQueriedDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .homeCommunityId(0)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 100 }))
      {
         public void mockServices()
         {
            // All attempts for first document set are truncated.
            Mockito.when(
                  DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                        Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
                  XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                        "text/xml", new String[] { CDA_TRUNCATED_ATTACHMENT_NAME }),
                  XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                        "text/xml", new String[] { CDA_TRUNCATED_ATTACHMENT_NAME }),
                  XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                        "text/xml", new String[] { CDA_TRUNCATED_ATTACHMENT_NAME }),

                  // Attempt using second document set should be successful.
                  XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                        "text/xml", new String[] { CDA_ATTACHMENT_NAME }));
         }

         protected void run(XDSRetrieveDocumentSet queriedDocumentSet) throws Exception
         {
            // Enqueue same document set twice.
            enqueueMessage(queriedDocumentSet);
            enqueueMessage(queriedDocumentSet);

            countDownMessages(2);
         }

         protected void prepareExpectedMetadata(SiXDocMetadataFull expectedSiXDocMetadata)
         {
            expectedSiXDocMetadata.setDocRetrErr(new SiErrorObjectsBuilder().parentEntityName(
                  ErrorReltnParentEntityName.SI_XDOC_METADATA)
                  .parentEntityId(expectedSiXDocMetadata.getSiXDocMetadataId())
                  // 3 failed attempts
                  .errorCodes(new String[] { //
                        XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR, //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR, //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR })
                  .create());
         }

         protected void assertServices()
         {
            // One one retrieval occurred, not two, because the second attempt was filtered.
            Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.times(4)).documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class));
         }

      }.run();
   }

   @Test
   public void testSuccessfulRetrieveMultipleCDADocuments() throws Exception
   {
      new RetrieveQueriedDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .homeCommunityId(0)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 100, 101, 102 }))
      {
      }.run();
   }

   @Test
   public void testFailureRetrieveMultipleCDADocuments() throws Exception
   {
      new RetrieveQueriedDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .homeCommunityId(0)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 100, 101, 102 }))
      {
         public void mockServices()
         {
            Mockito.when(
                  DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                        Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
                  XdsTestUtils.createFailedRetrieveDocumentSetResponse(new String[] { //
                  "XDSRepositoryError", //
                        "XDSRepositoryError", //
                        "XDSRepositoryError" }));
         }

         protected void prepareExpectedMetadata(SiXDocMetadataFull expectedSiXDocMetadata)
         {
            String[] errors = new String[21];
            Arrays.fill(errors, "XDSRepositoryError");

            // Failed Retrieve status.
            setFailedRetrieve(expectedSiXDocMetadata);
            expectedSiXDocMetadata.setDocRetrErr(new SiErrorObjectsBuilder().parentEntityName(
                  ErrorReltnParentEntityName.SI_XDOC_METADATA)
                  .parentEntityId(expectedSiXDocMetadata.getSiXDocMetadataId())
                  // 21 failed attempts
                  .errorCodes(errors)
                  .create());
         }

         protected void assertServices()
         {
            // Retries 21 times (1 try + 20 retries).
            Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.times(21))
                  .documentRepositoryRetrieveDocumentSet(Mockito.any(RetrieveDocumentSetRequestType.class));
         }

      }.run();
   }

   @Test
   public void testSuccessfulReprocessFailedRetrieveMultipleCDADocuments() throws Exception
   {
      new RetrieveQueriedOnDemandDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .newUniqueIds(new int[] { -1, 1001, -1, -1 })
            .homeCommunityId(0)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 100, 101, 102, 103 }))
      {
         @Override
         public void mockServices()
         {
            Mockito.when(
            // Four documents are to be processed, 2 are successful and 2 corrupt.
                  DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                        Mockito.any(RetrieveDocumentSetRequestType.class)))
                  .thenReturn(
                        XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                              newUniqueIds, null, "text/xml", new String[] { //
                              // unique id 100 successful on first attempt
                                    CDA_ATTACHMENT_NAME,
                                    // unique id 101 (new unique 1001) truncated on-demand
                                    CDA_TRUNCATED_ATTACHMENT_NAME,
                                    // unique id 102 truncated stable
                                    CDA_TRUNCATED_ATTACHMENT_NAME,
                                    // unique id 103 successful on first attempt
                                    CDA_ATTACHMENT_NAME }))
                  // Two documents will reprocess, 1 more is successful.
                  .thenReturn(
                        XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { uniqueIds[1], uniqueIds[2] },
                              homeCommunityId, repoUniqueId, new int[] { newUniqueIds[1], newUniqueIds[2] }, null, "text/xml",
                              new String[] { //
                              CDA_ATTACHMENT_NAME, // unique id 101 successful on second attempt
                                    CDA_CORRUPT_ATTACHMENT_NAME // was truncated, now corrupt
                              }))
                  // One final document will reprocess and is successful.
                  .thenReturn(
                        XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { uniqueIds[2] }, homeCommunityId,
                              repoUniqueId, new int[] { newUniqueIds[2] }, null, "text/xml", new String[] { //
                              CDA_ATTACHMENT_NAME // unique id 102 successful on third attempt
                              }));
         }

         protected List<SiXDocMetadataFull> prepareExpectedMetadata(XDSRetrieveDocumentSet queriedDocumentSet,
               List<SiXDocMetadataFull> queriedSiXDocMetadata)
         {
            List<SiXDocMetadataFull> expectedMetadata = super.prepareExpectedMetadata(queriedDocumentSet, queriedSiXDocMetadata);

            // unique id 100 successful on first attempt
            expectedMetadata.get(0).setDocRetrErr(null);

            // unique id 101 successful on second attempt
            expectedMetadata.get(1).setDocRetrErr(
                  new SiErrorObjectsBuilder().parentEntityName(ErrorReltnParentEntityName.SI_XDOC_METADATA) //
                        .parentEntityId(expectedMetadata.get(1).getSiXDocMetadataId())
                        // one failed attempt
                        .errorCodes(new String[] { //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR })
                        .create());

            // unique id 102 successful after third attempt
            expectedMetadata.get(2).setDocRetrErr(
                  new SiErrorObjectsBuilder().parentEntityName(ErrorReltnParentEntityName.SI_XDOC_METADATA) //
                        .parentEntityId(expectedMetadata.get(2).getSiXDocMetadataId())
                        // two failed attempts; first truncation then corruption
                        .errorCodes(new String[] { //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR,
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_HASH_ERR })
                        .create());

            // unique id 103 successful on first attempt
            expectedMetadata.get(3).setDocRetrErr(null);

            return expectedMetadata;
         }

         protected void assertServices()
         {
            // Service was called 3 times due to reprocessing.
            Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.times(3)).documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class));
         }

      }.run();
   }

   @Test
   public void testPartiallySuccessfulReprocessFailedRetrieveMultipleCDADocuments() throws Exception
   {
      new RetrieveQueriedOnDemandDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .newUniqueIds(new int[] { -1, 1001, 1002, -1 })
            .homeCommunityId(0)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 100, 101, 102, 103 }))
      {
         @Override
         public void mockServices()
         {
            Mockito.when(
            // Four documents are to be processed, 0 are successful and 4 corrupt.
                  DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                        Mockito.any(RetrieveDocumentSetRequestType.class)))
                  .thenReturn(
                        XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                              newUniqueIds, null, "text/xml", new String[] { CDA_CORRUPT_ATTACHMENT_NAME,
                                    CDA_TRUNCATED_ATTACHMENT_NAME, CDA_TRUNCATED_ATTACHMENT_NAME, CDA_TRUNCATED_ATTACHMENT_NAME }))
                  // Four documents will reprocess, 1 more is successful.
                  .thenReturn(
                        XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                              newUniqueIds, null, "text/xml", new String[] { CDA_TRUNCATED_ATTACHMENT_NAME, //
                                    CDA_TRUNCATED_ATTACHMENT_NAME, //
                                    CDA_TRUNCATED_ATTACHMENT_NAME, //
                                    CDA_ATTACHMENT_NAME // unique id 103 successful on second
                                                        // attempt
                              }))
                  // Three documents will reprocess 1 more is successful.
                  .thenReturn(
                        XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { uniqueIds[0], uniqueIds[1],
                              uniqueIds[2] }, homeCommunityId, repoUniqueId, new int[] { newUniqueIds[0], newUniqueIds[1],
                              newUniqueIds[2] }, null, "text/xml", new String[] { CDA_CORRUPT_ATTACHMENT_NAME, //
                              CDA_ATTACHMENT_NAME, // unique id 101 successful on third attempt
                              CDA_TRUNCATED_ATTACHMENT_NAME }))
                  // Two documents will reprocess, no more are successful.
                  .thenReturn(
                        XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(new int[] { uniqueIds[0], uniqueIds[2] },
                              homeCommunityId, repoUniqueId, new int[] { newUniqueIds[0], newUniqueIds[2] }, null, "text/xml",
                              new String[] { CDA_TRUNCATED_ATTACHMENT_NAME, CDA_TRUNCATED_ATTACHMENT_NAME }));
         }

         protected List<SiXDocMetadataFull> prepareExpectedMetadata(XDSRetrieveDocumentSet queriedDocumentSet,
               List<SiXDocMetadataFull> queriedSiXDocMetadata)
         {
            List<SiXDocMetadataFull> expectedMetadata = super.prepareExpectedMetadata(queriedDocumentSet, queriedSiXDocMetadata);

            // unique id 100 never successful after all four attempts.
            expectedMetadata.get(0).setDocRetrStatusCd(failedRetrieveStatusCode);
            expectedMetadata.get(0).setDocValidated(false);
            expectedMetadata.get(0).setDocRetrErr(
                  new SiErrorObjectsBuilder().parentEntityName(ErrorReltnParentEntityName.SI_XDOC_METADATA) //
                        .parentEntityId(expectedMetadata.get(0).getSiXDocMetadataId())
                        // four failed attempts
                        .errorCodes(new String[] { //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_HASH_ERR, //
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR, //
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_HASH_ERR, //
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR })
                        .create());

            // unique id 101 successful on third attempt
            expectedMetadata.get(1).setDocRetrErr(
                  new SiErrorObjectsBuilder().parentEntityName(ErrorReltnParentEntityName.SI_XDOC_METADATA) //
                        .parentEntityId(expectedMetadata.get(1).getSiXDocMetadataId())
                        // two failed attempts
                        .errorCodes(new String[] { //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR, //
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR })
                        .create());

            // unique id 102 never successful after all four attempts.
            expectedMetadata.get(2).setDocRetrStatusCd(failedRetrieveStatusCode);
            expectedMetadata.get(2).setDocValidated(false);
            expectedMetadata.get(2).setDocRetrErr(
                  new SiErrorObjectsBuilder().parentEntityName(ErrorReltnParentEntityName.SI_XDOC_METADATA) //
                        .parentEntityId(expectedMetadata.get(2).getSiXDocMetadataId())
                        // four failed attempts
                        .errorCodes(new String[] { //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR, //
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR, //
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR, //
                                    XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_PARSE_ERR })
                        .create());

            // unique id 103 successful on second attempt
            expectedMetadata.get(3).setDocRetrStatusCd(failedRetrieveStatusCode);
            expectedMetadata.get(3).setDocValidated(false);
            expectedMetadata.get(3).setDocRetrErr(
                  new SiErrorObjectsBuilder().parentEntityName(ErrorReltnParentEntityName.SI_XDOC_METADATA) //
                        .parentEntityId(expectedMetadata.get(3).getSiXDocMetadataId())
                        // one failed attempt
                        .errorCodes(new String[] { //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR })
                        .create());

            return expectedMetadata;
         }

         protected void assertServices()
         {
            // Service was called 4 times due to reprocessing.
            Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.times(4)).documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class));
         }

      }.run();
   }

   @Test
   public void testFailureReprocessFailedRetrieveMultipleCDADocuments() throws Exception
   {
      new RetrieveQueriedDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .homeCommunityId(100)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 1000, 2000, 3000, 4000 }))
      {
         public void mockServices()
         {
            Mockito.when(
            // Four documents are to be processed, every time 0 are successful and 4 corrupt.
                  DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                        Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
                  XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId,
                        "text/xml", new String[] { CDA_TRUNCATED_ATTACHMENT_NAME, CDA_TRUNCATED_ATTACHMENT_NAME,
                              CDA_TRUNCATED_ATTACHMENT_NAME, CDA_TRUNCATED_ATTACHMENT_NAME }));
         }

         protected void prepareExpectedMetadata(SiXDocMetadataFull expectedSiXDocMetadata)
         {
            // Failed Retrieve status.
            expectedSiXDocMetadata.setDocRetrStatusCd(failedRetrieveStatusCode);
            expectedSiXDocMetadata.setDocValidated(false);
            expectedSiXDocMetadata.setDocRetrErr(new SiErrorObjectsBuilder().parentEntityName(
                  ErrorReltnParentEntityName.SI_XDOC_METADATA)
                  .parentEntityId(expectedSiXDocMetadata.getSiXDocMetadataId())
                  // four failed attempts
                  .errorCodes(new String[] { //
                        XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR, //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR, //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR, //
                              XdsCorruptDocumentException.MNEMONIC_ERROR_DOC_SIZE_ERR })
                  .create());
         }

         protected void assertServices()
         {
            // Service was called 4 times due to reprocessing 3 retries.
            Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.times(4)).documentRepositoryRetrieveDocumentSet(
                  Mockito.any(RetrieveDocumentSetRequestType.class));
         }

      }.run();
   }

   @Test
   public void testSuccessfulRetrieveSingleCDAWrappedDocument() throws Exception
   {
      new RetrieveQueriedDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .homeCommunityId(100)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 1000 })
            .contentType(CONTENT_TYPE_EMBEDDED)
            .attachmentNames(new String[] { CDA_WRAPPED_ATTACHMENT_NAME }))
      {
         protected void prepareExpectedMetadata(SiXDocMetadataFull expectedSiXDocMetadata)
         {
            // The EMBEDDED content type will be changed to XDOC_NONCDA (because of the wrapped PDF)
            // after the embedded content is extracted.
            expectedSiXDocMetadata.setContentType(CONTENT_TYPE_XDOC_NONCDA);

            // The CDA wraps a PDF, so this will be the document format code.
            expectedSiXDocMetadata.setDocFormatCd(pdfOutputContentTypeCode);
         }

      }.run();
   }

   @Test
   public void testSuccessfulRetrieveSingleOnDemandDocument() throws Exception
   {
      new RetrieveQueriedOnDemandDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .newUniqueIds(new int[] { 1001 })
            .newRepoUniqueIds(new int[] { 300 })
            .homeCommunityId(100)
            .repoUniqueId(99)
            .uniqueIds(new int[] { 1000 }))
      {
      }.run();
   }

   @Test
   public void testSuccessfulRetrieveMultipleOnDemandDocuments() throws Exception
   {
      new RetrieveQueriedOnDemandDocumentsTestCase(new XDSDocumentsBuilder()
      // test params
      .newUniqueIds(new int[] { 1001, 2001, 3001 })
            .newRepoUniqueIds(new int[] { 2000, 2000, 2000 })
            .homeCommunityId(100)
            .repoUniqueId(200)
            .uniqueIds(new int[] { 1000, 2000, 3000 }))
      {
      }.run();
   }

   public abstract class RetrieveQueriedOnDemandDocumentsTestCase extends RetrieveQueriedDocumentsTestCase
   {
      int[] newUniqueIds;
      int[] newRepoUniqueIds;

      public RetrieveQueriedOnDemandDocumentsTestCase(XDSDocumentsBuilder builder)
      {
         super(builder);
      }

      @Override
      protected void init()
      {
         super.init();
         newUniqueIds = builder.newUniqueIds;
         newRepoUniqueIds = builder.newRepoUniqueIds;
      }

      @Override
      public void mockServices()
      {
         Mockito.when(
               DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                     Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
               XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId, newUniqueIds,
                     newRepoUniqueIds, "text/xml", attachmentNames));
      }

      @Override
      protected void prepareExpectedMetadata(SiXDocMetadataFull expectedSiXDocMetadata)
      {
         SiXDocMetadataFull siXDocMetadataInstance = findSiXDocInstance(expectedSiXDocMetadata.getSiXDocMetadataId());

         if (siXDocMetadataInstance != null)
         {
            expectedSiXDocMetadata.setLastInstanceSiXDocMetadataId(siXDocMetadataInstance.getSiXDocMetadataId());

            // Archive info not saved on entries (have instances).
            expectedSiXDocMetadata.setMediaObjectIdentifier(null);
            expectedSiXDocMetadata.setMediaObjectVersionNbr(0);
         }
      }

      @Override
      protected void assertRetrievedMetadata(XDSRetrieveDocumentSet queriedDocumentSet, List<SiXDocMetadataFull> expectedMetadata,
            List<SiXDocMetadataFull> actualMetadata)
      {
         super.assertRetrievedMetadata(queriedDocumentSet, expectedMetadata, actualMetadata);

         List<SiXDocMetadataFull> expectedSiXDocMetadataInstances = toSiXDocMetadataInstances(createSiXDocMetadata(createRetrievedDocuments(queriedDocumentSet.getDocumentSet())));
         List<SiXDocMetadataFull> actualSiXDocMetadataInstances = findSiXDocInstances(toSiXDocMetadataIds(expectedMetadata));

         assertMetadata(expectedSiXDocMetadataInstances, actualSiXDocMetadataInstances);
      }
   }

   public abstract class RetrieveQueriedDocumentsTestCase
   {
      final XDSDocumentsBuilder builder;

      int homeCommunityId;
      int repoUniqueId;
      int[] documentIds;
      int[] uniqueIds;
      String contentType;
      String[] attachmentNames;

      public RetrieveQueriedDocumentsTestCase(XDSDocumentsBuilder builder)
      {
         this.builder = builder;
      }

      protected void init()
      {
         builder.init();
         homeCommunityId = builder.homeCommunityId;
         repoUniqueId = builder.repoUniqueId;
         uniqueIds = builder.uniqueIds;
         contentType = builder.contentType;
         attachmentNames = builder.attachmentNames;
      }

      public void mockServices()
      {
         Mockito.when(
               DocumentRepositoryServiceImpl.getMockService().documentRepositoryRetrieveDocumentSet(
                     Mockito.any(RetrieveDocumentSetRequestType.class))).thenReturn(
               XdsTestUtils.createSuccessfulRetrieveDocumentSetResponseType(uniqueIds, homeCommunityId, repoUniqueId, "text/xml",
                     attachmentNames));
      }

      public void run() throws Exception
      {
         init();

         mockServices();

         //
         // Prepare initial metadata.
         //

         XDSRetrieveDocumentSet queriedDocumentSet = createQueriedDocumentSet();

         List<SiXDocMetadataFull> queriedSiXDocMetadata = createSiXDocMetadata(queriedDocumentSet.getDocumentSet());

         // Save document metadata to database in QUERIED state.
         List<Long> ids = insertSiXDocMetadata(queriedSiXDocMetadata);
         for (int i = 0; i < queriedSiXDocMetadata.size(); i++)
            queriedDocumentSet.getDocumentSet().get(i).setSiXdocMetadataId(ids.get(i));

         run(queriedDocumentSet);

         //
         // Assert expected results.
         //

         List<SiXDocMetadataFull> expectedSiXDocMetadata = prepareExpectedMetadata(queriedDocumentSet, queriedSiXDocMetadata);

         List<SiXDocMetadataFull> actualSiXDocMetadata = findSiXDocMetadata(toSiXDocMetadataIds(expectedSiXDocMetadata));
         assertRetrievedMetadata(queriedDocumentSet, expectedSiXDocMetadata, actualSiXDocMetadata);

         assertServices();
      }

      protected XDSRetrieveDocumentSet createQueriedDocumentSet()
      {
         return createXDSDocumentSet(builder.create());
      }

      protected void run(XDSRetrieveDocumentSet queriedDocumentSet) throws Exception
      {
         enqueueMessage(queriedDocumentSet);
         countDownMessages();
      }

      protected List<SiXDocMetadataFull> prepareExpectedMetadata(XDSRetrieveDocumentSet queriedDocumentSet,
            List<SiXDocMetadataFull> queriedSiXDocMetadata)
      {
         List<SiXDocMetadataFull> expectedSiXDocMetadata = createSiXDocMetadata(createRetrievedDocuments(queriedDocumentSet.getDocumentSet()));

         for (int i = 0; i < expectedSiXDocMetadata.size(); i++)
         {
            expectedSiXDocMetadata.get(i).setSiXDocMetadataId(queriedSiXDocMetadata.get(i).getSiXDocMetadataId());
            prepareExpectedMetadata(expectedSiXDocMetadata.get(i));
         }

         return expectedSiXDocMetadata;
      }

      protected void prepareExpectedMetadata(SiXDocMetadataFull expectedSiXDocMetadata)
      {
      }

      protected void assertRetrievedMetadata(XDSRetrieveDocumentSet queriedDocumentSet, List<SiXDocMetadataFull> expectedMetadata,
            List<SiXDocMetadataFull> actualMetadata)
      {
         assertMetadata(expectedMetadata, actualMetadata);
      }

      protected void assertServices()
      {
         verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryRetrieveDocumentSet(
               Mockito.any(RetrieveDocumentSetRequestType.class));
      }
   }

   @Override
   protected void enqueueMessage(XDSValueObject valueObject) throws QueueException, IOException
   {
      Map<String, Serializable> headers = new HashMap<String, Serializable>();
      headers.put("oen.contributor_system_cd", TEST_CONTRIBUTOR_SYSTEM_CD);
      headers.put("oen.xds.affinity_domain_oid", "1.2.3.4");

      super.enqueueMessage(headers, valueObject);
   }

   protected static class XDSDocumentsBuilder
   {
      int homeCommunityId;
      int repoUniqueId;
      int[] uniqueIds;
      int[] newUniqueIds;
      int[] newRepoUniqueIds;
      String contentType;
      String[] attachmentNames;

      public XDSDocumentsBuilder homeCommunityId(int homeCommunityId)
      {
         this.homeCommunityId = homeCommunityId;
         return this;
      }

      public XDSDocumentsBuilder repoUniqueId(int repoUniqueId)
      {
         this.repoUniqueId = repoUniqueId;
         return this;
      }

      public XDSDocumentsBuilder uniqueIds(int[] uniqueIds)
      {
         this.uniqueIds = uniqueIds;
         return this;
      }

      public XDSDocumentsBuilder newUniqueIds(int[] newUniqueIds)
      {
         this.newUniqueIds = newUniqueIds;
         return this;
      }

      public XDSDocumentsBuilder newRepoUniqueIds(int[] newRepoUniqueIds)
      {
         this.newRepoUniqueIds = newRepoUniqueIds;
         return this;
      }

      public XDSDocumentsBuilder contentType(String contentType)
      {
         this.contentType = contentType;
         return this;
      }

      public XDSDocumentsBuilder attachmentNames(String[] attachmentNames)
      {
         this.attachmentNames = attachmentNames;
         return this;
      }

      public void init()
      {
         // Default to CDA content type.
         if (contentType == null)
         {
            contentType = CONTENT_TYPE_XDOC_CDA;
         }
         // Default to CDA attachments.
         if (attachmentNames == null)
         {
            attachmentNames = new String[uniqueIds.length];
            Arrays.fill(attachmentNames, CDA_ATTACHMENT_NAME);
         }
      }

      public XDSDocument[] create()
      {
         init();
         return createXDSDocuments(homeCommunityId, repoUniqueId, uniqueIds, newUniqueIds, contentType, attachmentNames);
      }
   }

   protected static XDSDocument[] createXDSDocuments(int homeCommunityId, int repoUniqueId, int[] uniqueIds, int[] newUniqueIds,
         String contentType, String attachmentName)
   {
      String[] attachmentNames = new String[uniqueIds.length];
      Arrays.fill(attachmentNames, attachmentName);

      return createXDSDocuments(homeCommunityId, repoUniqueId, uniqueIds, newUniqueIds, contentType, attachmentNames);
   }

   protected static XDSDocument[] createXDSDocuments(int homeCommunityId, int repoUniqueId, int[] uniqueIds, int[] newUniqueIds,
         String contentType, String[] attachmentNames)
   {
      assertTrue("Document unique ids and new unique ids, if valued, and attachment names, if valued, must be of equal length.",
            (newUniqueIds == null || uniqueIds.length == newUniqueIds.length)
                  && (attachmentNames == null || uniqueIds.length == attachmentNames.length));

      final int len = uniqueIds.length;

      XDSDocument[] documents = new XDSDocument[len];

      for (int i = 0; i < len; i++)
      {
         documents[i] = createXDSDocument(homeCommunityId, uniqueIds[i], newUniqueIds != null ? newUniqueIds[i] : -1, repoUniqueId,
               contentType, attachmentNames[i]);
      }

      return documents;
   }

   protected static XDSDocument createXDSDocument(int homeCommunityId, int uniqueId, int newUniqueId, int repoUniqueId,
         String contentType, String attachmentName)
   {
      XDSDocument document;

      if (newUniqueId > -1)
      {
         document = new XDSOnDemandDocument();

         if (newUniqueId != 0)
         {
            ((XDSOnDemandDocument) document).setNewUniqueId(String.valueOf(newUniqueId));
         }
      }
      else
      {
         document = new XDSDocument();
      }

      document.setUniqueId(String.valueOf(uniqueId));
      document.setRepositoryUniqueId(String.valueOf(repoUniqueId));
      document.setHomeCommunityId(String.valueOf(homeCommunityId));
      document.setDocumentTitle("JUNIT-" + StringUtils.join(new Integer[] { homeCommunityId, uniqueId, repoUniqueId }, '|'));
      document.setMimeType("text/xml");
      document.setContentTypeKey(contentType);
      document.setPersonUID(PersonMID.create(TEST_DOMAIN, TEST_PERSON_ID).value());

      XDSCode mediaObjectTypeCode = new XDSCode();
      mediaObjectTypeCode.setInternalCode(new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.DocumentFormat_23.getCodeSet())
            .getCode(CDA_WRAPPED_ATTACHMENT_NAME.equals(attachmentName) ? "PDF" : "XML")
            .getId()));
      mediaObjectTypeCode.setExternalCode(CDA_WRAPPED_ATTACHMENT_NAME.equals(attachmentName) ? "application/pdf" : "text/xml");
      document.setMediaObjectTypeCode(mediaObjectTypeCode);

      if (newUniqueId > -1)
      {
         document.setSize(-1);
         document.setHash(null);
      }
      else
      {
         // Set size
         byte[] documentBytes = XdsTestUtils.getAttachmentBytes(attachmentName);
         document.setSize(documentBytes.length);

         // Set hash
         try
         {
            MessageDigest digest = MessageDigest.getInstance("SHA1");
            digest.update(documentBytes);
            document.setHash(Hex.encodeHexString(digest.digest()));
         }
         catch (NoSuchAlgorithmException e)
         {
            throw new RuntimeException(e);
         }
      }

      return document;
   }

   protected List<XDSDocument> createRetrievedDocuments(List<XDSDocument> documents)
   {
      List<XDSDocument> retrievedDocuments = new ArrayList<XDSDocument>(documents.size());

      for (int i = 0; i < documents.size(); i++)
      {
         retrievedDocuments.add(createRetrievedDocument(documents.get(i)));
      }

      return retrievedDocuments;
   }

   protected XDSDocument createRetrievedDocument(XDSDocument document)
   {
      XDSDocument retrievedDocument = (XDSDocument) ReflectionUtils.clone(document);
      retrievedDocument.setState(XDSDocument.DocumentState.VALIDATED);

      byte[] documentBytes = "{retrieved data}".getBytes(); // don't need real doc here
      retrievedDocument.setDocument(documentBytes);

      retrievedDocument.setRetrievalTimestamp(System.currentTimeMillis());
      retrievedDocument.setMediaObjectIdentifier(MOCK_MEDIA_OBJECT_ID);
      retrievedDocument.setMediaObjectVersionNumber(1);
      retrievedDocument.setQueueId(1);
      retrievedDocument.setSiMessageLogId(1);
      retrievedDocument.setSiAckMessageLogId(1);

      return retrievedDocument;
   }

   protected XDSRetrieveDocumentSet createXDSDocumentSet(XDSDocument... documents)
   {
      XDSRetrieveDocumentSet documentSet = new XDSRetrieveDocumentSet();

      if (documents != null)
      {
         documentSet.getDocumentSet().addAll(Arrays.asList(documents));
      }

      return documentSet;
   }

   protected List<SiXDocMetadataFull> createSiXDocMetadata(List<XDSDocument> documents)
   {
      List<SiXDocMetadataFull> siXDocMetadata = new ArrayList<SiXDocMetadataFull>(documents.size());
      for (XDSDocument document : documents)
      {
         siXDocMetadata.add(createSiXDocMetadata(document));
      }
      return siXDocMetadata;
   }

   /*
    * Create metadata from the given XDS Document service object. Initialize fields appropriate to
    * the document state.
    */
   protected SiXDocMetadataFull createSiXDocMetadata(XDSDocument document)
   {
      SiXDocMetadataFull siXDocMetadata = createSiXdocMetadataCommonFields(document);

      DocumentRetrievalStatusEnum retrievalStatus;

      switch (document.getState())
      {
         case ARCHIVED:
         case VALIDATED:

            siXDocMetadata.setDocRetrQueueId(document.getQueueId());
            siXDocMetadata.setDocRetrStartDtTm(new ImmutableDate(document.getRetrievalTimestamp()));
            siXDocMetadata.setDocRetrCompleteDtTm(new ImmutableDate(document.getRetrievalTimestamp()));
            siXDocMetadata.setMediaObjectIdentifier(document.getMediaObjectIdentifier());
            siXDocMetadata.setMediaObjectVersionNbr(document.getMediaObjectVersionNumber());
            siXDocMetadata.setDocFormatCd(document.getMediaObjectTypeCode().getInternalCode());

            siXDocMetadata.setDocValidated(XDSDocument.DocumentState.VALIDATED.equals(document.getState()));

            retrievalStatus = DocumentRetrievalStatusEnum.RETRIEVED;

            break;

         default:

            retrievalStatus = DocumentRetrievalStatusEnum.QUERIED;

            break;
      }

      siXDocMetadata.setDocRetrStatusCd(new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.DocumentRetrievalStatus_4002660.getCodeSet())
            .getCode(retrievalStatus.getCdfMeaning())
            .getId()));

      return siXDocMetadata;
   }

   /*
    * Create metadata from the given XDS Document service object. Initialize fields common to all
    * document states.
    */
   private SiXDocMetadataFull createSiXdocMetadataCommonFields(XDSDocument document)
   {
      // Synthesize a repo doc unique identifier (corresponds to XDSDocumentEntry.entryUUID)
      String repoDocUniqueIdent = UUID.randomUUID().toString();

      SiXDocMetadataFull siXdocMetadata = new SiXDocMetadataFull(PersonMID.create(document.getPersonUID()), repoDocUniqueIdent,
            document.getRepositoryUniqueId(), "JUNIT-TypecodeDisplayName");

      siXdocMetadata.setAvailabilityStatus("Approved");
      siXdocMetadata.setCommentsId(0);
      siXdocMetadata.setContentType(document.getContentTypeKey());
      siXdocMetadata.setCreationDtTm(new ImmutableDate());
      siXdocMetadata.setDocActionStatusCd(new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.DocumentActionStatus_4002659.getCodeSet())
            .getCode(DocumentActionStatusEnum.NEW.getCdfMeaning())
            .getId()));
      siXdocMetadata.setDocFormatCd(document.getMediaObjectTypeCode() != null ? document.getMediaObjectTypeCode().getInternalCode()
            : null);
      siXdocMetadata.setDocEventId(0);
      siXdocMetadata.setDocQueriedDtTm(new ImmutableDate());
      siXdocMetadata.setDocRetrStatusCd(new CodeUID(CodeDirectory.getDirectory()
            .getCodeSystem(TEST_DOMAIN)
            .getCodeSet(SiCodeSetEnum.DocumentRetrievalStatus_4002660.getCodeSet())
            .getCode(DocumentRetrievalStatusEnum.QUERIED.getCdfMeaning())
            .getId()));
      siXdocMetadata.setDocTitle(document.getDocumentTitle());
      siXdocMetadata.setHomeCommunityIdent(document.getHomeCommunityId());
      siXdocMetadata.setMdocEventId(0);
      siXdocMetadata.setMimeType(document.getMimeType());
      siXdocMetadata.setObjectTypeTxt(document instanceof XDSOnDemandDocument ? XDSDocumentEntryType.ON_DEMAND.getUrn()
            : XDSDocumentEntryType.STABLE.getUrn());
      siXdocMetadata.setPersonId(PersonMID.create(document.getPersonUID()));
      siXdocMetadata.setRepoDocumentUniqueIdent(repoDocUniqueIdent);
      siXdocMetadata.setRepositoryUniqueIdent(document.getRepositoryUniqueId());
      siXdocMetadata.setServiceStartTime(new ImmutableDate());
      siXdocMetadata.setServiceStopTime(new ImmutableDate());
      siXdocMetadata.setSourceDocUniqueIdent(document.getUniqueId());
      siXdocMetadata.setXdocSize(document.getSize());
      siXdocMetadata.setXdocHash(document.getHash());

      return siXdocMetadata;
   }

   protected void setFailedRetrieve(SiXDocMetadataFull siXDocMetadata)
   {
      siXDocMetadata.setDocRetrStatusCd(failedRetrieveStatusCode);
      siXDocMetadata.setDocValidated(false);
      siXDocMetadata.setMediaObjectIdentifier(null);
      siXDocMetadata.setMediaObjectVersionNbr(0);
      siXDocMetadata.setDocRetrCompleteDtTm(new ImmutableDate(new DateTime(2100, 12, 31, 12, 0,
            DateTimeZone.forTimeZone(TimeZone.getTimeZone(DATABASE_TZ))).toDate()));
   }

   public class SiErrorObjectsBuilder
   {
      ErrorReltnParentEntityName parentEntityName;
      long parentEntityId;
      String[] errorCodes;
      String[] errorTexts;

      public SiErrorObjectsBuilder parentEntityName(ErrorReltnParentEntityName parentEntityName)
      {
         this.parentEntityName = parentEntityName;
         return this;
      }

      public SiErrorObjectsBuilder parentEntityId(long parentEntityId)
      {
         this.parentEntityId = parentEntityId;
         return this;
      }

      public SiErrorObjectsBuilder errorCodes(String[] errorCodes)
      {
         this.errorCodes = errorCodes;
         return this;
      }

      public SiErrorObjectsBuilder errorTexts(String[] errorTexts)
      {
         this.errorTexts = errorTexts;
         return this;
      }

      public List<SiErrorObject> create()
      {
         return createSiErrorObjects(parentEntityName, parentEntityId, errorCodes, errorTexts);
      }
   }

   protected List<SiErrorObject> createSiErrorObjects(ErrorReltnParentEntityName parentEntityName, long parentEntityId,
         String[] errorCodes, String[] errorTexts)
   {
      assertTrue("errorCodes must be equal to errorTexts, if valued", errorTexts == null || errorTexts.length == errorCodes.length);

      int len = errorCodes.length;

      List<SiErrorObject> siErrorObjects = new ArrayList<SiErrorObject>(len);

      for (int i = 0; i < errorCodes.length; i++)
      {
         siErrorObjects.add(new SiErrorObject(parentEntityName, parentEntityId, errorCodes[i], errorTexts != null ? errorTexts[i]
               : null));
      }

      return siErrorObjects;
   }

   protected SiErrorObject createSiErrorObject(ErrorReltnParentEntityName parentEntityName, long parentEntityId, String errorCode,
         String errorText)
   {
      SiErrorObject siErrorObject = new SiErrorObject(parentEntityName, parentEntityId, errorCode, errorText);

      return siErrorObject;
   }

   protected List<Long> insertSiXDocMetadata(List<SiXDocMetadataFull> siXdocMetadatas)
   {
      if (siXdocMetadatas == null)
      {
         return null;
      }

      List<Long> ids = new ArrayList<Long>(siXdocMetadatas.size());

      for (int i = 0, len = siXdocMetadatas.size(); i < len; i++)
      {
         SiXDocMetadataFull siXdocMetadata = siXdocMetadatas.get(i);
         if (siXdocMetadata == null)
         {
            ids.add(0L);
            continue;
         }

         Long id = insertSiXDocMetadata(siXdocMetadata);
         ids.add(id);
      }

      return ids;
   }

   protected Long insertSiXDocMetadata(SiXDocMetadataFull siXDocMetadata)
   {
      SiXDocMetadataDataAccessManager siXDocMetadataDataAccessManager = SiXDocMetadataDataAccessManager.getManager(TEST_DOMAIN);
      SiXDocMetadataIds newIds = siXDocMetadataDataAccessManager.write(siXDocMetadata);

      return newIds.getSiXDocMetadataId();
   }

   protected void setSiXdocMetadataIds(List<Long> ids, XDSRetrieveDocumentSet documentSet)
   {
      assert ids.size() == documentSet.getDocumentSet().size();

      for (int i = 0; i < ids.size(); i++)
      {
         if (ids.get(i) == 0)
         {
            for (XDSDocument document : documentSet.getDocumentSet())
            {
               if (document.getSiXdocMetadataId() != 0 && document != documentSet.getDocumentSet().get(i)
                     && document.getUniqueId().equals(documentSet.getDocumentSet().get(i).getUniqueId()))
               {
                  documentSet.getDocumentSet().get(i).setSiXdocMetadataId(document.getSiXdocMetadataId());
                  break;
               }
            }
         }
         else
         {
            documentSet.getDocumentSet().get(i).setSiXdocMetadataId(ids.get(i));
         }
      }
   }

   protected List<SiXDocMetadataFull> toSiXDocMetadataInstances(List<SiXDocMetadataFull> siXDocMetadata)
   {
      List<SiXDocMetadataFull> expectedInstances = new ArrayList<SiXDocMetadataFull>(siXDocMetadata.size());
      for (SiXDocMetadataFull metadata : siXDocMetadata)
      {
         // Instance is basically a copy of expected metadata.
         SiXDocMetadataFull instance = new SiXDocMetadataFull(metadata);
         instance.setSiXDocMetadataId(0);

         // Instance indicator, no "object type".
         instance.setInstance(true);
         instance.setObjectTypeTxt(null);
         instance.setObjectTypeDisplay(null);

         // Has parent metadata id of the instance.
         instance.setParentSiXDocMetadataId(metadata.getSiXDocMetadataId());

         expectedInstances.add(instance);
      }
      return expectedInstances;
   }

   protected void assertNoSiErrorReltns(Long... siXdocMetadataIds)
   {
      for (Long siXdocMetadataId : siXdocMetadataIds)
      {
         assertSiErrorReltns(siXdocMetadataId, new String[0]);
      }
   }

   protected void assertSiErrorReltns(Long siXdocMetadataId, String[] errorCodes)
   {
      assertSiErrorReltns(errorCodes, ErrorReltnParentEntityName.SI_XDOC_METADATA, siXdocMetadataId);
   }

   protected void assertEmptySiXdocMetadata()
   {
      Assert.assertEquals(0,
            jdbcUtils.jdbcCount("select * from si_xdoc_metadata m where m.source_patient_ident = ?", TEST_PATIENT_IDENTIFIER));
   }

   protected void assertMetadata(List<SiXDocMetadataFull> expectedMetadata, List<SiXDocMetadataFull> actualMetadata)
   {
      Assert.assertEquals(expectedMetadata.size(), actualMetadata.size());

      for (int i = 0; i < expectedMetadata.size(); i++)
      {
         assertMetadata(expectedMetadata.get(i), actualMetadata.get(i));
      }
   }

   protected void assertMetadata(SiXDocMetadataFull expectedMetadata, SiXDocMetadataFull actualMetadata,
         PropertyAssertion... assertions)
   {
      Assert.assertNotNull(expectedMetadata);
      Assert.assertNotNull(actualMetadata);

      // Sort SiErrorObjects by their id for consistent results.
      if (actualMetadata.getDocRetrErr() != null)
      {
         Collections.sort(actualMetadata.getDocRetrErr(), new Comparator<SiErrorObject>()
         {
            @Override
            public int compare(SiErrorObject o1, SiErrorObject o2)
            {
               return (int) (o1.getSiErrorReltnId() - o2.getSiErrorReltnId());
            }
         });
      }

      System.err.println("expected metadata: " + expectedMetadata);
      System.err.println("actual metadata: " + actualMetadata);

      PropertyAssertor assertor = new PropertyAssertor(actualMetadata, new PropertyAssertionSet()
      // Search for equality on all except ...
      .addDefaultPropertyAssertion(new IsEqualAssertion(expectedMetadata))
            // Only care if valued; actual value is just an ephemeral id.
            .addNamedPropertyAssertion("mediaObjectIdentifier", new IsOptionallyValuedAssertion(expectedMetadata))
            .addNamedPropertyAssertion("repoDocumentUniqueIdent", new IsValuedAssertion())
            .addNamedPropertyAssertion("docRetrQueueId", new IsValuedAssertion())
            .addNamedPropertyAssertion("siMessageLogId", new IsValuedAssertion())
            .addNamedPropertyAssertion("siAckMessageLogId", new IsValuedAssertion())
            // Dates should be valued recently.
            .addTypeDefaultPropertyAssertion(Date.class, new IsDateInRangeAssertion(expectedMetadata))
            // SiErrorReltns
            .nestedAssertions("docRetrErr", new PropertyAssertionSet() //
            .addDefaultPropertyAssertion(new IsEqualAssertion(expectedMetadata.getDocRetrErr()))
                  // Only care if valued.
                  .addNamedPropertyAssertion("siErrorReltnId", new IsValuedAssertion())
                  .addNamedPropertyAssertion("key", new IsValuedAssertion())
                  .addNamedPropertyAssertion("errorText", new IsValuedAssertion())));

      assertor.addPropertyAssertions(assertions);
      JUnit4AssertionUtils.assertProperties(assertor);
   }

   protected List<SiXDocMetadataFull> findSiXDocMetadata(Long[] siXdocMetadataIds)
   {
      SiXDocMetadataDataAccessManager siXDocMetadataDataAccessManager = SiXDocMetadataDataAccessManager.getManager(TEST_DOMAIN);

      SiXDocMetadataFullCriteria criteria = new SiXDocMetadataFullCriteria();
      criteria.setSiXDocMetadataIds(Arrays.asList(siXdocMetadataIds));

      List<SiXDocMetadataFull> metadata = siXDocMetadataDataAccessManager.getSiXDocMetadataFull(criteria);
      return metadata;
   }

   protected SiXDocMetadataFull findSiXDocMetadata(Long siXdocMetadataId)
   {
      List<SiXDocMetadataFull> siXDocMetadata = findSiXDocMetadata(new Long[] { siXdocMetadataId });
      return siXDocMetadata.size() > 0 ? siXDocMetadata.get(0) : null;
   }

   protected List<SiXDocMetadataFull> findSiXDocInstances(Long[] siXDocMetadataIds)
   {
      SiXDocMetadataDataAccessManager siXDocMetadataDataAccessManager = SiXDocMetadataDataAccessManager.getManager(TEST_DOMAIN);

      List<SiXDocMetadataFull> instances = new LinkedList<SiXDocMetadataFull>();
      for (Long id : siXDocMetadataIds)
      {
         SiXDocMetadataFullCriteria criteria = new SiXDocMetadataFullCriteria();
         criteria.setParentXdocMetadataId(id);

         instances.addAll(siXDocMetadataDataAccessManager.getSiXDocMetadataFull(criteria));
      }

      return instances;
   }

   protected SiXDocMetadataFull findSiXDocInstance(Long siXDocMetadataId)
   {
      List<SiXDocMetadataFull> siXdocInstances = findSiXDocInstances(new Long[] { siXDocMetadataId });
      return siXdocInstances.size() > 0 ? siXdocInstances.get(0) : null;
   }

   protected Long[] toSiXDocMetadataIds(List<SiXDocMetadataFull> siXDocMetadata)
   {
      Long[] siXDocMetadataIds = new Long[siXDocMetadata.size()];
      for (int i = 0; i < siXDocMetadata.size(); i++)
      {
         if (siXDocMetadata.get(i) != null)
         {
            siXDocMetadataIds[i] = siXDocMetadata.get(i).getSiXDocMetadataId();
         }
      }
      return siXDocMetadataIds;
   }

   protected void deleteSiXdocMetadata()
   {
      jdbcUtils.jdbcUpdate(
            "delete from si_xdoc_metadata_info i where i.si_xdoc_metadata_id in (select si_xdoc_metadata_id from si_xdoc_metadata m where m.source_patient_ident = ?)",
            TEST_PATIENT_IDENTIFIER);

      jdbcUtils.jdbcUpdate(
            "delete from si_xdoc_author a where a.si_xdoc_metadata_id in (select si_xdoc_metadata_id from si_xdoc_metadata m where m.source_patient_ident = ?)",
            TEST_PATIENT_IDENTIFIER);

      jdbcUtils.jdbcUpdate("delete from si_xdoc_metadata m where m.source_patient_ident = ?", TEST_PATIENT_IDENTIFIER);
   }
}