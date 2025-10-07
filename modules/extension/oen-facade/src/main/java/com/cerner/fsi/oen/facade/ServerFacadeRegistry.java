package com.cerner.fsi.oen.facade;

import java.util.HashMap;
import java.util.Map;

public class ServerFacadeRegistry
{
   private static final ServerFacadeRegistry instance = new ServerFacadeRegistry();

   private final Map<String, OenServerFacade> facades = new HashMap<String, OenServerFacade>();

   private ServerFacadeBuilder facadeBuilder;

   private volatile boolean active;

   private ServerFacadeRegistry()
   {
   }

   public static ServerFacadeRegistry get()
   {
      return instance;
   }

   public synchronized void registerFacade(OenServerFacade facade)
   {
      facades.put(facade.getServerDefinition().getName(), facade);

      if (active)
      {
         buildFacade(facade);
      }
   }

   public synchronized OenServerFacade getFacade(String facadeName)
   {
      OenServerFacade facade = facades.get(facadeName);
      if (facade == null)
      {
         throw new IllegalArgumentException("facadeName = " + facadeName);
      }

      return facade;
   }

   public synchronized void activate()
   {
      active = true;

      for (OenServerFacade facade : facades.values())
      {
         buildFacade(facade);
      }
   }

   public boolean isActive()
   {
      return active;
   }

   private void buildFacade(OenServerFacade facade)
   {
      ServerFacadeBuilder facadeBuilder = this.facadeBuilder;
      if (facadeBuilder == null)
      {
         throw new NullPointerException("definitionBuilder");
      }

      facadeBuilder.build(facade);
   }

   public void setServerFacadeBuilder(ServerFacadeBuilder facadeBuilder)
   {
      this.facadeBuilder = facadeBuilder;
   }

}
