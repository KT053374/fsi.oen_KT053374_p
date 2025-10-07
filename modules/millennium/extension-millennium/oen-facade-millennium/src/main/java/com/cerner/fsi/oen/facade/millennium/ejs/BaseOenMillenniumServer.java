package com.cerner.fsi.oen.facade.millennium.ejs;

import org.slf4j.Logger;

import com.cerner.fsi.oen.facade.OenServerFacade;
import com.cerner.fsi.oen.facade.ServerFacadeDefinition;
import com.cerner.fsi.oen.facade.ServerFacadeDefinition.ChannelFacadeDefinition;
import com.cerner.fsi.oen.facade.ServerFacadeRegistry;
import com.cerner.fsi.oen.millennium.ejs.service.BaseOenComService;
import com.cerner.system.enterprise.server.ServerConfig;
import com.cerner.system.enterprise.server.ServerException;

public abstract class BaseOenMillenniumServer extends BaseOenComService implements OenServerFacade
{
   private ServerFacadeDefinition definition;

   @Override
   protected void init(ServerConfig config) throws ServerException
   {
      definition = new ServerFacadeDefinition();
      definition.setName(config.getServerName());
      definition.setServerInstance(Integer.valueOf((String) config.getInitializationParameters().get("Cadence.InstanceId")));

      definition.getComChannelDefinitions().add(
            new ChannelFacadeDefinition(config.getServiceName(), "ImmunizationHistoryQueryOutboundHub",
                  "ImmunizationHistoryQueryOutboundHub"));

      // Register Server Facade.
      ServerFacadeRegistry.get().registerFacade(this);

      super.init(config);
   }

   @Override
   public ServerFacadeDefinition getServerDefinition()
   {
      return definition;
   }

   @Override
   public Logger getLogger()
   {
      // TODO Auto-generated method stub
      return null;
   }
}
