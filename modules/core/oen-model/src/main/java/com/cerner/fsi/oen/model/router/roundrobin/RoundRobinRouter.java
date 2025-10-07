package com.cerner.fsi.oen.model.router.roundrobin;

import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.MessageNotSentException;
import com.cerner.fsi.oen.model.message.SendException;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.router.BaseRouter;
import com.cerner.fsi.oen.model.router.Route;
import com.cerner.fsi.oen.model.router.RouteException;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.roundrobin.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.roundrobin.description")
public class RoundRobinRouter extends BaseRouter<RoundRobinRouterProperties>
{
   private volatile int routeIndex;

   public RoundRobinRouter()
   {
   }

   public RoundRobinRouter(ComChannel comChannel)
   {
      super(comChannel);
   }

   @Override
   protected RoundRobinRouterProperties initRouterProperties()
   {
      return new RoundRobinRouterProperties();
   }

   @Override
   protected void doActivate(RoundRobinRouterProperties activeRouterProperties)
   {
   }

   @Override
   protected void doInactivate()
   {
      routeIndex = 0;
   }

   /**
    * @see com.cerner.fsi.oen.model.router.BaseRouter#doRoute(com.cerner.fsi.oen.model.message.MessageHeaders,
    *      com.cerner.fsi.oen.model.message.payload.MessagePayload, java.util.List)
    */
   @Override
   protected void doRoute(MessageHeaders messageHeaders, MessagePayload<?> messagePayload, List<Route> routes)
         throws RouteException, SendException, MessageNotSentException, InterruptedException
   {
      int routesCount = routes.size();

      if (routesCount == 0)
      {
         return;
      }

      if (routeIndex >= routesCount)
      {
         routeIndex = 0;
      }

      Route route = routes.get(routeIndex);

      route.sendMessage();

      routeIndex++;
   }
}
