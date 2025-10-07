package com.cerner.fsi.oen.common.state;

import java.util.EventListener;
import java.util.EventObject;

public interface Stateful<S extends Enum<S>>
{
   S getState();

   void addStateChangeListener(StateChangeListener<S> stateChangeListener);

   void removeStateChangeListener(StateChangeListener<S> stateChangeListener);

   public interface StateChangeListener<S extends Enum<S>> extends EventListener
   {
      void stateChanged(StateChangeEvent<S> stateChangeEvent);
   }

   public class StateChangeEvent<S extends Enum<S>> extends EventObject
   {
      private static final long serialVersionUID = 7567488448343230686L;

      private S oldState;

      private S newState;

      public StateChangeEvent(Stateful<S> source, S oldState, S newState)
      {
         super(source);
         this.oldState = oldState;
         this.newState = newState;
      }

      public S getOldState()
      {
         return oldState;
      }

      public S getNewState()
      {
         return newState;
      }

      @SuppressWarnings("unchecked")
      @Override
      public Stateful<S> getSource()
      {
         return (Stateful<S>) super.getSource();
      }
   }
}
