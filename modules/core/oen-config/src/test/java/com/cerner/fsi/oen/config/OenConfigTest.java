package com.cerner.fsi.oen.config;

import java.net.URI;

import org.junit.After;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.common.util.ClassMapper;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfigImpl;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.config.step.StepNameUtils;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.BaseOenContext;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.step.test.SimpleTestStep;

public class OenConfigTest extends BaseConfigTest
{
   private static final String TEST_IMPORT_FILE = "/test-import1.xml";

   private static final String TEST_IMPORT_FILE_INVALID = "/test-import-invalid.xml";

   private static final String TEST_TEMPLATE_FILE = "/test-template1.xml";

   private static final String TEST_COMCHANNEL_NAME = "testChannel";

   private static final String TEST_COMCHANNEL_TYPE = "SimpleTestComChannelType";

   private OenContextDao oenContextDao;

   private ClassMapper classMapper;

   @After
   public void tearDown()
   {
      OenContext testContext = oenConfig.getOenContextConfig().get(CONTEXT_NAME);
      if (testContext != null)
      {
         ((BaseOenContext) testContext).setId(null);
      }

      super.tearDown();
   }

   @Test
   public void testLoad()
   {
      oenConfig.load(CONTEXT_NAME);
   }

   @Test
   public void testLoadFromSavedContext()
   {
      OenContextDo oenContextDo = new OenContextDo();
      oenContextDo.setName(CONTEXT_NAME);
      oenContextDao.add(oenContextDo);

      oenConfig.load(CONTEXT_NAME);
   }

   @Test
   public void testSnapshot()
   {
      oenConfig.load(CONTEXT_NAME);
      oenConfig.snapshot(CONTEXT_NAME);
   }

   @Test
   public void testImportAndSave() throws Exception
   {
      oenConfig.load(CONTEXT_NAME);

      oenConfig.importConfigXml(getClass().getResource(TEST_IMPORT_FILE), CONTEXT_NAME);

      oenConfig.save(CONTEXT_NAME);
   }

   @Test
   public void testMultipleImportsExportsAndSaves() throws Exception
   {
      oenConfig.load(CONTEXT_NAME);

      oenConfig.importConfigXml(getClass().getResource(TEST_IMPORT_FILE), CONTEXT_NAME);
      oenConfig.importConfigXml(getClass().getResource(TEST_IMPORT_FILE), CONTEXT_NAME);

      oenConfig.save(CONTEXT_NAME);

      String exportedConfigXml1 = oenConfig.exportConfigXml(CONTEXT_NAME);
      oenConfig.importConfigXml(exportedConfigXml1, CONTEXT_NAME);

      oenConfig.save(CONTEXT_NAME);

      String exportedConfigXml2 = oenConfig.exportConfigXml(CONTEXT_NAME);
      oenConfig.importConfigXml(exportedConfigXml2, CONTEXT_NAME);

      oenConfig.save(CONTEXT_NAME);

      String exportedConfigXml3 = oenConfig.exportConfigXml(CONTEXT_NAME);
      oenConfig.importConfigXml(exportedConfigXml3, CONTEXT_NAME);

      oenConfig.save(CONTEXT_NAME);

      System.out.println("================>CONFIG EXPORT XML<================");
      System.out.println();
      System.out.println(exportedConfigXml3);
      System.out.println();
      System.out.println("================>CONFIG EXPORT XML<================");
   }

   @Test
   public void testRollbackImport() throws Exception
   {
      oenConfig.load(CONTEXT_NAME);
      oenConfig.snapshot(CONTEXT_NAME);
      oenConfig.importConfigXml(getClass().getResource(TEST_IMPORT_FILE), CONTEXT_NAME);

      Assert.assertNotNull(oenConfig.getStepConfig().get(generateSimpleTestStepName(SimpleTestStep.DEFAULT_PROP)));

      oenConfig.rollback(CONTEXT_NAME);

      // Step from import should have been deleted in rollback.
      Assert.assertNull(oenConfig.getStepConfig().get(STEP_NAME));

      // Should be able to re-register step.
      Step step = oenConfig.getStepConfig().create(STEP_NAME, SimpleTestStep.class, null);
      oenConfig.getStepConfig().registerNew(step, true);
   }

