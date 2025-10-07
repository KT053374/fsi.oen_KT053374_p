package com.cerner.fsi.oen.security.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenSecurityI18n extends BaseOenI18nFactory
{
   private static final OenSecurityI18n instance = new OenSecurityI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
