package com.cerner.fsi.oen.plugin.step.xds.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenXdsStepI18n extends BaseOenI18nFactory
{
   private static final OenXdsStepI18n instance = new OenXdsStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}