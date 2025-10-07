/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.router.filter;

import com.cerner.fsi.oen.model.router.Route;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ConnectionTypeRouteFilter extends BaseRouteFilter
{
   private final String connectionType;

   public ConnectionTypeRouteFilter(String command, boolean is, String connectionType)
   {
      super(command, is);
      this.connectionType = connectionType;
   }

   /**
    * @see com.cerner.fsi.oen.model.router.filter.BaseRouteFilter#isRetainRoute(com.cerner.fsi.oen.model.router.Route)
    */
   @Override
   protected boolean isRetainRoute(Route route)
   {
      return connectionType.equals(route.getConnectionType());
   }

   /**
    * @return the connectionType
    */
   public String getConnectionType()
   {
      return connectionType;
   }
}
