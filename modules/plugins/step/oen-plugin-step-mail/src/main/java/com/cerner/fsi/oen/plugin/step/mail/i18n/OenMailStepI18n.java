package com.cerner.fsi.oen.plugin.step.mail.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenMailStepI18n extends BaseOenI18nFactory
{
   private static final OenMailStepI18n instance = new OenMailStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
