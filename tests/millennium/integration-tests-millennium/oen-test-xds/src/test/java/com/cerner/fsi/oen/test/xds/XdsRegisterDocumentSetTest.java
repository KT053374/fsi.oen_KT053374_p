package com.cerner.fsi.oen.test.xds;

import oasis.names.tc.ebxml_regrep.xsd.lcm._3.SubmitObjectsRequest;

import org.hl7.v3.PRPAIN201309UV02;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.document.storage.reference.RequestStatusFlag;
import com.cerner.fsi.oen.test.xds.service.DocumentRegistryServiceImpl;
import com.cerner.fsi.oen.test.xds.service.PIXManagerServiceImpl;
import com.cerner.fsi.oen.test.xds.util.XdsTestUtils;
import com.cerner.fsi.xds.common.XDSCompositeValueObject;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSAction;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSMetaDataTestHelper;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;

@ContextConfiguration(locations = { "/spring/oen-test-xds.xml", "/spring/oen-test-xds-cxf-registry.xml",
      "/spring/oen-test-xds-cxf-pix-manager.xml" })
public class XdsRegisterDocumentSetTest extends BaseXdsSubmissionSetTest
{
   private static final String TEMPLATE_INPUT_FILE_NAME_REGISTER = "oen-test-xds-register-template-input.xml";

   private static final String TEST_CHANNEL_NAME_REGISTER = "TestRegisterOutbound";

   @Override
   protected String[] getTemplateInputFileNames()
   {
      return new String[] { TEMPLATE_INPUT_FILE_NAME_REGISTER, TEMPLATE_INPUT_FILE_NAME_PIX };
   }

   @Override
   protected String getPrimaryTestChannelName()
   {
      return TEST_CHANNEL_NAME_REGISTER;
   }

   @Override
   protected String[] getInvolvedChannelNames()
   {
      return new String[] { TEST_CHANNEL_NAME_PIX, TEST_CHANNEL_NAME_REGISTER };
   }

   @Test
   public void testRegisterSuccessWithoutPIX() throws Exception
   {
      // Registry service will return a successful registry response when it is called.
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegisterDocumentSetB(
                  Mockito.any(SubmitObjectsRequest.class))).thenReturn(XdsTestUtils.createSuccessfulRegistryResponse());

      enqueueMessage(createXDSSubmissionSet(TEST_PATIENT_IDENTIFIER));

      countDownMessages(TEST_CHANNEL_NAME_REGISTER);

      // Verify that the PIX service was never called, but the registry service was called once.
      Mockito.verify(PIXManagerServiceImpl.getMockService(), Mockito.never()).pixManagerPRPAIN201309UV02(
            Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService()).documentRegistryRegisterDocumentSetB(
            Mockito.any(SubmitObjectsRequest.class));

      assertRequestStatusFlag(RequestStatusFlag.SUBMITTED);
   }

   @Test
   public void testRegisterSuccessWithPIXSuccess() throws Exception
   {
      // PIX service will return a successful query response when called and the registry service
      // will return a successful registry response when it is called.
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegisterDocumentSetB(
                  Mockito.any(SubmitObjectsRequest.class))).thenReturn(XdsTestUtils.createSuccessfulRegistryResponse());

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service and registry service were called once each.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService()).documentRegistryRegisterDocumentSetB(
            Mockito.any(SubmitObjectsRequest.class));

      assertRequestStatusFlag(RequestStatusFlag.SUBMITTED);
   }

   @Test
   public void testRegisterRetryErrorWithPIXSuccess() throws Exception
   {
      // PIX service will return a successful query response when called and the registry service
      // will return an XDSregistryError, which is by default subscribed to retry steps. A
      // subsequent call to the registry service will return a successful response.
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegisterDocumentSetB(
                  Mockito.any(SubmitObjectsRequest.class)))
            .thenReturn(XdsTestUtils.createFailedRegistryResponse("XDSRegistryError"))
            .thenReturn(XdsTestUtils.createSuccessfulRegistryResponse());

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service was called once but the registry service was called twice
      // because of retrying.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.times(2)).documentRegistryRegisterDocumentSetB(
            Mockito.any(SubmitObjectsRequest.class));

      assertRequestStatusFlag(RequestStatusFlag.SUBMITTED);
   }

   @Test
   public void testRegisterFailureWithPIXSuccess() throws Exception
   {
      // PIX service will return a successful query response when called and the registry service
      // will return an XDSregistryMetadataError, which is by subscribed to failure steps.
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createSuccessfulPixManagerQueryResponse());
      Mockito.when(
            DocumentRegistryServiceImpl.getMockService().documentRegistryRegisterDocumentSetB(
                  Mockito.any(SubmitObjectsRequest.class))).thenReturn(
            XdsTestUtils.createFailedRegistryResponse("XDSRegistryMetadataError"));

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service and registry service were called once each.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService()).documentRegistryRegisterDocumentSetB(
            Mockito.any(SubmitObjectsRequest.class));

      assertRequestStatusFlag(RequestStatusFlag.ERROR);
   }

   @Test
   public void testRegisterFailureWithPIXFailure() throws Exception
   {
      Mockito.when(PIXManagerServiceImpl.getMockService().pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class)))
            .thenReturn(XdsTestUtils.createFailedPixManagerQueryResponse());

      enqueueMessage(createXDSCompositeValueObject());

      countDownMessages();

      // Verify that the PIX service was called once but the registry service was never called.
      Mockito.verify(PIXManagerServiceImpl.getMockService()).pixManagerPRPAIN201309UV02(Mockito.any(PRPAIN201309UV02.class));
      Mockito.verify(DocumentRegistryServiceImpl.getMockService(), Mockito.never()).documentRegistryRegisterDocumentSetB(
            Mockito.any(SubmitObjectsRequest.class));

      assertRequestStatusFlag(RequestStatusFlag.ERROR);
   }

   private XDSSubmissionSet createXDSSubmissionSet(String patientIdentifier)
   {
      XDSSubmissionSet submissionSet = XDSMetaDataTestHelper.createXDSSubmissionSet(patientIdentifier);
      submissionSet.setAction(XDSAction.DOCUMENT_REGISTER);

      XDSDocumentEntry documentEntry = XDSMetaDataTestHelper.createXDSDocumentEntry(null);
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
