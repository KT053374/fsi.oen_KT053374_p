package com.cerner.fsi.oen.plugin.step.esi.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenEsiStepI18n extends BaseOenI18nFactory
{
   private static final OenEsiStepI18n instance = new OenEsiStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
