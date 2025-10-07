package com.cerner.fsi.oen.xml.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenXmlI18n extends BaseOenI18nFactory
{
   private static final OenXmlI18n instance = new OenXmlI18n();

   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }
}