package com.cerner.fsi.oen.model.message.test;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.message.BaseMessageProcessor;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

public class NullMessageProcessor extends BaseMessageProcessor
{
   public NullMessageProcessor(ComChannel channel)
   {
      super(channel);
   }

   @Override
   protected void doStart()
   {
   }

   @Override
   protected void doStop()
   {
   }

   @Override
   protected void doSubmit(FlowMessageContext messageContext)
   {
   }

   @Override
   public void handleException(Exception e)
   {
   }
}
