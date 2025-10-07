package com.cerner.fsi.oen.plugin.step.hl7v3.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenHl7v3StepI18n extends BaseOenI18nFactory
{
   private static final OenHl7v3StepI18n instance = new OenHl7v3StepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}