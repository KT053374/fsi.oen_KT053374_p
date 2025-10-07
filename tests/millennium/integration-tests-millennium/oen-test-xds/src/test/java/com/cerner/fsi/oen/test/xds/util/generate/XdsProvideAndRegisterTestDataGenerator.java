//package com.cerner.fsi.oen.test.xds.util.generate;
//
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.LinkedList;
//import java.util.List;
//
//import com.cerner.fsi.document.storage.reference.RequestStatusFlag;
//import com.cerner.fsi.oen.queue.model.QueueException;
//import com.cerner.fsi.oen.test.xds.dao.data.SiDocumentInfo;
//import com.cerner.fsi.oen.test.xds.dao.data.SiRepoRegReltn;
//import com.cerner.fsi.xds.common.XDSCompositeValueObject;
//import com.cerner.fsi.xds.common.XDSValueObject;
//import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;
//import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;
//
//public class XdsProvideAndRegisterTestDataGenerator extends BaseXdsTestDataGenerator
//{
//   public static final String DEFAULT_ATTACHMENT_NAME = "/cda_example.xml";
//
//   private static final String PROPERTY_SI_DOCUMENT_INFO_ROWS = "oen.xds.test.si_document_info.rows";
//
//   private static final String PROPERTY_ATTACHMENT_NAME = "oen.xds.test.attachment_name";
//
//   private int siDocumentInfoRows = 1;
//
//   private String attachmentName = DEFAULT_ATTACHMENT_NAME;
//
//   private final List<Long> siDocumentInfoIds = new LinkedList<Long>();
//
//   private final List<Long> siRepoRegReltnIds = new LinkedList<Long>();
//
//   public XdsProvideAndRegisterTestDataGenerator()
//   {
//   }
//
//   public XdsProvideAndRegisterTestDataGenerator(int siDocumentInfoRows, String attachmentName, String domain,
//         String contributorName, String listenerAlias, long contributorSystemCd, long sendingOrgId, long personId,
//         String patientIdentifier, String localPatientIdentifier, String localAssigningAuthorityOid,
//         String affinityDomainAssigningAuthorityOid, String affinityDomainOid)
//   {
//      super(domain, contributorName, listenerAlias, contributorSystemCd, sendingOrgId, personId, patientIdentifier,
//            localPatientIdentifier, localAssigningAuthorityOid, affinityDomainAssigningAuthorityOid, affinityDomainOid);
//
//      this.siDocumentInfoRows = siDocumentInfoRows;
//      this.attachmentName = attachmentName;
//   }
//
//   @Override
//   protected void doInit()
//   {
//      super.doInit();
//
//      siDocumentInfoRows = Integer.valueOf(getProperty(PROPERTY_SI_DOCUMENT_INFO_ROWS, siDocumentInfoRows));
//      attachmentName = String.valueOf(getProperty(PROPERTY_ATTACHMENT_NAME, attachmentName));
//   }
//
//   /**
//    * For a number of rows equal to {@link #PROPERTY_SI_DOCUMENT_INFO_ROWS}, generate one SI_DOCUMENT_INFO, a related
//    * SI_REPO_REG_RELTN row, and related CQM_OENINTERFACE_TR_1 and CQM_OENINTERFACE_QUE rows with a serialized
//    * {@link XDSSubmissionSet} and {@link XDSPIXV3QueryRequest} to simulate an XDS ProvideAndRegister transaction.
//    */
//   @Override
//   protected void doGenerate() throws QueueException, IOException
//   {
//      for (int row = 0; row < siDocumentInfoRows; row++)
//      {
//         System.out.println("Generating row " + row);
//
//         long siDocumentInfoId = insertSiDocumentInfo(personId, contributorSystemCd);
//         siDocumentInfoIds.add(siDocumentInfoId);
//
//         System.out.println("si_document_info_id = " + siDocumentInfoId);
//
//         long siRepoRegReltnId = insertSiRepoRegReltn(contributorSystemCd, siDocumentInfoId);
//         siRepoRegReltnIds.add(siRepoRegReltnId);
//
//         System.out.println("si_repo_reg_reltn_id = " + siRepoRegReltnId);
//
//         populateManagedQueue(siDocumentInfoId, contributorSystemCd, personId, patientIdentifier, localAssigningAuthorityOid,
//               localPatientIdentifier, affinityDomainAssigningAuthorityOid, attachmentName);
//      }
//   }
//
//   private long insertSiDocumentInfo(long personId, long contributorSystemCd)
//   {
//      SiDocumentInfo siDocumentInfo = new SiDocumentInfo();
//      siDocumentInfo.setPersonId(new BigDecimal(personId));
//      siDocumentInfo.setEventId(new BigDecimal(0));
//      siDocumentInfo.setOrganizationId(new BigDecimal(0));
//      siDocumentInfo.setReportTemplateId(new BigDecimal(0));
//      siDocumentInfo.setOutputContentTypeCd(new BigDecimal(0));
//      siDocumentInfo.setMediaObjectIdentifier(null);
//      siDocumentInfo.setMediaObjectVersionNbr(new BigDecimal(0));
//      siDocumentInfo.setValidFromDtTm(new Date());
//      siDocumentInfo.setBeginQualDtTm(new Date());
//      siDocumentInfo.setEndQualDtTm(new Date());
//      siDocumentInfo.setUpdtApplctx(new BigDecimal(0));
//      siDocumentInfo.setUpdtTask(new BigDecimal(0));
//      siDocumentInfo.setUpdtId(new BigDecimal(0));
//      siDocumentInfo.setUpdtCnt(new BigDecimal(1));
//      siDocumentInfo.setUpdtDtTm(new Date());
//
//      session.persist(siDocumentInfo);
//      session.flush();
//
//      return siDocumentInfo.getSiDocumentInfoId();
//   }
//
//   private long insertSiRepoRegReltn(long contributorSystemCd, long siDocumentInfoId)
//   {
//      SiRepoRegReltn siRepoRegReltn = new SiRepoRegReltn();
//      siRepoRegReltn.setContributorSystemCd(new BigDecimal(contributorSystemCd));
//      siRepoRegReltn.setRequestStatusFlag(new BigDecimal(RequestStatusFlag.PENDING.getFlagValue()));
//      siRepoRegReltn.setSiDocumentInfoId(new BigDecimal(siDocumentInfoId));
//      siRepoRegReltn.setLongTextId(new BigDecimal(0));
//      siRepoRegReltn.setUpdtApplctx(new BigDecimal(0));
//      siRepoRegReltn.setUpdtTask(new BigDecimal(0));
//      siRepoRegReltn.setUpdtId(new BigDecimal(0));
//      siRepoRegReltn.setUpdtCnt(new BigDecimal(1));
//      siRepoRegReltn.setUpdtDtTm(new Date());
//
//      session.persist(siRepoRegReltn);
//      session.flush();
//
//      return siRepoRegReltn.getSiRepoRegReltnId();
//   }
//
//   private void populateManagedQueue(long siDocumentInfoId, long contributorSystemCd, long personId, String patientIdentifier,
//         String localAssigningAuthorityOid, String localPatientIdentifier, String affinityDomainAssigningAuthorityOid,
//         String attachmentName) throws QueueException, IOException
//   {
//      List<XDSValueObject> valueObjects = new ArrayList<XDSValueObject>();
//
//      // With no patient identifier, a PIX request will be needed.
//      if (patientIdentifier == null || patientIdentifier.equals("null"))
//      {
//         patientIdentifier = null;
//
//         valueObjects.add(XdsTestGeneratorUtils.createXDSPIXV3QueryRequest(personId, localAssigningAuthorityOid,
//               localPatientIdentifier, affinityDomainAssigningAuthorityOid, null, null));
//      }
//
//      valueObjects.add(XdsTestGeneratorUtils.createProvideAndRegisterXDSSubmissionSet(patientIdentifier, siDocumentInfoId,
//            attachmentName));
//
//      XDSCompositeValueObject xdsCompositeValueObject = XdsTestGeneratorUtils.createXDSCompositeValueObject(valueObjects.toArray(new XDSValueObject[0]));
//
//      xdsManagedQueuePopulator.enqueueMessage(contributorSystemCd, xdsCompositeValueObject);
//   }
//}
