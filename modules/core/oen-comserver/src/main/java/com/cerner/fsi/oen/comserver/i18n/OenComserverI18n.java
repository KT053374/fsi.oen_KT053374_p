package com.cerner.fsi.oen.comserver.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenComserverI18n extends BaseOenI18nFactory
{
   private static final OenComserverI18n instance = new OenComserverI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
