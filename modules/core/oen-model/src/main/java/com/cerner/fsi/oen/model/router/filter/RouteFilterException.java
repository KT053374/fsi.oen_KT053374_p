/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.router.filter;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class RouteFilterException extends RuntimeException
{
   private static final long serialVersionUID = -6211989164558227317L;

   public RouteFilterException()
   {
   }

   public RouteFilterException(String message, Throwable cause)
   {
      super(message, cause);
   }

   public RouteFilterException(String message)
   {
      super(message);
   }

   public RouteFilterException(Throwable cause)
   {
      super(cause);
   }
}
