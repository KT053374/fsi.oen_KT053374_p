package com.cerner.fsi.oen.plugin.step.millennium.common.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenMillStepI18n extends BaseOenI18nFactory
{
   private static final OenMillStepI18n instance = new OenMillStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
