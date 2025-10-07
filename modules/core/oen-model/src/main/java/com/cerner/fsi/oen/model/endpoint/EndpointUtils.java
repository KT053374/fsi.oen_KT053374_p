package com.cerner.fsi.oen.model.endpoint;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class EndpointUtils
{
   public static <E extends Endpoint> Map<String, E> endpointMap(Collection<E> endpoints)
   {
      Map<String, E> endpointMap = new HashMap<String, E>(endpoints != null ? endpoints.size() : 0);
      if (endpoints != null)
      {
         for (E endpoint : endpoints)
         {
            endpointMap.put(endpoint.getName(), endpoint);
         }
      }
      return endpointMap;
   }

   public static <E extends Endpoint> Collection<E> dedicatedEndpoints(Collection<E> endpoints)
   {
      Collection<E> dedicatedEndpoints = new HashSet<E>(endpoints != null ? endpoints.size() : 0);
      if (endpoints != null)
      {
         for (E endpoint : endpoints)
         {
            if (endpoint.isDedicated())
            {
               dedicatedEndpoints.add(endpoint);
            }
         }
      }
      return dedicatedEndpoints;
   }

}
