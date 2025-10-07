package com.cerner.fsi.oen.common.state;

import java.util.EventListener;
import java.util.EventObject;

public interface Errorable
{
   boolean isError();

   void addErrorChangeListener(ErrorChangeListener errorChangeListener);

   void removeErrorChangeListener(ErrorChangeListener errorChangeListener);

   public interface ErrorChangeListener extends EventListener
   {
      void errorChanged(ErrorChangeEvent errorChangeEvent);
   }

   public class ErrorChangeEvent extends EventObject
   {
      private static final long serialVersionUID = -2156880171045295742L;

      private boolean error;

      public ErrorChangeEvent(Errorable source, boolean error)
      {
         super(source);
         this.error = error;
      }

      public boolean isError()
      {
         return error;
      }

      @Override
      public Errorable getSource()
      {
         return (Errorable) super.getSource();
      }
   }
}
