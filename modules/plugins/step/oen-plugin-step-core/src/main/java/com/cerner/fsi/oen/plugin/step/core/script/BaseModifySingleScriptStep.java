
package com.cerner.fsi.oen.plugin.step.core.script;

import java.util.Collections;
import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType.ValidDisplayType;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

public abstract class BaseModifySingleScriptStep extends BaseModifyScriptStep
{
   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.display")
   @PropertyDisplayType(ValidDisplayType.SCRIPT)
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.description")
   @PropertyRequired(true)
   private String scriptName;
   
   public BaseModifySingleScriptStep()
   {
   }
   
   public BaseModifySingleScriptStep(String scriptName)
   {
      this.scriptName = scriptName;
   }
   
   protected List<String> getScriptNames()
   {
      return Collections.singletonList(scriptName);
   }
   
   public String getScriptName()
   {
      return scriptName;
   }
   
   public void setScriptName(String scriptName)
   {
      this.scriptName = scriptName;
   }
}
