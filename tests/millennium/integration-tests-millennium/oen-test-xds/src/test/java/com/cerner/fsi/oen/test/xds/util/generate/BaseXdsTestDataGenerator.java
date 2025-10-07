package com.cerner.fsi.oen.test.xds.util.generate;

import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.queue.model.ManagedQueueFactory;

public abstract class BaseXdsTestDataGenerator extends BaseTestDataGenerator
{
   private static final String DEFAULT_PROPERTY_DOMAIN = "test";

   private static final String PROPERTY_DOMAIN = "oen.xds.test.domain";

   private static final String PROPERTY_CONTRIBUTOR_NAME = "oen.xds.test.contributor_name";

   private static final String PROPERTY_LISTENER_ALIAS = "oen.xds.test.listener_alias";

   private static final String PROPERTY_CONTRIBUTOR_SYSTEM_CD = "oen.xds.test.contributor_system_cd";

   private static final String PROPERTY_SENDING_ORG_ID = "oen.xds.test.sending_org_id";

   private static final String PROPERTY_PERSON_ID = "oen.xds.test.person_id";

   private static final String PROPERTY_PATIENT_IDENTIFIER = "oen.xds.test.patient_identifier";

   private static final String PROPERTY_LOCAL_PATIENT_IDENTIFIER = "oen.xds.test.local_patient_identifier";

   private static final String PROPERTY_LOCAL_ASSIGNING_AUTHORITY_OID = "oen.xds.test.local_assigning_authority_oid";

   private static final String PROPERTY_AFFINITY_DOMAIN_ASSIGNING_AUTHORITY_OID = "oen.xds.test.affinity_domain_assigning_authority_oid";

   private static final String PROPERTY_AFFINITY_DOMAIN_OID = "oen.xds.test.affinity_domain_oid";

   protected String domain = DEFAULT_PROPERTY_DOMAIN;

   protected String contributorName;

   protected String listenerAlias;

   protected long contributorSystemCd;

   protected long sendingOrgId;

   protected long personId;

   protected String patientIdentifier;

   protected String localPatientIdentifier;

   protected String localAssigningAuthorityOid = "1.2.3";

   protected String affinityDomainAssigningAuthorityOid = "4.5.6";

   protected String affinityDomainOid = "7.8.9";

   private ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory;

   protected XdsManagedQueuePopulator xdsManagedQueuePopulator;

   public BaseXdsTestDataGenerator()
   {
   }

   public BaseXdsTestDataGenerator(String domain, String contributorName, String listenerAlias, long contributorSystemCd,
         long sendingOrgId, long personId, String patientIdentifier, String localPatientIdentifier,
         String localAssigningAuthorityOid, String affinityDomainAssigningAuthorityOid, String affinityDomainOid)
   {
      this.domain = domain;
      this.contributorName = contributorName;
      this.listenerAlias = listenerAlias;
      this.contributorSystemCd = contributorSystemCd;
      this.sendingOrgId = sendingOrgId;
      this.personId = personId;
      this.patientIdentifier = patientIdentifier;
      this.localPatientIdentifier = localPatientIdentifier;
      this.localAssigningAuthorityOid = localAssigningAuthorityOid;
      this.affinityDomainAssigningAuthorityOid = affinityDomainAssigningAuthorityOid;
      this.affinityDomainOid = affinityDomainOid;
   }

   @Override
   protected void doInit()
   {
      domain = String.valueOf(getProperty(PROPERTY_DOMAIN, domain));
      contributorName = String.valueOf(getProperty(PROPERTY_CONTRIBUTOR_NAME, contributorName));
      listenerAlias = String.valueOf(getProperty(PROPERTY_LISTENER_ALIAS, listenerAlias));
      contributorSystemCd = Long.valueOf(getProperty(PROPERTY_CONTRIBUTOR_SYSTEM_CD, contributorSystemCd));
      sendingOrgId = Long.valueOf(getProperty(PROPERTY_SENDING_ORG_ID, sendingOrgId));

      personId = Long.valueOf(getProperty(PROPERTY_PERSON_ID, personId));
      patientIdentifier = String.valueOf(getProperty(PROPERTY_PATIENT_IDENTIFIER, patientIdentifier));
      localPatientIdentifier = String.valueOf(getProperty(PROPERTY_LOCAL_PATIENT_IDENTIFIER, localPatientIdentifier));
      localAssigningAuthorityOid = String.valueOf(getProperty(PROPERTY_LOCAL_ASSIGNING_AUTHORITY_OID, localAssigningAuthorityOid));
      affinityDomainAssigningAuthorityOid = String.valueOf(getProperty(PROPERTY_AFFINITY_DOMAIN_ASSIGNING_AUTHORITY_OID,
            affinityDomainAssigningAuthorityOid));
      affinityDomainOid = String.valueOf(getProperty(PROPERTY_AFFINITY_DOMAIN_OID, affinityDomainOid));

      xdsManagedQueuePopulator = new XdsManagedQueuePopulator(managedQueueFactory, contributorName, listenerAlias);
      xdsManagedQueuePopulator.init();
   }

   @Autowired
   public void setManagedQueueFactory(ManagedQueueFactory<?, ?, ?, ?> managedQueueFactory)
   {
      this.managedQueueFactory = managedQueueFactory;
   }

}
