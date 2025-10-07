package com.cerner.fsi.oen.model.connection.test;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.protocol.EofProtocol;
import com.cerner.fsi.oen.model.protocol.EolProtocol;
import com.cerner.fsi.oen.model.protocol.MllpProtocol;

@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, defaultProtocol = MllpProtocol.class, protocolTypes = {
      MllpProtocol.class, EofProtocol.class, EolProtocol.class })
public class StringListTestConnectionAdapter extends BaseConnectionAdapter<StringListTestConnectionProperties> implements
      TransactionalConnectionAdapter<StringListTestConnectionProperties>, StringListTestConnectionAdapterDescriptor
{
   private volatile StringListTestService stringListTestService;

   public StringListTestConnectionAdapter()
   {
   }

   public StringListTestConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected StringListTestConnectionProperties initConnectionProperties()
   {
      return new StringListTestConnectionProperties();
   }

   @Override
   protected StringListTestConnectionURIAssembler initConnectionURIAssembler()
   {
      return new StringListTestConnectionURIAssembler(this);
   }

   @Override
   protected TransactionAdapter<?> initTransactionAdapter(OenLock connectionAdapterLock)
   {
      return new StringListTestTransactionAdapter(this, connectionAdapterLock);
   }

   @Override
   protected void doInit()
   {
      if (stringListTestService == null)
      {
         stringListTestService = new StringListTestService();
      }
   }

   @Override
   protected void doActivate(StringListTestConnectionProperties activeConnectionProperties) throws Exception
   {
   }

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      StringListTestService stringListTestService = this.stringListTestService;
      if (stringListTestService == null)
      {
         return null;
      }

      return new StringListTestConnection(stringListTestService.acceptTestPipe(), this);
   }

   @Override
   protected Connection<?> doAcquireConnection() throws Exception
   {
      return null;
   }

   @Override
   protected void doReleaseConnection(Connection<?> connection) throws Exception
   {
   }

   @Override
   protected void doRemoveConnection(Connection<?> connection)
   {
   }

   @Override
   protected void doInactivate() throws Exception
   {
      StringListTestService stringListTestService = this.stringListTestService;
      if (stringListTestService == null)
      {
         return;
      }

      stringListTestService.dispose();
   }

   @Override
   public StringListTestConnectionProperties getConnectionProperties()
   {
      return super.getConnectionProperties();
   }

   @Override
   public boolean isTransactionsEnabled()
   {
      return getDescriptor().isTransactionsEnabled();
   }

   @Override
   protected StringListTestConnectionAdapterDescriptor getDescriptor()
   {
      return (StringListTestConnectionAdapterDescriptor) super.getDescriptor();
   }

   public void setStringListTestService(StringListTestService stringListTestService)
   {
      this.stringListTestService = stringListTestService;
   }
}
