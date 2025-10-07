package com.cerner.fsi.oen.plugin.connection.comservice;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerRegistry.ComServiceListener;
import com.cerner.fsi.oen.model.connection.BaseConnection;

public class ComServiceListenerConnection extends BaseConnection<ComServiceListenerConnectionAdapter>
{
   //TODO: Determine if this really needs to be a class member variable.
   private final ComServiceListener serviceListener;
   
   private final ComServiceContext serviceContext;

   public ComServiceListenerConnection(ComServiceListener serviceListener, ComServiceListenerConnectionAdapter connectionAdapter)
   {
      super(connectionAdapter);

      this.serviceListener = serviceListener;
      serviceContext = (serviceListener != null ? serviceListener.getServiceContext() : null);
   }

   @Override
   protected ComServiceListenerConversation initConversation(OenLock connectionLock)
   {
      return new ComServiceListenerConversation(serviceContext, this, connectionLock);
   }

   @Override
   protected boolean doConnect() throws Exception
   {
      return true;
   }

   @Override
   protected void doDisconnect() throws Exception
   {
   }

}
