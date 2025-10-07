package com.cerner.fsi.oen.test.core.util;

import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.comserver.OenComserver;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.model.context.OenContext;

public abstract class OenIntegrationTestSupport implements Initializable, Disposable
{
   public static final String TEMPLATE_INPUT_DIR = "template-input/";

   protected final OenContext oenContext;

   protected final OenConfig oenConfig;

   protected final OenComserver oenComserver;

   private boolean init;

   protected abstract String getImportFileName();

   protected abstract String[] getTemplateInputFileNames();

   public OenIntegrationTestSupport(OenComserver oenComserver, OenConfig oenConfig)
   {
      this.oenContext = oenComserver.getOenContext();
      this.oenConfig = oenConfig;
      this.oenComserver = oenComserver;
   }

   @Override
   public void init() throws Exception
   {
      if (init)
      {
         return;
      }

      oenComserver.load();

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

      init = true;
   }

   @Override
   public boolean isInit()
   {
      return init;
   }

   @Override
   public void dispose() throws Exception
   {
      oenComserver.stop();

      if (oenConfig.isLoaded(oenContext.getName()))
      {
         oenConfig.delete(oenContext.getName());
      }

      oenComserver.clear();

      init = false;
   }
}
