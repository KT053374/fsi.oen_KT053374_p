
package com.cerner.fsi.oen.common.test.i18n;

import org.junit.Assert;

import org.junit.BeforeClass;
import org.junit.Test;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

public class OenI18nFactoryTest
{
   private static final String RESULT = "This is an I18N test. Success!";
   
   @BeforeClass
   public static void setUpClass()
   {
      System.setProperty(BaseOenI18nFactory.SYSTEM_PROPERTY_LOG_I18N_ERRORS, "true");
   }
   
   @Test
   public void testGetI18n()
   {
      String i18n = OenCommonTestI18n.get("oen.common.test", "Success");
      
      Assert.assertEquals(RESULT, i18n);
   }
}