   @Test
   @Ignore
   public void testApplyTemplateAndSave() throws Exception
   {
      oenConfig.load(CONTEXT_NAME);

      oenConfig.applyTemplateXml(getClass().getResource(TEST_TEMPLATE_FILE), CONTEXT_NAME);

      final String templateName = "SimpleMock";

      ComChannel comChannel = oenConfig.getComChannelConfig().get(CONTEXT_NAME).get(TEST_COMCHANNEL_NAME + 1);
      Assert.assertEquals(TEST_COMCHANNEL_TYPE, comChannel.getType());
      Assert.assertEquals(templateName, comChannel.getTemplate());

      oenConfig.save(CONTEXT_NAME);

      // Ensure the template pseudo-property is saved.
      Assert.assertEquals(
            templateName,
            (String) jdbcQuery("select property_value_txt from si_oen_property where property_name = ?",
                  ComChannelConfigImpl.PSEUDO_PROPERTY_COMCHANNEL_TEMPLATE).get(0).get("PROPERTY_VALUE_TXT"));

      // Reload
      oenConfig.clear();
      Assert.assertFalse(oenConfig.isLoaded(CONTEXT_NAME));
      oenConfig.load(CONTEXT_NAME);

      comChannel = oenConfig.getComChannelConfig().get(CONTEXT_NAME).get(TEST_COMCHANNEL_NAME + 1);
      Assert.assertEquals(TEST_COMCHANNEL_TYPE, comChannel.getType());
      Assert.assertEquals(templateName, comChannel.getTemplate());
   }

   @Test
   @Ignore
   public void testMigrateStandardTemplatesAndSave() throws Exception
   {
      oenConfig.load(CONTEXT_NAME);

      oenConfig.applyTemplateXml(getClass().getResource(TEST_TEMPLATE_FILE), CONTEXT_NAME);

      final String templateName = "SimpleMock";

      ComChannel comChannel = oenConfig.getComChannelConfig().get(CONTEXT_NAME).get(TEST_COMCHANNEL_NAME + 1);
      Assert.assertEquals(TEST_COMCHANNEL_TYPE, comChannel.getType());
      Assert.assertEquals(templateName, comChannel.getTemplate());

      // Flush session so database is updated.
      oenSessionFactory.getCurrentSession().flush();

      oenConfig.save(CONTEXT_NAME);

      oenConfig.migrateStandardTemplateComChannels(CONTEXT_NAME);

      // Flush session so database is updated.
      oenSessionFactory.getCurrentSession().flush();

      comChannel = oenConfig.getComChannelConfig().get(CONTEXT_NAME).get(TEST_COMCHANNEL_NAME + 1);
      Assert.assertEquals(TEST_COMCHANNEL_TYPE, comChannel.getType());
      Assert.assertEquals(templateName, comChannel.getTemplate());

      oenConfig.save(CONTEXT_NAME);
   }

   @Test
   public void testDelete() throws Exception
   {
      oenConfig.load(CONTEXT_NAME);
      oenConfig.snapshot(CONTEXT_NAME);
      oenConfig.importConfigXml(getClass().getResource(TEST_IMPORT_FILE), CONTEXT_NAME);
      oenConfig.save(CONTEXT_NAME);

      // Flush session so database is updated.
      oenSessionFactory.getCurrentSession().flush();

      int count = jdbcTemplate.queryForObject("select count(*) from si_oen_context", Integer.class);
      Assert.assertEquals(1, count);
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_comchannel", Integer.class);
      Assert.assertTrue(count > 0);
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_endpoint", Integer.class);
      Assert.assertTrue(count > 0);
      int stepCount = jdbcTemplate.queryForObject("select count(*) from si_oen_step", Integer.class);
      Assert.assertTrue(count > 0);
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_work_pool", Integer.class);
      Assert.assertTrue(count > 0);

      oenConfig.delete(CONTEXT_NAME);

      // Flush session so database is updated.
      oenSessionFactory.getCurrentSession().flush();

      count = jdbcTemplate.queryForObject("select count(*) from si_oen_context", Integer.class);
      Assert.assertEquals(0, count);
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_comchannel", Integer.class);
      Assert.assertEquals(0, count);
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_endpoint", Integer.class);
      Assert.assertEquals(0, count);
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_step", Integer.class);
      Assert.assertEquals(stepCount, count); // Steps should be unaffected by deleting.
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_work_pool", Integer.class);
      Assert.assertEquals(0, count);
   }

   @Test
   @Ignore
   public void testLoadInvalidComChannel() throws Exception
   {
      oenConfig.load(CONTEXT_NAME);
      oenConfig.importConfigXml(getClass().getResource(TEST_IMPORT_FILE), CONTEXT_NAME);
      oenConfig.save(CONTEXT_NAME);
      oenConfig.commit(CONTEXT_NAME);

      // Flush session so database is updated.
      oenSessionFactory.getCurrentSession().flush();

      oenConfig.clear(CONTEXT_NAME);
      classMapper.unload(new URI("urn:cerner:fsi:oen:test:model")); // FIXME

      oenConfig.load(CONTEXT_NAME);

      Assert.assertEquals(2, oenConfig.getComChannelConfig().get(CONTEXT_NAME).getAllRegistered().size());
   }

   private static String generateSimpleTestStepName(String prop)
   {
      return SimpleTestStep.class.getSimpleName() + "[" + StepNameUtils.hashCode(new SimpleTestStep(prop)) + "]";
   }

   @Autowired
   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }

   @Autowired
   public void setOenClassMappings(ClassMappings oenClassMappings)
   {
      this.classMapper = (ClassMapper) oenClassMappings;
   }
}
