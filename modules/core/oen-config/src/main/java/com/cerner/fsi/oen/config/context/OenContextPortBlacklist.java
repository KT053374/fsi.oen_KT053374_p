package com.cerner.fsi.oen.config.context;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.lang.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.net.scan.PortBlacklist;
import com.cerner.fsi.oen.model.context.OenContext;

public class OenContextPortBlacklist implements PortBlacklist
{
   private static final Logger log = LoggerFactory.getLogger(OenContextPortBlacklist.class);

   private OenContextConfig oenContextConfig;

   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   @Override
   public int[] getPortBlacklist()
   {
      oenContextConfig.load();

      Collection<OenContext> oenContexts = oenContextConfig.getAllRegistered();

      List<Integer> ports = new ArrayList<Integer>(oenContexts.size());
      for (OenContext oenContext : oenContexts)
      {
         ports.add(oenContext.getRemotePort());
      }

      if (log.isTraceEnabled())
      {
         log.trace("[oenContexts = " + oenContexts + "]");
         log.trace("[ports = " + ports + "]");
      }

      return ArrayUtils.toPrimitive(ports.toArray(new Integer[ports.size()]));
   }
}
