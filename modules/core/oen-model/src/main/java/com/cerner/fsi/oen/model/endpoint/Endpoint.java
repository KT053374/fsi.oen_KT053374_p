package com.cerner.fsi.oen.model.endpoint;

import java.beans.PropertyChangeListener;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.common.state.Describable;
import com.cerner.fsi.oen.common.state.Errorable;
import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.Stateful;
import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint.EndpointState;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.protocol.Protocol;

/**
 * A logical communication point on a {@link ComChannel}, represented as either a {@link SourceEndpoint} or a
 * {@link DestinationEndpoint}, depending on its relationship to the directional flow of {@link MessageContext}s.
 * <p>
 * The resources underpinning the endpoint's actual communication functions are accessed through its related
 * {@link ConnectionAdapter}. The rules for sending messages via these resources are accessed through its related {@link Protocol}.
 */
public interface Endpoint extends EndpointDescriptor, EndpointReference, DescribedType, OenEventSubscriptionRegistry, Describable,
      Identifiable, Stateful<EndpointState>, Errorable
{
   /**
    * States of the {@link Endpoint}. The states are mutually-exclusive. Only {@link EndpointState#ACTIVE} is considered an "active"
    * state (see {@link Endpoint#isActive()}).
    */
   public enum EndpointState
   {
      INACTIVE(false),
      ACTIVE(true),
      INACTIVATING(false);

      boolean active;

      EndpointState(boolean active)
      {
         this.active = active;
      }
   }

   /**
    * Register the given {@link ComChannel} with this endpoint.
    * 
    * @param channel
    */
   void register(ComChannel channel);

   /**
    * Unregister the given {@link ComChannel} with this endpoint.
    * 
    * @param channel
    */
   void unregister(ComChannel channel);

   /**
    * Activate the endpoint, changing the state to {@link EndpointState#ACTIVE} before returning.
    */
   void activate() throws InterruptedException;

   /**
    * Inactivate the endpoint, changing the state to {@link EndpointState#INACTIVATING} and blocking until it can finish the
    * inactivation and change the state to {@link EndpointState#INACTIVE} before returning. Other threads may be able to see the
    * intermediate state before this method returns.
    */
   void inactivate() throws InterruptedException;

   /**
    * Properties that configure the endpoint's behavior. Modifying the properties will not affect the endpoint unless they are set
    * (see {@link Endpoint#setEndpointProperties}).
    * 
    * @return endpoint's configuration
    */
   EndpointProperties getEndpointProperties();

   /**
    * Copies the values of the passed properties into the properties owned by the endpoint. Further changes to the passed properties
    * will not affect the endpoint unless they are set again on the endpoint. If the endpoint is active when the properties are set,
    * the properties, though set, will not take affect until the endpoint is inactivated and reactivated again.
    */
   void setEndpointProperties(EndpointProperties endpointProperties);

   /**
    * Metadata about the endpoint.
    * 
    * @return endpoint's metadata
    */
   Map<String, String> getEndpointMetadata();

   /**
    * Determine if the endpoint is {@link EndpointState#ACTIVE}.
    * 
    * @return true if the endpoint is active
    */
   boolean isActive();

   /**
    * Determine if the endpoint is {@link EndpointState#INACTIVATING}.
    * 
    * @return true if the endpoint is inactivating
    */
   boolean isInactivating();

   /**
    * Determine if the endpoint is {@link EndpointState#INACTIVE}.
    * 
    * @return true if the endpoint is inactive
    */
   boolean isInactive();

   /**
    * Get a set of all {@link ComChannel}s that are registered to this endpoint.
    * 
    * @return {@link Set} of registered channels
    */
   Set<ComChannel> getRegisteredComChannels();

   /**
    * Get the {@link Protocol} associated with this endpoint, as it was defined when the endpoint was activated.
    * 
    * @return copy of a snapshot of the protocol associated to the endpoint when it was activated
    */
   Protocol getActiveProtocol();

   /**
    * Get a copy of the {@link Protocol} associated with this endpoint. Modifying the protocol will not affect the endpoint unless
    * it is set (see {@link Endpoint#setProtocol(Protocol)}).
    * 
    * @return copy of the protocol associated to the endpoint
    */
   Protocol getProtocol();

   /**
    * Sets a copy of the passed {@link Protocol} on this endpoint. Further changes to the passed protocol will not affect the
    * endpoint unless it is set again. The endpoint will not be affected until it is inactivated and reactivated again.
    * 
    * @param protocol
    *           copy to associate to the endpoint
    */
   void setProtocol(Protocol protocol);

   /**
    * Get the {@link ConnectionAdapter} that controls this endpoint's specific communication resource(s).
    * 
    * @return the endpoint's connection adapter
    */
   ConnectionAdapter<?> getConnectionAdapter();

   /**
    * Interface called by {@link EndpointLevelObject}s to notify their associated endpoint of errors or error-recovery.
    */
   public interface EndpointLevelErrorNotifier
   {
      /**
       * Notifies the associated {@link Endpoint} of an error originating with the given {@link EndpointLevelObject} source.
       * 
       * @param source
       *           the source of the error
       */
      void notifyError(EndpointLevelObject source);

      /**
       * Notifies the associated {@link Endpoint} that an error was recovered by the given {@link EndpointLevelObject} source that
       * had been previously notified by that same source via a call to
       * {@link EndpointLevelErrorNotifier#notifyError(EndpointLevelObject)}.
       * 
       * @param source
       *           the source of the error that was recovered
       */
      void notifyErrorRecovery(EndpointLevelObject source);

      /**
       * Gets a set of the {@link EndpointLevelObject}s that have become the source of an error and notified the associated endpoint
       * via a call to {@link EndpointLevelErrorNotifier#notifyError(EndpointLevelObject)} but have not yet recovered from the error
       * and notified the endpoint via a call to {@link EndpointLevelErrorNotifier#notifyErrorRecovery(EndpointLevelObject)}.
       * 
       * @return a list of error sources that notified the endpoint of an error but no error-recovery.
       */
      Set<EndpointLevelObject> getErrorSources();
   }

   /**
    * @return error notifier to be called by {@link EndpointLevelObject}s associated to this endpoint.
    */
   EndpointLevelErrorNotifier getErrorNotifier();

   /**
    * @return lock that can be used to synchronize with this endpoint's state.
    */
   OenLock getLock();

   /**
    * Suspends the calling thread until the endpoint is either {@link EndpointState#INACTIVATING} or {@link EndpointState#INACTIVE}.
    * 
    * @param timeout
    *           Maximum length of time in milliseconds to suspend the calling thread
    * @return true if the endpoint successfully reached the inactivating or inactive state before the timeout was exceeded
    */
   boolean pauseUntilInactivating(long timeout) throws InterruptedException;

   /**
    * Suspends the calling thread until the endpoint is {@link EndpointState#INACTIVE}.
    * 
    * @param timeout
    *           Maximum length of time in milliseconds to suspend the calling thread
    * @return true if the endpoint successfully reached the inactive state before the timeout was exceeded
    */
   boolean pauseUntilInactive(long timeout) throws InterruptedException;

   /**
    * Add a {@link PropertyChangeListener} to the Endpoint.
    * 
    * @param listener
    */
   void addPropertyChangeListener(PropertyChangeListener listener);

   /**
    * Remove a {@link PropertyChangeListener} from the Endpoint.
    * 
    * @param listener
    */
   void removePropertyChangeListener(PropertyChangeListener listener);
}