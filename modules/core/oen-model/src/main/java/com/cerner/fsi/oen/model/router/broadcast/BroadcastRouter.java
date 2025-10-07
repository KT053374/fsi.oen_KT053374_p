package com.cerner.fsi.oen.model.router.broadcast;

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

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.broadcast.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.broadcast.description")
public class BroadcastRouter extends BaseRouter<BroadcastRouterProperties>
{
   public BroadcastRouter()
   {
   }

   public BroadcastRouter(ComChannel comChannel)
   {
      super(comChannel);
   }

   @Override
   protected BroadcastRouterProperties initRouterProperties()
   {
      return new BroadcastRouterProperties();
   }

   @Override
   protected void doActivate(BroadcastRouterProperties activeRouterProperties)
   {
   }

   @Override
   protected void doInactivate()
   {
   }

   @Override
   protected void doRoute(MessageHeaders messageHeaders, MessagePayload<?> messagePayload, List<Route> routes)
         throws RouteException, SendException, MessageNotSentException, InterruptedException
   {
      for (Route route : routes)
      {
         route.sendMessage();
      }
   }
}
