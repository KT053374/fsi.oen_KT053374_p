package com.cerner.fsi.oen.millennium.ejs.service.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenComServiceEjsI18n extends BaseOenI18nFactory
{
   private static final OenComServiceEjsI18n instance = new OenComServiceEjsI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
