package com.cerner.fsi.oen.common.util;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Properties;

public class ObservableProperties extends Properties
{
   private static final long serialVersionUID = 1844298218870868713L;

   public ObservableProperties()
   {
   }

   public ObservableProperties(Properties defaults)
   {
      super(defaults);
   }

   private final PropertyChangeSupport propertyChangeSupport = new PropertyChangeSupport(this);

   @Override
   public synchronized Object setProperty(String key, String value)
   {
      Object old = super.setProperty(key, value);

      propertyChangeSupport.firePropertyChange(new PropertyChangeEvent(this, key, old, value));

      return old;
   }

   public synchronized void addPropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.addPropertyChangeListener(propertyChangeListener);
   }

   public synchronized void removePropertyChangeListener(PropertyChangeListener propertyChangeListener)
   {
      propertyChangeSupport.removePropertyChangeListener(propertyChangeListener);
   }

}
