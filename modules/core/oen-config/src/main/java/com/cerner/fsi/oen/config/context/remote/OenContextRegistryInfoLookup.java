package com.cerner.fsi.oen.config.context.remote;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.jmx.JmxUtils;
import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.common.util.LaunchParametersUtil;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.remote.DiscoveredRemotingManager;
import com.cerner.fsi.oen.remote.RegistryInfoDirectory;
import com.cerner.fsi.oen.remote.RegistryInfoLookup;
import com.cerner.fsi.oen.remote.RegistryInfoLookupRegistrar;
import com.cerner.fsi.oen.remote.SelfDiscoveredRemotingManager;

public class OenContextRegistryInfoLookup implements RegistryInfoLookup<DiscoveredRemotingManager>, Initializable
{
   private static final Logger log = LoggerFactory.getLogger(OenContextRegistryInfoLookup.class);

   private final RegistryInfoDirectory registryInfoDirectory;

   private OenContextDao oenContextDao;

   private String contextName;

   private boolean init;

   public OenContextRegistryInfoLookup(RegistryInfoDirectory registryInfoDirectory)
   {
      this.registryInfoDirectory = registryInfoDirectory;
   }

   @Override
   public synchronized void init() throws Exception
   {
      if (isInit())
      {
         return;
      }

      RegistryInfoLookupRegistrar registrar = new RegistryInfoLookupRegistrar();
      registrar.setRegistryInfoDirectory(registryInfoDirectory);
      registrar.setRegistryInfoLookup(this);
      registrar.init();

      init = true;
   }

   public boolean isInit()
   {
      return init;
   }

   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }

   public void setContextName(String contextName)
   {
      this.contextName = contextName;
   }

   @SuppressWarnings("unchecked")
   @Override
   public Class<? extends DiscoveredRemotingManager>[] getRegistryTypes()
   {
      if (contextName == null)
      {
         return new Class[] { DiscoveredRemotingManager.class };
      }
      else
      {
         return new Class[] { SelfDiscoveredRemotingManager.class };
      }
   }

   @Override
   public Collection<RegistryInfo> lookupRegistryInfo()
   {
      if (oenContextDao == null)
      {
         return Collections.<RegistryInfo> emptyList();
      }

      List<OenContextDo> oenContextDos;
      if (contextName == null)
      {
         oenContextDos = oenContextDao.findAll();
      }
      else
      {
         oenContextDos = oenContextDao.findAnyByName(contextName);
      }

      Collection<RegistryInfo> registryInfos = new ArrayList<RegistryInfo>(oenContextDos.size());
      for (OenContextDo oenContextDo : oenContextDos)
      {
         String host = JmxUtils.getServiceUrlHost(oenContextDo.getServiceUrl());

         int port = -1;
         try
         {
            port = Integer.valueOf(LaunchParametersUtil.toMap(oenContextDo.getLaunchParameters()).get("rmiPort"));
         }
         catch (NumberFormatException e)
         {
            log.error("", e);
         }

         if (port >= 0)
         {
            registryInfos.add(new RegistryInfo(host, port));
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[oenContextDos = " + oenContextDos + "]");
         log.trace("[registryInfos = " + registryInfos + "]");
      }

      return registryInfos;
   }
}
