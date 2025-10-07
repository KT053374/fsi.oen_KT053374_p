package com.cerner.fsi.oen.plugin.connection.comchannel.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenComChannelConnI18n extends BaseOenI18nFactory
{
   private static final OenComChannelConnI18n instance = new OenComChannelConnI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
