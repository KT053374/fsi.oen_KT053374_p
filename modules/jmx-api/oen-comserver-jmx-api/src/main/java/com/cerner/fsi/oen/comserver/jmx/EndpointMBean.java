package com.cerner.fsi.oen.comserver.jmx;

import java.io.IOException;
import java.util.Map;

import javax.management.ObjectName;

import com.cerner.fsi.oen.common.jmx.DeletableMBean;
import com.cerner.fsi.oen.common.jmx.NameableMBean;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionMBean;

public interface EndpointMBean extends NameableMBean, DeletableMBean, SubscriptionMBean
{
   void activate() throws IOException;

   void deactivate() throws IOException;

   boolean isSource() throws IOException;

   boolean isDestination() throws IOException;

   boolean isDedicated() throws IOException;

   boolean isExclusionary() throws IOException;

   boolean isActive() throws IOException;

   boolean isError() throws IOException;

   int getConnectionState() throws IOException;

   ObjectName[] getAllRegisteredComChannels() throws IOException;

   ObjectName[] getComChannelsRegisteredAsSource() throws IOException;

   ObjectName[] getComChannelsRegisteredAsDestination() throws IOException;
   
   TypeDescriptor getEndpointDescriptor() throws IOException;

   Map<String, String> getEndpointProperties() throws IOException;

   void setEndpointProperty(String name, String value) throws IOException;

   void setEndpointProperties(Map<String, String> nvPairs) throws IOException;

   TypeDescriptor getConnectionDescriptor() throws IOException;

   Map<String, String> getConnectionProperties() throws IOException;

   void setConnectionProperty(String name, String value) throws IOException;

   void setConnectionProperties(Map<String, String> nvPairs) throws IOException;

   TypeDescriptor getProtocolDescriptor() throws IOException;

   Map<String, String> getProtocolProperties() throws IOException;

   void setProtocolProperty(String name, String value) throws IOException;

   void setProtocolProperties(Map<String, String> nvPairs) throws IOException;

   int getPendingMessagesCount() throws IOException;

   long getLastSentTimestamp() throws IOException;

   long getLastReceivedTimestamp() throws IOException;

   ObjectName getComserver() throws IOException;
}
