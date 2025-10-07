/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.router.filter;

import com.cerner.fsi.oen.model.router.Route;
import com.cerner.fsi.oen.model.router.RouteList;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class BaseRouteFilter implements RouteFilter
{
   private final String command;

   private final boolean is;

   public BaseRouteFilter(String command, boolean is)
   {
      this.command = command;
      this.is = is;
   }

   /**
    * @see com.cerner.fsi.oen.model.router.filter.RouteFilter#filterRouteList(com.cerner.fsi.oen.model.router.RouteList)
    */
   public void filterRouteList(RouteList routeList)
   {
      for (Route route : routeList.getRoutes())
      {
         boolean retain = is ? isRetainRoute(route) : !isRetainRoute(route);

         if (!retain)
         {
            routeList.removeRoute(route);
         }
      }
   }

   protected abstract boolean isRetainRoute(Route route);

   @Override
   public String toString()
   {
      return command;
   }

}
