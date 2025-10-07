package com.cerner.fsi.oen.test.core;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.comserver.OenComserver;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.test.core.util.OenCoreTestUtils;

@RunWith(SpringJUnit4ClassRunner.class)
public abstract class BaseOenMessageFlowTest extends BaseOenIntegrationTest
{
   public static final String TEMPLATE_INPUT_DIR = "template-input/";

   protected static int DEFAULT_NUMBER_OF_MESSAGES = 1;

   protected static final int TIMEOUT_MS = 600000;

   protected OenCoreTestUtils oenCoreTestUtils;

   protected OenContext oenContext;

   protected OenConfig oenConfig;

   protected OenComserver oenComserver;

   private static ApplicationContextLifecycle applicationContextLifecycle;

   static
   {
      System.setProperty("oen.plugin.waitForMappings", String.valueOf(false));
   }

   private static class ApplicationContextLifecycle
   {
      final OenContext oenContext;

      final OenConfig oenConfig;

      final OenComserver oenComserver;

      ApplicationContextLifecycle(OenContext oenContext, OenConfig oenConfig, OenComserver oenComserver)
      {
         this.oenContext = oenContext;
         this.oenConfig = oenConfig;
         this.oenComserver = oenComserver;
      }
   }

   protected String getImportFileName()
   {
      return null;
   }

   protected String[] getTemplateInputFileNames()
   {
      return null;
   }

   @Before
   public void setUp() throws Exception
   {
      oenCoreTestUtils = new OenCoreTestUtils(oenContext, oenConfig);

      setUpOnce();
   }

   private void setUpOnce() throws Exception
   {
      if (applicationContextLifecycle != null)
      {
         return;
      }
      applicationContextLifecycle = new ApplicationContextLifecycle(oenContext, oenConfig, oenComserver);

      oenComserver.load();

      if (oenConfig.isLoaded(oenContext.getName()))
      {
         oenConfig.delete(oenContext.getName());
      }

      String importFile = getImportFileName();
      if (importFile != null)
      {
         oenConfig.importConfigXml(getClass().getClassLoader().getResource(importFile), oenContext.getName());
      }
      String[] templateFiles = getTemplateInputFileNames();
      if (templateFiles != null)
      {
         for (String templateFile : templateFiles)
            oenConfig.applyTemplateXml(getClass().getClassLoader().getResource(TEMPLATE_INPUT_DIR + templateFile),
                  oenContext.getName());
      }

      oenConfig.save(oenContext.getName());
   }

   @After
   public void tearDown() throws Exception
   {
      oenComserver.stop();
   }

   @AfterClass
   public static void tearDownClass() throws Exception
   {
      if (applicationContextLifecycle == null)
      {
         return;
      }

      String contextName = applicationContextLifecycle.oenContext.getName();

      if (applicationContextLifecycle.oenConfig.isLoaded(contextName))
      {
         applicationContextLifecycle.oenConfig.delete(contextName);
      }

      applicationContextLifecycle.oenComserver.clear();
   }

   @Autowired
   public void setOenContext(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   @Autowired
   public void setOenConfig(OenConfig oenConfig)
   {
      this.oenConfig = oenConfig;
   }

   @Autowired
   public void setOenComserver(OenComserver oenComserver)
   {
      this.oenComserver = oenComserver;
   }
}
