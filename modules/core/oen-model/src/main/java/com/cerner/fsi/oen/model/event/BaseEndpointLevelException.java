package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

public abstract class BaseEndpointLevelException extends OpenEngineException implements EndpointLevelEvent
{
   private static final long serialVersionUID = -5831458893774493741L;

   private Endpoint endpoint;

   private ConnectionAdapter<?> connectionAdapter;

   private Protocol protocol;

   @Property
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagelevelevent.acknowledgable.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.messagelevelevent.acknowledgable.description")
   protected Boolean acknowledgable;

   @Property
   protected Boolean multiSession;

   @Property
   protected String connectionType;

   @Property
   protected String applicationProtocolName;

   @Property
   protected String[] applicationProtocolVersion;

   public BaseEndpointLevelException(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseEndpointLevelException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint.getOenContext());
      init(endpoint);
   }

   public BaseEndpointLevelException(String message, Endpoint endpoint)
   {
      super(message, endpoint.getOenContext());
      init(endpoint);
   }

   public BaseEndpointLevelException(Endpoint endpoint)
   {
      super(endpoint.getOenContext());
      init(endpoint);
   }

   private void init(Endpoint endpoint)
   {
      this.endpoint = endpoint;
      this.acknowledgable = endpoint.isAcknowledgmentDriven();

      connectionAdapter = endpoint.getConnectionAdapter();
      if (connectionAdapter != null)
      {
         this.multiSession = connectionAdapter.isMultiConnection();
         this.connectionType = getOenContext().getClassMappings().get(connectionAdapter.getType());
      }

      protocol = endpoint.getActiveProtocol();
      if (protocol != null)
      {
         this.applicationProtocolName = protocol.getApplicationProtocolName();
         this.applicationProtocolVersion = protocol.getApplicationProtocolVersion();
      }
   }

   @Override
   public Endpoint getEndpoint()
   {
      return endpoint;
   }

   @Override
   public Nameable getLevelObject()
   {
      return getEndpoint();
   }

   @Override
   public Boolean getAcknowledgable()
   {
      return acknowledgable;
   }

   @Override
   public void setAcknowledgable(Boolean acknowledgable)
   {
      this.acknowledgable = acknowledgable;
   }

   @Override
   public Boolean getMultiSession()
   {
      return multiSession;
   }

   @Override
   public void setMultiSession(Boolean multiSession)
   {
      if (connectionAdapter != null)
      {
         if (multiSession != null && connectionAdapter.isMultiConnection() != multiSession)
         {
            throw new IllegalArgumentException("[multiSession = " + multiSession + "]");
         }
      }
      this.multiSession = multiSession;
   }

   @Override
   public String getConnectionType()
   {
      return connectionType;
   }

   @Override
   public void setConnectionType(String type)
   {
      if (connectionAdapter != null)
      {
         if (type != null
               && !connectionAdapter.getEndpoint().getOenContext().getClassMappings().get(connectionAdapter.getType()).equals(type))
         {
            throw new IllegalArgumentException("[type " + type + " != " + this.connectionType + "]");
         }
      }
      this.connectionType = type;
   }

   @Override
   public String getApplicationProtocolName()
   {
      return applicationProtocolName;
   }

   @Override
   public void setApplicationProtocolName(String applicationProtocolName)
   {
      this.applicationProtocolName = applicationProtocolName;
   }

   @Override
   public String[] getApplicationProtocolVersion()
   {
      return applicationProtocolVersion;
   }

   @Override
   public void setApplicationProtocolVersion(String[] applicationProtocolVersion)
   {
      this.applicationProtocolVersion = applicationProtocolVersion;
   }

   @Override
   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof BaseEndpointLevelException)
         {
            BaseEndpointLevelException that = (BaseEndpointLevelException) event;

            if ((that.acknowledgable == null || that.acknowledgable.equals(this.acknowledgable))
                  && (that.multiSession == null || that.multiSession.equals(this.multiSession))
                  && (that.connectionType == null || that.connectionType.equals(this.connectionType))
                  && (that.applicationProtocolName == null || that.applicationProtocolName.equals(this.applicationProtocolName)))
            {
               return true;
            }
         }
      }

      return false;
   }
}
