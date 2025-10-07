package com.cerner.fsi.oen.plugin.step.core.script;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.script.loader.ScriptLoader;
import com.cerner.fsi.oen.script.loader.ScriptLoaderRegistry;

public abstract class BaseScriptStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(BaseScriptStep.class);

   private static final String DEFAULT_SCRIPT_LOADER_NAME = "groovy";

   private volatile ScriptLoader scriptLoader;

   @Property
   // FIXME had to remove @PropertyHidden because DescribedProperties.map ignores hidden and this is
   // used by ConfigGeneratorImpl.
   private volatile String scriptLoaderName = DEFAULT_SCRIPT_LOADER_NAME;

   public BaseScriptStep()
   {
   }

   protected synchronized ScriptLoader getScriptLoader(OenContext oenContext)
   {
      if (scriptLoader == null)
      {
         final ScriptLoaderRegistry scriptLoaderRegistry = oenContext.getObject(ScriptLoaderRegistry.class,
               ScriptLoaderRegistry.SCRIPT_LOADER_REGISTRY_NAME);

         if (scriptLoaderRegistry == null)
         {
            throw new IllegalStateException();
         }

         scriptLoader = scriptLoaderRegistry.getScriptLoader(scriptLoaderName);

         if (scriptLoader == null)
         {
            throw new IllegalArgumentException(OenCoreStepI18n.get("oen.step.basescriptstep.no_scriptmanager_found",
                  scriptLoaderName, this.getClass().getName()));
         }
      }

      return scriptLoader;
   }

   public String getScriptLoaderName()
   {
      return scriptLoaderName;
   }

   public void setScriptLoaderName(String scriptLoaderName)
   {
      this.scriptLoaderName = scriptLoaderName;
   }
}
