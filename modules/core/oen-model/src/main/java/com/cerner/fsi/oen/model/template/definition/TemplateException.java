/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class TemplateException extends Exception
{
   private static final long serialVersionUID = 4446220644235058107L;

   public TemplateException()
   {
   }

   public TemplateException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public TemplateException(String message)
   {
      super(message);
   }

   public TemplateException(Throwable cause)
   {
      super(cause);
   }

}
