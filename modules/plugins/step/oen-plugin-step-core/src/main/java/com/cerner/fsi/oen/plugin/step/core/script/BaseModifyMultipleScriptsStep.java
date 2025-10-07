package com.cerner.fsi.oen.plugin.step.core.script;

import java.util.ArrayList;
import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType.ValidDisplayType;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

public abstract class BaseModifyMultipleScriptsStep extends BaseModifyScriptStep
{
   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptnames.display")
   @PropertyDisplayType(ValidDisplayType.SCRIPT)
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptnames.description")
   @PropertyRequired(true)
   private List<String> scriptNames = new ArrayList<String>();
   
   public BaseModifyMultipleScriptsStep()
   {
   }

   public BaseModifyMultipleScriptsStep(List<String> scriptNames)
   {
      this.scriptNames = scriptNames;
   }

   public List<String> getScriptNames()
   {
      return scriptNames;
   }

   public void setScriptNames(List<String> scriptNames)
   {
      this.scriptNames = scriptNames;
   }
}
