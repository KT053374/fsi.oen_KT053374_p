package com.cerner.fsi.oen.script.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenScriptI18n extends BaseOenI18nFactory
{
   private static final OenScriptI18n instance = new OenScriptI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
