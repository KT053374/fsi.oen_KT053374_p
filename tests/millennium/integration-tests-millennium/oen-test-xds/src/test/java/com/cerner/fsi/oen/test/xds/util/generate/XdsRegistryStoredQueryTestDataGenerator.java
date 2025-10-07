//package com.cerner.fsi.oen.test.xds.util.generate;
//
//import java.io.IOException;
//import java.io.Serializable;
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.LinkedList;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
//import com.cerner.fsi.common.constants.datamap.SiCodeSetEnum;
//import com.cerner.fsi.common.constants.query.SiQueryPersonReltnQueryStatusEnum;
//import com.cerner.fsi.oen.queue.model.QueueException;
//import com.cerner.fsi.oen.test.xds.dao.data.SiXdocQueryPersonReltn;
//import com.cerner.fsi.xds.common.XDSCompositeValueObject;
//import com.cerner.fsi.xds.common.XDSValueObject;
//import com.cerner.fsi.xds.common.metadata.query.XDSDocumentEntryStatus;
//import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQuery;
//import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQueryIdentifier;
//import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQueryParamName;
//import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;
//import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;
//import com.cerner.system.code.CodeDirectory;
//import com.cerner.system.code.CodeUID;
//
//public class XdsRegistryStoredQueryTestDataGenerator extends BaseXdsTestDataGenerator
//{
//   private static final String PROPERTY_SI_XDOC_QUERY_PERSON_RELTN_ROWS = "oen.xds.test.si_xdoc_query_person_reltn.rows";
//
//   private int siXdocQueryPersonReltnRows = 1;
//
//   private CodeUID queryingStatusCode;
//
//   private final List<Long> siQueryPersonReltnIds = new LinkedList<Long>();
//
//   private SiXdocQueryPersonReltn parentSiXdocQueryPersonReltn;
//
//   public XdsRegistryStoredQueryTestDataGenerator()
//   {
//   }
//
//   public XdsRegistryStoredQueryTestDataGenerator(int siXdocQueryPersonReltnRows)
//   {
//      this.siXdocQueryPersonReltnRows = siXdocQueryPersonReltnRows;
//   }
//
//   @Override
//   protected void doInit()
//   {
//      super.doInit();
//
//      siXdocQueryPersonReltnRows = Integer.valueOf(getProperty(PROPERTY_SI_XDOC_QUERY_PERSON_RELTN_ROWS, siXdocQueryPersonReltnRows));
//
//      queryingStatusCode = new CodeUID(CodeDirectory.getDirectory()
//            .getCodeSystem(domain)
//            .getCodeSet(SiCodeSetEnum.QueryStatusCode_4002658.getCodeSet())
//            .getCode(SiQueryPersonReltnQueryStatusEnum.QUERYING.getCdfMeaning())
//            .getId());
//
//      parentSiXdocQueryPersonReltn = new SiXdocQueryPersonReltn();
//   }
//
//   /**
//    * For a number of rows equal to {@link #PROPERTY_SI_XDOC_QUERY_PERSON_RELTN_ROWS}, generate one SI_XDOC_QUERY_PERSON_RELTN, a
//    * and related CQM_OENINTERFACE_TR_1 and CQM_OENINTERFACE_QUE rows with a serialized {@link XDSRegistryQuery} and
//    * {@link XDSPIXV3QueryRequest} to simulate an XDS RegistryStoredQuery transaction.
//    */
//   @Override
//   protected void doGenerate() throws QueueException, IOException
//   {
//      session.load(parentSiXdocQueryPersonReltn, new Long(0));
//      session.persist(parentSiXdocQueryPersonReltn);
//
//      for (int row = 0; row < siXdocQueryPersonReltnRows; row++)
//      {
//         System.out.println("Generating row " + row);
//
//         String messageId = UUID.randomUUID().toString();
//
//         System.out.println("message id = " + messageId);
//
//         long siQueryPersonReltnId = insertSiXdocQueryPersonReltn(personId, contributorSystemCd, messageId);
//         siQueryPersonReltnIds.add(siQueryPersonReltnId);
//
//         System.out.println("si_xdoc_query_person_reltn_id = " + siQueryPersonReltnId);
//
//         populateManagedQueue(siQueryPersonReltnId, contributorSystemCd, sendingOrgId, personId, patientIdentifier,
//               localAssigningAuthorityOid, localPatientIdentifier, affinityDomainAssigningAuthorityOid, affinityDomainOid,
//               messageId);
//      }
//   }
//
//   private long insertSiXdocQueryPersonReltn(long personId, long contributorSystemCd, String messageId)
//   {
//      SiXdocQueryPersonReltn siXdocQueryPersonReltn = new SiXdocQueryPersonReltn();
//      siXdocQueryPersonReltn.setPersonId(new BigDecimal(personId));
//      siXdocQueryPersonReltn.setContributorSystemCd(new BigDecimal(contributorSystemCd));
//      siXdocQueryPersonReltn.setMessageType("QueryForDocuments");
//      siXdocQueryPersonReltn.setInternalMessageIdent(messageId);
//      siXdocQueryPersonReltn.setMessageSequence(new BigDecimal(0));
//      siXdocQueryPersonReltn.setSiMessageLogId(new BigDecimal(0));
//      siXdocQueryPersonReltn.setAckSiMessageLogId(new BigDecimal(0));
//      siXdocQueryPersonReltn.setQueryStatusCd(new BigDecimal(queryingStatusCode.getValue()));
//      siXdocQueryPersonReltn.setQueryFromDtTm(new Date());
//      siXdocQueryPersonReltn.setQueryStartDtTm(new Date());
//      siXdocQueryPersonReltn.setQueryStopDtTm(new Date());
//      siXdocQueryPersonReltn.setUpdtApplctx(new BigDecimal(0));
//      siXdocQueryPersonReltn.setUpdtTask(new BigDecimal(0));
//      siXdocQueryPersonReltn.setUpdtId(new BigDecimal(0));
//      siXdocQueryPersonReltn.setUpdtCnt(new BigDecimal(1));
//      siXdocQueryPersonReltn.setUpdtDtTm(new Date());
//
//      siXdocQueryPersonReltn.setSiXdocQueryPersonReltn(parentSiXdocQueryPersonReltn);
//
//      session.persist(siXdocQueryPersonReltn);
//      session.flush();
//
//      return siXdocQueryPersonReltn.getSiXdocQueryPersonReltnId();
//   }
//
//   private void populateManagedQueue(long siXdocQueryPersonReltnId, long contributorSystemCd, long sendingOrgId, long personId,
//         String patientIdentifier, String localAssigningAuthorityOid, String localPatientIdentifier,
//         String affinityDomainAssigningAuthorityOid, String affinityDomainOid, String messageId) throws QueueException, IOException
//   {
//      Map<String, Serializable> headers = new HashMap<String, Serializable>();
//      headers.put("oen.message.id", messageId);
//      headers.put("oen.person_id", personId);
//      headers.put("oen.organization_id", sendingOrgId);
//      headers.put("oen.xds.si_xdoc_query_person_reltn_id", siXdocQueryPersonReltnId);
//      headers.put("oen.xds.affinity_domain_oid", affinityDomainOid);
//
//      // headers.put("oen.hl7v3.transmission.receiver.roots", "9.9.9.9");
//      // headers.put("oen.hl7v3.transmission.receiver.telecoms", "http://test.com");
//      // headers.put("oen.hl7v3.transmission.sender.root", "8.8.8.8");
//
//      XDSCompositeValueObject xdsCompositeValueObject = createXDSQuerySet(personId, patientIdentifier, localPatientIdentifier,
//            localAssigningAuthorityOid, affinityDomainAssigningAuthorityOid, true);
//
//      xdsManagedQueuePopulator.enqueueMessage(contributorSystemCd, headers, xdsCompositeValueObject);
//   }
//
//   protected XDSCompositeValueObject createXDSQuerySet(long personId, String patientIdentifier, String localPatientIdentifier,
//         String localAssigningAuthorityOid, String affinityDomainAssigningAuthorityOid, boolean retrieve)
//   {
//      List<XDSValueObject> valueObjects = new ArrayList<XDSValueObject>();
//
//      // With no patient identifier, a PIX request will be needed.
//      if (patientIdentifier == null || patientIdentifier == "null")
//      {
//         patientIdentifier = null;
//
//         valueObjects.add(XdsTestGeneratorUtils.createXDSPIXV3QueryRequest(personId, localAssigningAuthorityOid,
//               localPatientIdentifier, affinityDomainAssigningAuthorityOid, null, null));
//      }
//
//      XDSRegistryQuery findDocumentsQuery = new XDSRegistryQuery();
//      findDocumentsQuery.setReferencesOnly(true);
//      findDocumentsQuery.setQueryIdentifier(XDSRegistryQueryIdentifier.FIND_DOCUMENTS);
//      findDocumentsQuery.addQueryParam(XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_PATIENT_ID, patientIdentifier);
//      findDocumentsQuery.addQueryParam(XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_STATUS,
//            XDSDocumentEntryStatus.APPROVED.getUrn());
//
//      XDSRegistryQuery getDocumentsAndAssociations = new XDSRegistryQuery();
//      getDocumentsAndAssociations.setQueryIdentifier(XDSRegistryQueryIdentifier.GET_DOCUMENTS_AND_ASSOCIATIONS);
//      getDocumentsAndAssociations.addQueryParam(XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_ENTRY_UUID, null);
//
//      valueObjects.add(findDocumentsQuery);
//      valueObjects.add(getDocumentsAndAssociations);
//
//      if (retrieve)
//      {
//         valueObjects.add(new XDSRetrieveDocumentSet());
//      }
//
//      XDSCompositeValueObject querySet = new XDSCompositeValueObject();
//      querySet.setValueObjects(valueObjects.toArray(new XDSValueObject[0]));
//
//      return querySet;
//   }
//}
