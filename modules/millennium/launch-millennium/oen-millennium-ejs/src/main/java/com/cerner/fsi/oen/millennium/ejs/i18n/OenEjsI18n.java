package com.cerner.fsi.oen.millennium.ejs.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenEjsI18n extends BaseOenI18nFactory
{
   private static final OenEjsI18n instance = new OenEjsI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
