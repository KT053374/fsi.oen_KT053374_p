package com.cerner.fsi.oen.model.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenModelI18n extends BaseOenI18nFactory
{
   private static final OenModelI18n instance = new OenModelI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
