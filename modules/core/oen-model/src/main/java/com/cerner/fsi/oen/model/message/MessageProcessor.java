package com.cerner.fsi.oen.model.message;

import java.util.List;

import com.cerner.fsi.oen.model.ChannelLevelObject;
import com.cerner.fsi.oen.work.ExceptionHandler;

public interface MessageProcessor extends ChannelLevelObject, ExceptionHandler
{
   void start();

   List<FlowMessageContext> stop() throws InterruptedException;

   void submit(FlowMessageContext messageContext) throws InterruptedException;

   boolean isStarted();

   boolean isSubmitting();

   int getActiveMessagesCount();

   int getSubmittedMessagesCount();

   int getProcessedMessagesCount();

   long getLastSubmittedMessageTime();

   long getLastProcessedMessageTime();
}
