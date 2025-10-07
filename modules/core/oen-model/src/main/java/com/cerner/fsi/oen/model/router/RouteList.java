package com.cerner.fsi.oen.model.router;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public class RouteList
{
   private final FlowMessageContext messageContext;

   private volatile List<Route> routes;

   private volatile Map<String, Route> routesMap;

   public RouteList(FlowMessageContext messageContext)
   {
      this.messageContext = messageContext;
   }

   public synchronized void reset()
   {
      final Set<DestinationEndpoint> destinationEndpoints = messageContext.getComChannel().getDestinationEndpoints();

      final List<Route> routes = new ArrayList<Route>(destinationEndpoints.size());
      for (DestinationEndpoint destinationEndpoint : destinationEndpoints)
      {
         routes.add(new Route(messageContext, destinationEndpoint));
      }

      this.routes = routes;

      this.routesMap = new ConcurrentHashMap<String, Route>(routes.size());
      for (Route route : routes)
      {
         routesMap.put(route.getDestinationName(), route);
      }
   }

   public synchronized List<Route> getRoutes()
   {
      return Collections.unmodifiableList(routes != null ? new ArrayList<Route>(routes) : new ArrayList<Route>(0));
   }

   public synchronized boolean removeRoute(Route route)
   {
      boolean removed = routes.remove(route);
      if (removed)
      {
         routesMap.remove(route.getDestinationName());
      }
      return removed;
   }

   public synchronized boolean removeRoute(String destinationName)
   {
      Route route = routesMap.remove(destinationName);
      if (route != null)
      {
         routes.remove(route);
      }
      return route != null;
   }

   public synchronized Route getRoute(String endpointName)
   {
      return routesMap != null ? routesMap.get(endpointName) : null;
   }

   synchronized Collection<DestinationEndpoint> getDestinationEndpoints()
   {
      if (routes == null)
      {
         return new ArrayList<DestinationEndpoint>(0);
      }

      Collection<DestinationEndpoint> destinationEndpoints = new ArrayList<DestinationEndpoint>(routes.size());
      for (Route route : routes)
      {
         destinationEndpoints.add(route.getDestinationEndpoint());
      }

      return destinationEndpoints;
   }

   public String toString()
   {
      return new StringBuilder().append("RouteList[").append("routes=").append(routes).append("]").toString();
   }
}
