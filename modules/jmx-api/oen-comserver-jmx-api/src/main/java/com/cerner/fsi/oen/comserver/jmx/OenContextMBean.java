package com.cerner.fsi.oen.comserver.jmx;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import javax.management.ObjectName;

import com.cerner.fsi.oen.common.jmx.NameableMBean;
import com.cerner.fsi.oen.stats.descriptor.TypeDescriptor;
import com.cerner.fsi.oen.subscription.jmx.SubscriptionBean;

public interface OenContextMBean extends NameableMBean, OenConfigMBean
{
   ObjectName[] getComChannels() throws IOException;

   ObjectName[] getEndpoints() throws IOException;

   Map<String, List<SubscriptionBean>> getComChannelSubscriptions() throws IOException;

   Map<String, List<SubscriptionBean>> getEndpointSubscriptions() throws IOException;

   TypeDescriptor[] getConnectionPlugins() throws IOException;

   TypeDescriptor[] getStepPlugins() throws IOException;

   TypeDescriptor[] getEventPlugins() throws IOException;

   TypeDescriptor[] getProtocolPlugins() throws IOException;

   TypeDescriptor[] getRouterPlugins() throws IOException;

   TypeDescriptor[] getTemplatePlugins() throws IOException;
}
