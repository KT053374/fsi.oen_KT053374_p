package com.cerner.fsi.oen.plugin.step.xml.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenXmlStepI18n extends BaseOenI18nFactory
{
   private static final OenXmlStepI18n instance = new OenXmlStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
