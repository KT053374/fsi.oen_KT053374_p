package com.cerner.fsi.oen.common.state;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.EventListener;
import java.util.EventObject;

public abstract class BasePropertyChangeListenerAdaptor<E extends EventObject, L extends EventListener> implements
      PropertyChangeListener
{
   private final L eventListener;

   public BasePropertyChangeListenerAdaptor(L eventListener)
   {
      this.eventListener = eventListener;
   }

   protected abstract String getPropertyName();

   public void propertyChange(PropertyChangeEvent evt)
   {
      if (getPropertyName().equals(evt.getPropertyName()))
      {
         handleEvent(adaptEvent(evt), eventListener);
      }
   }

   protected abstract void handleEvent(E event, L eventListener);

   protected abstract E adaptEvent(PropertyChangeEvent propertyChangeEvent);

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((eventListener == null) ? 0 : eventListener.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;

      @SuppressWarnings("unchecked")
      BasePropertyChangeListenerAdaptor<E, L> other = (BasePropertyChangeListenerAdaptor<E, L>) obj;

      if (eventListener == null)
      {
         if (other.eventListener != null)
            return false;
      }
      else if (!eventListener.equals(other.eventListener))
         return false;

      return true;
   }
}
