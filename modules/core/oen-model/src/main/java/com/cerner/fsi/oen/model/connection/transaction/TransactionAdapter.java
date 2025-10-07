package com.cerner.fsi.oen.model.connection.transaction;

import java.util.Set;

import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.EndpointLevelObject;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.ConnectionReference;

public interface TransactionAdapter<C extends ConnectionAdapter<?>> extends EndpointLevelObject, Nameable, Initializable
{
   public enum TransactionAdapterState
   {
      INACTIVE(false),
      ACTIVE(true),
      INACTIVATING(false);

      boolean active;

      TransactionAdapterState(boolean active)
      {
         this.active = active;
      }
   }

   boolean activate() throws ActivateTransactionAdapterException, InterruptedException;

   boolean inactivate(boolean force) throws InactivateTransactionAdapterException, InterruptedException;

   /**
    * <p>
    * Add the transaction adapter as a participant in the given {@link Transaction}.
    * </p>
    * 
    * @param transaction
    *           to add this endpoint to
    * @return the transaction context, or null if it couldn't be added.
    */
   TransactionContext<?> participate(Connection<C> connection, Transaction transaction) throws TransactionException,
         InterruptedException;

   /**
    * <p>
    * Determine if the transaction adapter is participating in the given {@link Transaction}.
    * </p>
    * 
    * @param transaction
    * @return true if the transaction adapter is participating
    */
   boolean isParticipating(ConnectionReference connectionRef, Transaction transaction);

   boolean isParticipating(Transaction transaction);

   /**
    * <p>
    * Get the {@link TransactionContext} in which the transaction adapter is participating for the given {@link Transaction}.
    * </p>
    * 
    * @param transaction
    * @return the transaction context, or null if not participating.
    */
   TransactionContext<?> getParticipation(ConnectionReference connectionRef, Transaction transaction);

   Set<TransactionContext<?>> getParticipations(Transaction transaction);

   boolean isTransacted(ConnectionReference connectionRef);

   TransactionAdapterState getState();

   boolean isActive();

   boolean isError();

   Class<? extends TransactionAdapter<?>> getType();
}
