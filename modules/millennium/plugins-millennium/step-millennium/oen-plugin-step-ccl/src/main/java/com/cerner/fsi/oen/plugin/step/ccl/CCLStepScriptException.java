/**
 * Created: Feb 24, 2010
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Feb 24, 2010		JS011247          Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.step.ccl;


/**
 * @author [System Integration]
 *
 */
public class CCLStepScriptException extends Exception
{

   private static final long serialVersionUID = 192578815819107846L;

   private String message;
   /**
    * @param e
    * @param messageContext
    */
   public CCLStepScriptException(String message)
   {
      this.message = message;
   }
   
   public String getMessage ()
   {
      return message;
   }

}
