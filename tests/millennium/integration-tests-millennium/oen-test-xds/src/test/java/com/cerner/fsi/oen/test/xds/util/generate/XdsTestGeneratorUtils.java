package com.cerner.fsi.oen.test.xds.util.generate;

import com.cerner.fsi.oen.test.xds.util.XdsTestUtils;
import com.cerner.fsi.xds.common.XDSCompositeValueObject;
import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSAction;
import com.cerner.fsi.xds.common.metadata.XDSDocumentEntry;
import com.cerner.fsi.xds.common.metadata.XDSMetaDataTestHelper;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;
import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;

public class XdsTestGeneratorUtils
{
   public static XDSSubmissionSet createProvideAndRegisterXDSSubmissionSet(String patientIdentifier, long siDocumentInfoId,
         String attachmentName)
   {
      XDSSubmissionSet submissionSet = XDSMetaDataTestHelper.createXDSSubmissionSet(patientIdentifier);
      submissionSet.setAction(XDSAction.DOCUMENT_PROVIDE_AND_REGISTER);

      XDSDocumentEntry documentEntry = XDSMetaDataTestHelper.createXDSDocumentEntry(
            XdsTestUtils.getAttachmentBytes(attachmentName), patientIdentifier);
      documentEntry.setSiDocumentInfoId(siDocumentInfoId);

      submissionSet.getDocumentSet().add(documentEntry);

      return submissionSet;
   }

   public static XDSSubmissionSet createRegisterXDSSubmissionSet(String patientIdentifier, long siDocumentInfoId)
   {
      XDSSubmissionSet submissionSet = XDSMetaDataTestHelper.createXDSSubmissionSet(patientIdentifier);
      submissionSet.setAction(XDSAction.DOCUMENT_REGISTER);

      XDSDocumentEntry documentEntry = XDSMetaDataTestHelper.createXDSDocumentEntry(null);
      documentEntry.setSiDocumentInfoId(siDocumentInfoId);

      submissionSet.getDocumentSet().add(documentEntry);

      return submissionSet;
   }

   public static XDSPIXV3QueryRequest createXDSPIXV3QueryRequest(long personId, String localAssigningAuthorityOid,
         String localPatientIdentifier, String affinityDomainAssigningAuthorityOid, String senderDeviceOid,
         String senderDeviceAgentOid)
   {
      XDSPIXV3QueryRequest pixV3QueryRequest = new XDSPIXV3QueryRequest();
      pixV3QueryRequest.setPersonId(personId);
      pixV3QueryRequest.setLocalAssigningAuthorityOid(localAssigningAuthorityOid);
      pixV3QueryRequest.setLocalPatientIdentifier(localPatientIdentifier);
      pixV3QueryRequest.setAffinityDomainAssigningAuthorityOid(affinityDomainAssigningAuthorityOid);
      pixV3QueryRequest.setSenderDeviceOid(senderDeviceOid);
      pixV3QueryRequest.setSenderDeviceAgentOid(senderDeviceAgentOid);
      pixV3QueryRequest.setPersonId(personId);

      return pixV3QueryRequest;
   }

   public static XDSCompositeValueObject createXDSCompositeValueObject(XDSValueObject[] valueObjects)
   {
      XDSCompositeValueObject valueObject = new XDSCompositeValueObject();

      valueObject.setValueObjects(valueObjects);

      return valueObject;
   }

}
