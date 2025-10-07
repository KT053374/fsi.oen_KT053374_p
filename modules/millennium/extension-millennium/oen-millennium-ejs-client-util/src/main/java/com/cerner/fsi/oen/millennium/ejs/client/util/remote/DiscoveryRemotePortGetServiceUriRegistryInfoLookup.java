package com.cerner.fsi.oen.millennium.ejs.client.util.remote;

import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Collection;
import java.util.Collections;

import javax.security.auth.Subject;
import javax.security.auth.login.LoginContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.millennium.common.MillenniumInfo;
import com.cerner.fsi.oen.millennium.ejs.client.GetServiceUriDelegate;
import com.cerner.fsi.oen.millennium.ejs.client.GetServiceUriDelegate.GetServiceUriReply;
import com.cerner.fsi.oen.remote.DiscoveryRegistry;
import com.cerner.fsi.oen.remote.RegistryInfoDirectory;
import com.cerner.fsi.oen.remote.RegistryInfoLookup;
import com.cerner.fsi.oen.remote.RegistryInfoLookupRegistrar;
import com.cerner.system.enterprise.client.Connection;
import com.cerner.system.enterprise.client.ConnectionFactory;
import com.cerner.system.enterprise.client.DomainCallException;
import com.cerner.system.enterprise.client.ServiceCall;

public class DiscoveryRemotePortGetServiceUriRegistryInfoLookup implements RegistryInfoLookup<DiscoveryRegistry>, Initializable
{
   private static final Logger log = LoggerFactory.getLogger(DiscoveryRemotePortGetServiceUriRegistryInfoLookup.class);

   private final RegistryInfoDirectory registryInfoDirectory;

   private volatile String domain;

   private volatile MillenniumInfo millenniumInfo;

   private boolean init;

   public DiscoveryRemotePortGetServiceUriRegistryInfoLookup(RegistryInfoDirectory registryInfoDirectory)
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

   @SuppressWarnings("unchecked")
   @Override
   public Class<? extends DiscoveryRegistry>[] getRegistryTypes()
   {
      return new Class[] { DiscoveryRegistry.class };
   }

   @Override
   public Collection<RegistryInfo> lookupRegistryInfo()
   {
      Subject subject = getSubject();

      GetServiceUriReply reply = Subject.doAs(subject, new PrivilegedAction<GetServiceUriReply>()
      {
         @Override
         public GetServiceUriReply run()
         {
            return getServiceUriInfo();
         }
      });

      if (reply != null)
      {
         return Collections.singletonList(new RegistryInfo(reply.getHost(), (int) reply.getPort()));
      }
      else
      {
         return Collections.emptyList();
      }
   }

   private Subject getSubject()
   {
      Subject subject = null;

      MillenniumInfo millenniumInfo = this.millenniumInfo;
      if (millenniumInfo != null)
      {
         LoginContext loginContext = millenniumInfo.getLoginContext();
         if (loginContext != null)
         {
            subject = loginContext.getSubject();
         }
      }

      if (subject == null)
      {
         subject = Subject.getSubject(AccessController.getContext());
      }

      return subject;
   }

   private GetServiceUriReply getServiceUriInfo()
   {
      Connection connection = ConnectionFactory.getInstance().getConnection(getDomain());

      ServiceCall call = connection.getServiceCall(GetServiceUriDelegate.REQUEST_NUMBER, new GetServiceUriDelegate());

      GetServiceUriReply reply = null;
      try
      {
         reply = (GetServiceUriReply) call.call();
      }
      catch (DomainCallException e)
      {
         if (log.isTraceEnabled())
         {
            log.trace("Could not determine host and port via GetServiceUri call to OenControl.");
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[reply = " + reply + "]");
      }

      return reply;
   }

   private synchronized String getDomain()
   {
      if (domain == null)
      {
         domain = System.getProperty("oen.millennium.domain");

         if (domain == null)
         {
            MillenniumInfo millenniumInfo = this.millenniumInfo;
            if (millenniumInfo != null)
            {
               domain = millenniumInfo.getValueForKey(MillenniumInfo.MILLENNIUM_DOMAIN_NAME);
            }

            if (domain == null)
            {
               throw new IllegalStateException("Cannot determine domain.");
            }
         }
      }
      return domain;
   }

   public void setDomain(String domain)
   {
      this.domain = domain;
   }

   public void setMillenniumInfo(MillenniumInfo millenniumInfo)
   {
      this.millenniumInfo = millenniumInfo;
   }

}
