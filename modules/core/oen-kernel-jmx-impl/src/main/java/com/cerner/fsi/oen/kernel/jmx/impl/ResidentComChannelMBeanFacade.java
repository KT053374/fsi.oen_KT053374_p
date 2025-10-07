package com.cerner.fsi.oen.kernel.jmx.impl;

import java.io.InterruptedIOException;

import javax.management.NotCompliantMBeanException;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.OenLoggingContext;
import com.cerner.fsi.oen.model.OenLoggingContext.LoggingContext;
import com.cerner.fsi.oen.model.comchannel.CloseComChannelEvent;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.OpenComChannelEvent;
import com.cerner.fsi.oen.model.jmx.impl.BaseComChannelMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.stats.util.ComChannelStatsStateConverter;

public class ResidentComChannelMBeanFacade extends BaseComChannelMBeanFacade
{
   public ResidentComChannelMBeanFacade(ComChannel comChannel, ComChannelConfig comChannelConfig, EndpointConfig endpointConfig,
         StepConfig stepConfig, ClassMappings classMappings, OenMBeanRegistrar oenMBeanRegistrar) throws NotCompliantMBeanException
   {
      super(comChannel, comChannelConfig, endpointConfig, stepConfig, classMappings, oenMBeanRegistrar);
   }

   @Override
   public void open() throws InterruptedIOException
   {
      OenLoggingContext.enter(LoggingContext.CHANNEL, comChannel);

      try
      {
         comChannel.getOenContext().getStepManager().submitEventAsync(new OpenComChannelEvent(comChannel));
      }
      catch (InterruptedException e)
      {
         throw new InterruptedIOException(e.getLocalizedMessage());
      }

      OenLoggingContext.exit();
   }

   @Override
   public void close() throws InterruptedIOException
   {
      OenLoggingContext.enter(LoggingContext.CHANNEL, comChannel);

      try
      {
         comChannel.getOenContext().getStepManager().submitEventAsync(new CloseComChannelEvent(comChannel));
      }
      catch (InterruptedException e)
      {
         throw new InterruptedIOException(e.getLocalizedMessage());
      }

      OenLoggingContext.exit();
   }

   @Override
   public int getChannelState()
   {
      return ComChannelStatsStateConverter.convertComChannelState(comChannel);
   }

   @Override
   public boolean isOpen()
   {
      return comChannel.isOpen();
   }

   @Override
   public boolean isError()
   {
      return comChannel.isError();
   }

   @Override
   public boolean isProcessingMessages()
   {
      return comChannel.getActiveMessagesCount() > 0;
   }

   @Override
   public int getSubmittedMessagesCount()
   {
      return comChannel.getSubmittedMessagesCount();
   }

   @Override
   public int getActiveMessagesCount()
   {
      return comChannel.getActiveMessagesCount();
   }

   @Override
   public int getProcessedMessagesCount()
   {
      return comChannel.getProcessedMessagesCount();
   }

   @Override
   public long getLastSubmittedMessageTime()
   {
      return comChannel.getLastSubmittedMessageTime();
   }

   @Override
   public long getLastCompletedMessageTime()
   {
      return comChannel.getLastProcessedMessageTime();
   }
}
