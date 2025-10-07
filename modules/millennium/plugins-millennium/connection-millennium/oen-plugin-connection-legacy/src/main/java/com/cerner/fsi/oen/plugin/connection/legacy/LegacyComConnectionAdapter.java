package com.cerner.fsi.oen.plugin.connection.legacy;

import com.cerner.fsi.oen.common.context.OenGlobalContext;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.millennium.common.MillenniumInfo;
import com.cerner.fsi.oen.millennium.common.MillenniumInfoImpl;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.PersistentConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.plugin.connection.legacy.i18n.OenLegacyConnI18n;
import com.cerner.fsi.oen.plugin.connection.legacy.util.LegacyComCommunicatorFactory;

/**
 * @author [System Integration]
 */
@TypeDisplay(i18nClass = OenLegacyConnI18n.class, i18nKey = "oen.connection.properties.legacy.display")
@TypeDescription(i18nClass = OenLegacyConnI18n.class, i18nKey = "oen.connection.properties.legacy.description")
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, dedicated = true, endpointTypes = { DestinationEndpoint.class }, protocolTypes = { NullProtocol.class }, acknowledgable = false)
public class LegacyComConnectionAdapter extends BaseConnectionAdapter<LegacyComConnectionProperties> implements
      LegacyComConnectionAdapterDescriptor, PersistentConnectionAdapter<LegacyComConnectionProperties>
{
   private static final String OEN_INTERFACE_ID = "998";

   private volatile LegacyComCommunicatorFactory factory;

   private volatile LegacyComCommunicator legacyComCommunicator;

   private volatile MillenniumInfo info;

   private volatile String domain;

   public LegacyComConnectionAdapter()
   {
   }

   public LegacyComConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected LegacyComConnectionProperties initConnectionProperties()
   {
      return new LegacyComConnectionProperties();
   }

   @Override
   protected LegacyComConnectionURIAssembler initConnectionURIAssembler()
   {
      return new LegacyComConnectionURIAssembler(this);
   }

   @Override
   protected void doInit() throws Exception
   {
      factory = OenGlobalContext.get().getObject(LegacyComCommunicatorFactory.class,
            LegacyComCommunicatorFactory.LEGACY_COM_COMMUNICATOR_FACTORY_NAME);

      info = OenGlobalContext.get().getObject(MillenniumInfo.class, MillenniumInfo.MILLENNIUM_INFO_OBJECT_NAME);
   }

   @Override
   protected void doActivate(LegacyComConnectionProperties activeConnectionProperties) throws Exception
   {
      if (!activeConnectionProperties.getListenerAlias().matches("\\d+"))
      {
         throw new IllegalArgumentException("listenerAlias");
      }

      domain = info.getValueForKey(MillenniumInfoImpl.MILLENNIUM_DOMAIN_NAME);

      info.login();

      legacyComCommunicator = factory.createLegacyComCommunicator();

      String channelName = endpoint.getRegisteredComChannels().iterator().next().getName();

      LegacyComCommunicatorConfig config = legacyComCommunicator.getConfig();
      config.setDomain(domain);
      config.setSubject(info.getLoginContext().getSubject());
      config.setContributorAlias(channelName);
      config.setInterfaceId(OEN_INTERFACE_ID);
      config.setListenerAlias(getListenerAlias());

      legacyComCommunicator.init();
   }

   @Override
   protected LegacyComConnection doPrepareConnection() throws Exception
   {
      return new LegacyComConnection(legacyComCommunicator, this);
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
      domain = null;
      legacyComCommunicator = null;
   }

   @Override
   public String getListenerAlias()
   {
      return getDescriptor().getListenerAlias();
   }

   @Override
   public boolean isPersistentEnabled()
   {
      return getDescriptor().isPersistentEnabled();
   }

   @Override
   protected LegacyComConnectionAdapterDescriptor getDescriptor()
   {
      return (LegacyComConnectionAdapterDescriptor) super.getDescriptor();
   }
}
