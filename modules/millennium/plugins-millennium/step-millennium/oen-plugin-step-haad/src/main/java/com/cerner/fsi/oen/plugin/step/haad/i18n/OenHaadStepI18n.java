package com.cerner.fsi.oen.plugin.step.haad.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenHaadStepI18n extends BaseOenI18nFactory
{
   private static final OenHaadStepI18n instance = new OenHaadStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}