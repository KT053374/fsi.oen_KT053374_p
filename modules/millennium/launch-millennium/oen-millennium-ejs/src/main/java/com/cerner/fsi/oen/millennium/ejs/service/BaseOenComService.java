package com.cerner.fsi.oen.millennium.ejs.service;

import org.slf4j.Logger;

import com.cerner.fsi.oen.connection.comservice.ComServiceContext;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.RequestContext;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerIdentifier;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerRegistry;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerRegistry.ComServiceListener;
import com.cerner.fsi.oen.millennium.ejs.OenEjs;
import com.cerner.fsi.oen.millennium.ejs.service.i18n.OenComServiceEjsI18n;
import com.cerner.system.enterprise.server.Server;
import com.cerner.system.enterprise.server.ServerConfig;
import com.cerner.system.enterprise.server.ServerException;
import com.cerner.system.enterprise.server.ServerReply;
import com.cerner.system.enterprise.server.ServerRequest;

public abstract class BaseOenComService extends Server
{
   private final Object lock = new Object();

   private volatile boolean isStarted;

   @SuppressWarnings("unchecked")
   @Override
   protected void init(ServerConfig config) throws ServerException
   {
      super.init(config);

      boolean started;

      // This synchronization is required to prevent multiple service threads from calling
      // OenEjs start. The init method is called for every service thread started, by default
      // there are 16 service threads.
      synchronized (lock)
      {
         started = isStarted;

         if (!started)
         {
            isStarted = true;
         }

         getLogger().info(OenComServiceEjsI18n.get("oen.comservice1.ejs.service.thread"));
      }

      OenEjs ejs = OenEjs.getInstance();

      if (!started && !ejs.isTerminated())
      {
         try
         {
            ejs.registerEjsService(this);
            ejs.start(config.getInitializationParameters());
         }
         catch (RuntimeException e)
         {
            e.printStackTrace();
            destroy();

            Runtime.getRuntime().exit(1);
            return;
         }
      }
   }

   @Override
   protected void destroy() throws ServerException
   {
      // The destroy method is only called at server shutdown, not per-service thread.
      OenEjs.getInstance().terminate();
      super.destroy();
   }

   protected void handleService(ServerRequest request, ServerReply reply) throws ServerException
   {
      OenComServiceMapper mapper = getOenComServiceMapper();
      RequestContext requestContext = mapper.mapRequest(request.getData());
      ComServiceListenerIdentifier comServiceIdentifier = requestContext.getComServiceIdentifier();

      if (getLogger().isTraceEnabled())
      {
         getLogger().trace(
               OenComServiceEjsI18n.get("oen.comservice1.ejs.service.initiated", requestContext.getMessageId(),
                     comServiceIdentifier.getServiceClass(), comServiceIdentifier.getServiceType(),
                     comServiceIdentifier.getServiceSubType()));
      }

      ComServiceListener comServiceListener = ComServiceListenerRegistry.get().getRegistration(
            requestContext.getComServiceIdentifier());

      if (comServiceListener == null)
      {
         // Attempt to find a listener for 1 minute.
         for (int i = 1; i < 5; i++)
         {
            comServiceListener = ComServiceListenerRegistry.get().getRegistration(requestContext.getComServiceIdentifier());

            if (comServiceListener == null)
            {
               getLogger().info(
                     OenComServiceEjsI18n.get("oen.comservice1.ejs.service.waiting", comServiceIdentifier.getServiceClass(),
                           comServiceIdentifier.getServiceType(), comServiceIdentifier.getServiceSubType()));

               try
               {
                  Thread.sleep(15000);
               }
               catch (InterruptedException e)
               {
                  // Do nothing
               }
            }
            else
            {
               break;
            }
         }
      }

      // If the com service listener was resolved, initiate the request, otherwise getLogger() an
      // error for the unresolved com service listener\com channel.
      if (comServiceListener != null)
      {
         try {
            ComServiceContext comServiceContext = new ComServiceContext(requestContext.getComServiceIdentifier(), comServiceListener,
               requestContext);

            comServiceListener.setServiceContext(comServiceContext);

            comServiceListener.getConnectCallback().run();
            comServiceContext.getReceiveCallback().run();

            mapper.mapReply(reply.getData(), comServiceContext.getReplyContext());
         } finally {
            comServiceListener.clearServiceContext();
         }
      }
      else
      {
         String errorMessage = OenComServiceEjsI18n.get("oen.comservice1.ejs.err.no_comservice",
               comServiceIdentifier.getServiceClass(), comServiceIdentifier.getServiceType(),
               comServiceIdentifier.getServiceSubType());

         getLogger().error(errorMessage);

         mapper.mapErrorReply(reply.getData(), requestContext, errorMessage);
      }

      // TODO: Resolve to the reply context resolved service identifiers.
      if (getLogger().isTraceEnabled())
      {
         getLogger().trace(
               OenComServiceEjsI18n.get("oen.comservice1.ejs.service.completed", requestContext.getMessageId(),
                     comServiceIdentifier.getServiceClass(), comServiceIdentifier.getServiceType(),
                     comServiceIdentifier.getServiceSubType()));
      }

   }

   public abstract Logger getLogger();

   public OenComServiceMapper getOenComServiceMapper()
   {
      return new OenComServiceMapper();
   }

}
