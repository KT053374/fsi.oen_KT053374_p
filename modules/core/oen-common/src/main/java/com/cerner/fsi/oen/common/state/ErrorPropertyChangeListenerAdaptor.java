package com.cerner.fsi.oen.common.state;

import java.beans.PropertyChangeEvent;

import com.cerner.fsi.oen.common.state.Errorable.ErrorChangeEvent;
import com.cerner.fsi.oen.common.state.Errorable.ErrorChangeListener;

public class ErrorPropertyChangeListenerAdaptor extends BasePropertyChangeListenerAdaptor<ErrorChangeEvent, ErrorChangeListener>
{
   private static final String PROPERTY_NAME = "error";

   public ErrorPropertyChangeListenerAdaptor(ErrorChangeListener errorChangeListener)
   {
      super(errorChangeListener);
   }

   @Override
   protected String getPropertyName()
   {
      return PROPERTY_NAME;
   }

   @Override
   protected ErrorChangeEvent adaptEvent(PropertyChangeEvent propertyChangeEvent)
   {
      return new ErrorPropertyChangeEvent(propertyChangeEvent);
   }

   @Override
   protected void handleEvent(ErrorChangeEvent event, ErrorChangeListener eventListener)
   {
      eventListener.errorChanged(event);
   }

   private class ErrorPropertyChangeEvent extends ErrorChangeEvent
   {
      private static final long serialVersionUID = -3560799836694019599L;

      ErrorPropertyChangeEvent(PropertyChangeEvent event)
      {
         super((Errorable) event.getSource(), (Boolean) event.getNewValue());
      }
   }
}
