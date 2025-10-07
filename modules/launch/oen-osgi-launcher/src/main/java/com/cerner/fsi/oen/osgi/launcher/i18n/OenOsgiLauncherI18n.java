package com.cerner.fsi.oen.osgi.launcher.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenOsgiLauncherI18n extends BaseOenI18nFactory
{
   private static final OenOsgiLauncherI18n instance = new OenOsgiLauncherI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
