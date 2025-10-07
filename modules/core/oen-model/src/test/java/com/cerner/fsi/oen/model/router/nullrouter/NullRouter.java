package com.cerner.fsi.oen.model.router.nullrouter;

import java.util.List;

import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.SendException;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.router.BaseRouter;
import com.cerner.fsi.oen.model.router.Route;
import com.cerner.fsi.oen.model.router.RouteException;

public class NullRouter extends BaseRouter<NullRouterProperties>
{
   public NullRouter()
   {
   }

   protected NullRouterProperties initRouterProperties()
   {
      return new NullRouterProperties();
   }

   protected void doActivate(NullRouterProperties activeRouterProperties)
   {
   }

   protected void doInactivate()
   {
   }

   protected void doRoute(MessageHeaders messageHeaders, MessagePayload<?> messagePayload, List<Route> routes)
         throws RouteException, SendException, InterruptedException
   {
   }
}
