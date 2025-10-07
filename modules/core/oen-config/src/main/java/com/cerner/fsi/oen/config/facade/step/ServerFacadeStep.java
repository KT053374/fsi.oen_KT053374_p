//package com.cerner.fsi.oen.config.facade.step;
//
//import com.cerner.fsi.oen.facade.OenServerFacade;
//import com.cerner.fsi.oen.facade.ServerFacadeRegistry;
//import com.cerner.fsi.oen.model.comchannel.OpenComChannelEvent;
//import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
//import com.cerner.fsi.oen.model.event.MessageLevelEvent;
//import com.cerner.fsi.oen.model.event.OpenEngineEvent;
//import com.cerner.fsi.oen.model.event.OpenEngineException;
//import com.cerner.fsi.oen.model.step.BaseStep;
//import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
//
//@HandledEventTypes(OpenEngineEvent.class)
//public class ServerFacadeStep extends BaseStep
//{
//   private volatile OenServerFacade oenServerFacade;
//
//   private volatile String facadeName;
//
//   @Override
//   protected void handleEvent(ChannelLevelEvent event) throws OpenEngineException, InterruptedException
//   {
//      OenServerFacade facade = getOenServerFacade(event);
//
//      if (event instanceof OpenComChannelEvent)
//      {
//         facade.onChannelOpen();
//      }
//   }
//
//   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
//   {
//   }
//
//   private synchronized OenServerFacade getOenServerFacade(OpenEngineEvent event)
//   {
//      if (oenServerFacade == null)
//      {
//         oenServerFacade = event.getOenContext().getObject(ServerFacadeRegistry.class).getFacade(facadeName);
//      }
//      return oenServerFacade;
//   }
//
//   public String getFacadeName()
//   {
//      return facadeName;
//   }
//
//   public void setFacadeName(String facadeName)
//   {
//      this.facadeName = facadeName;
//   }
//
//}
