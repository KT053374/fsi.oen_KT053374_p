/**
 * Created: Aug 21, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Aug 21, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.step.ccl.i18n;

import com.cerner.fsi.oen.common.i18n.BaseOenI18nFactory;

/**
 * @author [System Integration]
 *
 */
public class CclStepI18n extends BaseOenI18nFactory
{
   
   private static final String BASE_NAME = "cclstep-i18n";
   
   private static final CclStepI18n instance = new CclStepI18n(BASE_NAME);

   /**
    * @param baseName
    */
   public CclStepI18n(String baseName)
   {
      super(baseName);
   }
   
   public static String get(String key, Object... arguments)
   {
      return get(instance.resourceBundle, key, arguments);
   }

}
