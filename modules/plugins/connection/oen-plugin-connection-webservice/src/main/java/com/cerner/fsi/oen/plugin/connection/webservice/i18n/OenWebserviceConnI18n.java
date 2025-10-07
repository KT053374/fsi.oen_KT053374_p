package com.cerner.fsi.oen.plugin.connection.webservice.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenWebserviceConnI18n extends BaseOenI18nFactory
{
   private static final OenWebserviceConnI18n instance = new OenWebserviceConnI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}