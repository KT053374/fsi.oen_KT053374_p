package com.cerner.fsi.oen.model.connection.noop;

import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.protocol.NullProtocol;

@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, defaultProtocol = NullProtocol.class, protocolTypes = { NullProtocol.class })
public class NoOpConnectionAdapter extends BaseConnectionAdapter<ConnectionProperties> implements NoOpConnectionAdapterDescriptor
{

   private Connection<?> connection;

   public NoOpConnectionAdapter()
   {
   }

   public NoOpConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected ConnectionProperties initConnectionProperties()
   {
      return new NoOpConnectionProperties();
   }

   @Override
   protected ConnectionURIAssembler<?> initConnectionURIAssembler()
   {
      return new NoOpConnectionUriAssembler(this);
   }

   @Override
   protected void doInit() throws Exception
   {
   }

   @Override
   protected void doActivate(ConnectionProperties activeConnectionProperties) throws Exception
   {
   }

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      connection = new NoOpConnection(this);
      return connection;
   }

   @Override
   protected Connection<?> doAcquireConnection() throws Exception
   {
      return connection;
   }

   @Override
   protected void doReleaseConnection(Connection<?> connection) throws Exception
   {
      this.connection = null;
   }

   @Override
   protected void doRemoveConnection(Connection<?> connection)
   {
      this.connection = null;
   }

   @Override
   protected void doInactivate() throws Exception
   {
   }

}
