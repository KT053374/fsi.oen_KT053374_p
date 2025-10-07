package com.cerner.fsi.oen.plugin.connection.comservice;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerIdentifier;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerRegistry;
import com.cerner.fsi.oen.connection.comservice.ComServiceListenerRegistry.ComServiceListener;
import com.cerner.fsi.oen.model.connection.BasePushBasedConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ThreadPolicy;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.plugin.connection.comservice.i18n.OenComServiceConnI18n;

@TypeDisplay(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.comservice.adapter.display")
@TypeDescription(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.connection.comservice.adapter.description")
@ConnectionAdapterProfile(connectType = ConnectType.ACCEPTING, threadPolicy = ThreadPolicy.EXTERNALLY_MANAGED_THREADS, dedicated = true, acknowledgable = true, endpointTypes = SourceEndpoint.class, protocolTypes = ComServiceProtocol.class, defaultProtocol = ComServiceProtocol.class)
public class ComServiceListenerConnectionAdapter extends BasePushBasedConnectionAdapter<ComServiceListenerConnectionProperties>
      implements ComServiceListenerConnectionAdapterDescriptor
{
   private volatile ComServiceListener comServiceListener;

   public ComServiceListenerConnectionAdapter()
   {
      super();
   }

   public ComServiceListenerConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected Connection<?> doAcquireConnection() throws Exception
   {
      return null;
   }

   @Override
   protected void doActivate(ComServiceListenerConnectionProperties activeConnectionProperties) throws Exception
   {
      ComServiceListenerIdentifier comServiceIdentifier = new ComServiceListenerIdentifier();
      comServiceIdentifier.setServiceClass(activeConnectionProperties.getServiceClass());
      comServiceIdentifier.setServiceType(activeConnectionProperties.getServiceType());
      comServiceIdentifier.setServiceSubType(activeConnectionProperties.getServiceSubType());

      comServiceListener = new ComServiceListener(comServiceIdentifier, getConnectWork());
      ComServiceListenerRegistry.get().register(comServiceListener);
   }

   @Override
   protected void doInactivate() throws Exception
   {
      ComServiceListener serviceListener = this.comServiceListener;

      if (serviceListener != null)
      {
         ComServiceListenerRegistry.get().unregister(serviceListener);
         serviceListener = null;
      }
   }

   @Override
   protected void doInit() throws Exception
   {

   }

   @Override
   protected Connection<?> doPrepareConnection() throws Exception
   {
      ComServiceListener serviceListener = this.comServiceListener;

      if (serviceListener == null)
      {
         return null;
      }

      return new ComServiceListenerConnection(serviceListener, this);
   }

   @Override
   protected void doReleaseConnection(Connection<?> connection) throws Exception
   {
      ComServiceListener serviceListener = this.comServiceListener;

      if (serviceListener != null)
      {
         serviceListener.clearServiceContext();
      }
   }

   @Override
   protected void doRemoveConnection(Connection<?> connection)
   {
      ComServiceListener serviceListener = this.comServiceListener;

      if (serviceListener != null)
      {
         serviceListener.clearServiceContext();
      }
   }

   @Override
   protected ComServiceListenerConnectionProperties initConnectionProperties()
   {
      return new ComServiceListenerConnectionProperties();
   }

   @Override
   protected ConnectionURIAssembler<?> initConnectionURIAssembler()
   {
      return new ComServiceListenerConnectionURIAssembler(this);
   }

   @Override
   protected ComServiceListenerConnectionAdapterDescriptor getDescriptor()
   {
      return (ComServiceListenerConnectionAdapterDescriptor) super.getDescriptor();
   }

   @Override
   public String getServiceClass()
   {
      return getDescriptor().getServiceClass();
   }

   @Override
   public String getServiceSubType()
   {
      return getDescriptor().getServiceSubType();
   }

   @Override
   public String getServiceType()
   {
      return getDescriptor().getServiceType();
   }

}