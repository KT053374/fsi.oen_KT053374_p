package com.cerner.fsi.oen.test.xds;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.Assert;

import org.junit.After;
import org.junit.Before;

import com.cerner.fsi.document.storage.access.SiDocumentInfoRepoReltnWriter;
import com.cerner.fsi.document.storage.object.DocumentInfoIds;
import com.cerner.fsi.document.storage.object.SiRepoRegReltn;
import com.cerner.fsi.document.storage.reference.RequestStatusFlag;
import com.cerner.mid.core.ContributorSystemMID;
import com.cerner.mid.user.UserMID;

public abstract class BaseXdsSubmissionSetTest extends BaseXdsTest
{
   protected long siDocumentInfoId;

   protected long siRepoRegReltnId;

   @Before
   @Override
   public void setUp() throws Exception
   {
      siDocumentInfoId = selectSiDocumentInfoId();

      deleteSiRepoRegReltn();

      siRepoRegReltnId = insertSiRepoRegReltn();

      super.setUp();
   }

   private void deleteSiRepoRegReltn()
   {
      jdbcUtils.jdbcUpdate("delete from si_repo_reg_reltn where si_document_info_id = ?", siDocumentInfoId);
   }

   private long insertSiRepoRegReltn()
   {
      SiRepoRegReltn siRepoRegReltn = new SiRepoRegReltn.Builder().siDocumentInfoId(siDocumentInfoId)
            .addRepoReltn(ContributorSystemMID.create(TEST_DOMAIN, TEST_CONTRIBUTOR_SYSTEM_CD), RequestStatusFlag.PENDING)
            .userMID(UserMID.create(TEST_DOMAIN, 1))
            .build();

      SiDocumentInfoRepoReltnWriter siDocumentInfoRepoReltnWriter = SiDocumentInfoRepoReltnWriter.getWriter(TEST_DOMAIN);
      DocumentInfoIds docInfoIds = siDocumentInfoRepoReltnWriter.writeRepoDocReltn(siRepoRegReltn);

      return docInfoIds.getSiRepoRegReltnIds().get(0);
   }

   @After
   @Override
   public void tearDown() throws Exception
   {
      deleteSiRepoRegReltn();

      siDocumentInfoId = 0;
      siRepoRegReltnId = 0;

      super.tearDown();
   }

   protected void assertRequestStatusFlag(RequestStatusFlag requestStatusFlag)
   {
      Assert.assertEquals(
            requestStatusFlag.getFlagValue(),
            ((BigDecimal) jdbcUtils.jdbcQuery("select request_status_flag from si_repo_reg_reltn where si_repo_reg_reltn_id = ?",
                  siRepoRegReltnId)
                  .get(0)
                  .get("REQUEST_STATUS_FLAG")).intValue());
   }

   private long selectSiDocumentInfoId()
   {
      List<Map<String, Object>> results = jdbcUtils.jdbcQuery(
            "select si_document_info_id from si_document_info where person_id = ? and organization_id = ?", TEST_PERSON_ID,
            TEST_ORGANIZATION_ID);
      Assert.assertTrue(results.size() > 0);

      return ((BigDecimal) results.get(0).get("SI_DOCUMENT_INFO_ID")).longValueExact();
   }
}
