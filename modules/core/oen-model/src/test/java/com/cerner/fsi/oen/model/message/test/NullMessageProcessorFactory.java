package com.cerner.fsi.oen.model.message.test;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.message.MessageProcessor;
import com.cerner.fsi.oen.model.message.MessageProcessorFactory;

public class NullMessageProcessorFactory implements MessageProcessorFactory
{
   public MessageProcessor create(ComChannel channel)
   {
      return new NullMessageProcessor(channel);
   }
}
