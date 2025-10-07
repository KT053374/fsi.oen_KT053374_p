package com.cerner.fsi.oen.common.test.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenCommonTestI18n extends BaseOenI18nFactory
{
   private static final OenCommonTestI18n instance = new OenCommonTestI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}