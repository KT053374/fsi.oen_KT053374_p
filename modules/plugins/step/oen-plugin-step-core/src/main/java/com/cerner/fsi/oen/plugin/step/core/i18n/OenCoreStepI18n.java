package com.cerner.fsi.oen.plugin.step.core.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenCoreStepI18n extends BaseOenI18nFactory
{
   private static final OenCoreStepI18n instance = new OenCoreStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
