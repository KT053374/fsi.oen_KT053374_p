package com.cerner.fsi.oen.test.xds;

import ihe.iti.xds_b._2007.ProvideAndRegisterDocumentSetRequestType;

import org.hl7.v3.PRPAIN201309UV02;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.context.ContextConfiguration;

import com.cerner.fsi.document.storage.reference.RequestStatusFlag;
import com.cerner.fsi.oen.test.xds.service.DocumentRepositoryServiceImpl;
import com.cerner.fsi.oen.test.xds.service.PIXManagerServiceImpl;
import com.cerner.fsi.oen.test.xds.util.XdsTestUtils;
import com.cerner.fsi.xds.common.XDSCompositeValueObject;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSAction;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSMetaDataTestHelper;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;

@ContextConfiguration(locations = { "/spring/oen-test-xds.xml", "/spring/oen-test-xds-cxf-repository.xml",
      "/spring/oen-test-xds-cxf-pix-manager.xml" })
public class XdsProvideAndRegisterDocumentSetTest extends BaseXdsSubmissionSetTest
{
   private static final String TEMPLATE_INPUT_FILE_NAME_PROVIDE = "oen-test-xds-provide-and-register-template-input.xml";

   private static final String TEST_CHANNEL_NAME_PROVIDE = "TestProvideAndRegisterOutbound";

   private static final String ATTACHMENT_NAME = "/small.txt";

   @Override
   protected String[] getTemplateInputFileNames()
   {
      return new String[] { TEMPLATE_INPUT_FILE_NAME_PROVIDE, TEMPLATE_INPUT_FILE_NAME_PIX };
   }

   @Override
   protected String getPrimaryTestChannelName()
   {
      return TEST_CHANNEL_NAME_PROVIDE;
   }

   @Override
   protected String[] getInvolvedChannelNames()
   {
      return new String[] { TEST_CHANNEL_NAME_PIX, TEST_CHANNEL_NAME_PROVIDE };
   }

   @Test
   public void testProvideAndRegisterSuccessWithoutPIX() throws Exception
   {
      // Repository service will return a successful registry response when it is called.
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryProvideAndRegisterDocumentSetB(
                  Mockito.any(ProvideAndRegisterDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRegistryResponse());

      enqueueMessage(createXDSSubmissionSet(TEST_PATIENT_IDENTIFIER));

      countDownMessages(new String[] { TEST_CHANNEL_NAME_PROVIDE });

      // Verify that the PIX service was never called, but the repository service was called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService(), Mockito.never()).pixManagerPRPAIN201309UV02(
            Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryProvideAndRegisterDocumentSetB(
            Mockito.any(ProvideAndRegisterDocumentSetRequestType.class));

      assertRequestStatusFlag(RequestStatusFlag.SUBMITTED);
   }

   @Test
   public void testProvideAndRegisterSuccessWithPIXSuccess() throws Exception
   {
      // PIX service will return a successful query response when called and the repository service
      // will return a successful registry response when it is called.
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryProvideAndRegisterDocumentSetB(
                  Mockito.any(ProvideAndRegisterDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createSuccessfulRegistryResponse());

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service and repository service were called once each.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryProvideAndRegisterDocumentSetB(
            Mockito.any(ProvideAndRegisterDocumentSetRequestType.class));

      assertRequestStatusFlag(RequestStatusFlag.SUBMITTED);
   }

   @Test
   public void testProvideAndRegisterRetryErrorWithPIXSuccess() throws Exception
   {
      // PIX service will return a successful query response when called and the repository service
      // will return an XDSRepositoryError, which is by default subscribed to retry steps. A
      // subsequent call to the repository service will return a successful response.
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryProvideAndRegisterDocumentSetB(
                  Mockito.any(ProvideAndRegisterDocumentSetRequestType.class)))
            .thenReturn(XdsTestUtils.createFailedRegistryResponse("XDSRepositoryError"))
            .thenReturn(XdsTestUtils.createSuccessfulRegistryResponse());

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service was called once but the repository service was called twice
      // because of retrying.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.times(2))
            .documentRepositoryProvideAndRegisterDocumentSetB(Mockito.any(ProvideAndRegisterDocumentSetRequestType.class));

      assertRequestStatusFlag(RequestStatusFlag.SUBMITTED);
   }

   @Test
   public void testProvideAndRegisterFailureWithPIXSuccess() throws Exception
   {
      // PIX service will return a successful query response when called and the repository service
      // will return an XDSRepositoryMetadataError, which is by subscribed to failure steps.
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRepositoryServiceImpl.getMockService().documentRepositoryProvideAndRegisterDocumentSetB(
                  Mockito.any(ProvideAndRegisterDocumentSetRequestType.class))).thenReturn(
            XdsTestUtils.createFailedRegistryResponse("XDSRepositoryMetadataError"));

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service and repository service were called once each.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService()).documentRepositoryProvideAndRegisterDocumentSetB(
            Mockito.any(ProvideAndRegisterDocumentSetRequestType.class));

      assertRequestStatusFlag(RequestStatusFlag.ERROR);
   }

   @Test
   public void testProvideAndRegisterFailureWithPIXFailure() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createFailedPixManagerQueryResponse());

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service was called once but the repository service was never called.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRepositoryServiceImpl.getMockService(), Mockito.never())
            .documentRepositoryProvideAndRegisterDocumentSetB(Mockito.any(ProvideAndRegisterDocumentSetRequestType.class));

      assertRequestStatusFlag(RequestStatusFlag.ERROR);
   }

   private XDSSubmissionSet createXDSSubmissionSet(String patientIdentifier)
   {
      XDSSubmissionSet submissionSet = XDSMetaDataTestHelper.createXDSSubmissionSet(patientIdentifier);
      submissionSet.setAction(XDSAction.DOCUMENT_PROVIDE_AND_REGISTER);

      XDSDocumentEntry documentEntry = XDSMetaDataTestHelper.createXDSDocumentEntry(XdsTestUtils.getAttachmentBytes(ATTACHMENT_NAME));
      documentEntry.setSiDocumentInfoId(siDocumentInfoId);

      submissionSet.getDocumentSet().add(documentEntry);

      return submissionSet;
   }

   private XDSCompositeValueObject createXDSCompositeValueObject()
   {
      XDSCompositeValueObject valueObject = new XDSCompositeValueObject();

      valueObject.setValueObjects(new XDSValueObject[] { createXDSPIXV3QueryRequest(), createXDSSubmissionSet(null) });

      return valueObject;
   }
}
