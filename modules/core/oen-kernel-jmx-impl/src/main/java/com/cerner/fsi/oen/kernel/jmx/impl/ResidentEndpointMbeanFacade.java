package com.cerner.fsi.oen.kernel.jmx.impl;

import java.io.InterruptedIOException;

import javax.management.NotCompliantMBeanException;

import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.model.OenLoggingContext;
import com.cerner.fsi.oen.model.OenLoggingContext.LoggingContext;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.jmx.impl.BaseEndpointMBeanFacade;
import com.cerner.fsi.oen.model.jmx.impl.OenMBeanRegistrar;
import com.cerner.fsi.oen.model.stats.util.EndpointStatsStateConverter;

public class ResidentEndpointMbeanFacade extends BaseEndpointMBeanFacade
{
   public ResidentEndpointMbeanFacade(Endpoint endpoint, EndpointConfig endpointConfig, StepConfig stepConfig,
         ClassMappings classMappings, OenMBeanRegistrar oenMBeanRegistrar) throws NotCompliantMBeanException
   {
      super(endpoint, endpointConfig, stepConfig, classMappings, oenMBeanRegistrar);
   }

   @Override
   public void activate() throws InterruptedIOException
   {
      OenLoggingContext.enter(LoggingContext.ENDPOINT, endpoint);

      try
      {
         endpoint.activate();
      }
      catch (InterruptedException e)
      {
         throw new InterruptedIOException(e.getLocalizedMessage());
      }

      OenLoggingContext.exit();
   }

   @Override
   public void deactivate() throws InterruptedIOException
   {
      OenLoggingContext.enter(LoggingContext.ENDPOINT, endpoint);

      try
      {
         endpoint.inactivate();
      }
      catch (InterruptedException e)
      {
         throw new InterruptedIOException(e.getLocalizedMessage());
      }

      OenLoggingContext.exit();
   }

   @Override
   public boolean isActive()
   {
      return endpoint.isActive();
   }

   @Override
   public boolean isError()
   {
      return endpoint.isError();
   }

   @Override
   public int getConnectionState()
   {
      return EndpointStatsStateConverter.convertConnectionState(endpoint);
   }

   @Override
   public long getLastReceivedTimestamp()
   {
      return endpoint.isSource() ? ((SourceEndpoint) endpoint).getLastReceivedTimestamp() : Endpoint.INT_VALUE_NOT_SET;
   }

   @Override
   public long getLastSentTimestamp()
   {
      return endpoint.isDestination() ? ((DestinationEndpoint) endpoint).getLastSentTimestamp() : Endpoint.INT_VALUE_NOT_SET;
   }

   @Override
   public int getPendingMessagesCount()
   {
      ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();

      return connectionAdapter != null ? connectionAdapter.getPendingMessagesCount() : ConnectionAdapter.INT_VALUE_UNDEFINED;
   }
}