package com.cerner.fsi.oen.comserver.jmx;

import java.io.IOException;
import java.util.Map;

import javax.management.ObjectName;

import com.cerner.fsi.oen.common.jmx.DeletableMBean;
import com.cerner.fsi.oen.common.jmx.NameableMBean;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionMBean;

public interface ComChannelMBean extends NameableMBean, DeletableMBean, SubscriptionMBean
{
   void open() throws IOException;

   void close() throws IOException;

   void addSourceEndpoint(String name) throws IOException;

   void removeSourceEndpoint(String name) throws IOException;

   void addDestinationEndpoint(String name) throws IOException;

   void removeDestinationEndpoint(String name) throws IOException;

   ObjectName[] getSourceEndpoints() throws IOException;

   ObjectName[] getDestinationEndpoints() throws IOException;

   int getChannelState() throws IOException;

   boolean isOpen() throws IOException;

   boolean isError() throws IOException;

   boolean isAutoStart() throws IOException;

   void setAutoStart(boolean autoStart) throws IOException;

   boolean isProcessingMessages() throws IOException;

   int getActiveMessagesCount() throws IOException;

   int getSubmittedMessagesCount() throws IOException;

   int getProcessedMessagesCount() throws IOException;

   long getLastSubmittedMessageTime() throws IOException;

   long getLastCompletedMessageTime() throws IOException;

   Map<String, String> getComChannelProperties() throws IOException;

   void setComChannelProperty(String name, String value) throws IOException;

   void setComChannelProperties(Map<String, String> nvPairs) throws IOException;

   Map<String, String> getRouterProperties() throws IOException;

   void setRouterProperty(String name, String value) throws IOException;

   void setRouterProperties(Map<String, String> nvPairs) throws IOException;

   ObjectName getComserver() throws IOException;
}
