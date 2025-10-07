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
public class ChannelTypeRouteFilter extends BaseRouteFilter
{
   private final String channelType;

   public ChannelTypeRouteFilter(String command, boolean is, String channelType)
   {
      super(command, is);
      this.channelType = channelType;
   }

   /**
    * @see com.cerner.fsi.oen.model.router.filter.BaseRouteFilter#isRetainRoute(com.cerner.fsi.oen.model.router.Route)
    */
   @Override
   protected boolean isRetainRoute(Route route)
   {
      return channelType.equals(route.getChannelType());
   }

   /**
    * @return the channelType
    */
   public String getChannelType()
   {
      return channelType;
   }
}
