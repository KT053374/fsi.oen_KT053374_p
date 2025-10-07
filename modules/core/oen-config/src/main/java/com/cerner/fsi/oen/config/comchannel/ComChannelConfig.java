package com.cerner.fsi.oen.config.comchannel;

import java.util.Map;

import com.cerner.fsi.oen.config.ContextualConfig;
import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.schema.xml.bind.config.ComChannelType;

/**
 * Configuration API for ComChannel domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface ComChannelConfig extends ContextualConfig<ComChannel, ComChannelDo, ComChannelType>
{
   ComChannel create(String name, String channelType, String template, boolean isAutoStart, Class<? extends Router<?>> routerClass,
         Map<String, String> routerProperties, Map<String, String> comChannelProperties, String contextName);

   ComChannel create(String name, String channelType, String template, boolean isAutoStart, Class<? extends Router<?>> routerClass,
         Map<String, String> routerProperties, Map<String, String> comChannelProperties, OenContext oenContext);

   public class ComChannelContext
   {
      public static final ThreadLocal<String> channelName = new ThreadLocal<String>();
   }
}
