package com.cerner.fsi.oen.subscription.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenSubscriptionI18n extends BaseOenI18nFactory
{
   private static final OenSubscriptionI18n instance = new OenSubscriptionI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
