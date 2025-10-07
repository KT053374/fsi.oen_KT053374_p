package com.cerner.fsi.oen.plugin.connection.socket.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenSocketConnI18n extends BaseOenI18nFactory
{
   private static final OenSocketConnI18n instance = new OenSocketConnI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
