package com.cerner.fsi.oen.remote.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenRemoteI18n extends BaseOenI18nFactory
{
   private static final OenRemoteI18n instance = new OenRemoteI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
