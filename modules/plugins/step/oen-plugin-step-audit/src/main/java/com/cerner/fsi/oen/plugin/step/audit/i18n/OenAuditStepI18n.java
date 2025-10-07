package com.cerner.fsi.oen.plugin.step.audit.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenAuditStepI18n extends BaseOenI18nFactory
{
   private static final OenAuditStepI18n instance = new OenAuditStepI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}
