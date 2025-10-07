package com.cerner.fsi.oen.controller.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenControllerI18n extends BaseOenI18nFactory
{
   private static final OenControllerI18n instance = new OenControllerI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
