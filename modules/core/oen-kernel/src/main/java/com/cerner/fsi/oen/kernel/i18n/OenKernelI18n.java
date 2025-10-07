package com.cerner.fsi.oen.kernel.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenKernelI18n extends BaseOenI18nFactory
{
   private static final OenKernelI18n instance = new OenKernelI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
