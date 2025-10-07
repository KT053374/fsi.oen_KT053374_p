package com.cerner.fsi.oen.common.util;

public interface Refreshable
{
   void registerRefreshListener(RefreshListener listener);
   
   void setDirty(boolean dirty);
   
   boolean isDirty();
   
   boolean clearDirty();
   
   public interface RefreshListener
   {
      void refreshReady();
   }

}
