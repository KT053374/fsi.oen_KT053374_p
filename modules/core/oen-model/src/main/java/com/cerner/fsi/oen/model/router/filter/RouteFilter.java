package com.cerner.fsi.oen.model.router.filter;

import com.cerner.fsi.oen.model.router.RouteList;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface RouteFilter
{
   void filterRouteList(RouteList routeList) throws RouteFilterException;
}
