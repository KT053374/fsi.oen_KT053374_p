package com.cerner.fsi.oen.common.state;

import java.beans.PropertyChangeEvent;

import com.cerner.fsi.oen.common.state.Stateful.StateChangeEvent;
import com.cerner.fsi.oen.common.state.Stateful.StateChangeListener;

public class StatePropertyChangeListenerAdaptor<S extends Enum<S>> extends
      BasePropertyChangeListenerAdaptor<StateChangeEvent<S>, StateChangeListener<S>>
{
   private static final String PROPERTY_NAME = "state";

   public StatePropertyChangeListenerAdaptor(StateChangeListener<S> stateChangeListener)
   {
      super(stateChangeListener);
   }

   @Override
   protected String getPropertyName()
   {
      return PROPERTY_NAME;
   }

   @Override
   protected StateChangeEvent<S> adaptEvent(PropertyChangeEvent propertyChangeEvent)
   {
      return new StatePropertyChangeEvent(propertyChangeEvent);
   }

   @Override
   protected void handleEvent(StateChangeEvent<S> event, StateChangeListener<S> eventListener)
   {
      eventListener.stateChanged(event);
   }

   private class StatePropertyChangeEvent extends StateChangeEvent<S>
   {
      private static final long serialVersionUID = 4848620328635051054L;

      @SuppressWarnings("unchecked")
      StatePropertyChangeEvent(PropertyChangeEvent event)
      {
         super((Stateful<S>) event.getSource(), (S) event.getOldValue(), (S) event.getNewValue());
      }
   }

}
