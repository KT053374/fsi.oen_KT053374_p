package com.cerner.fsi.oen.common.state;

public interface Disposable
{
   boolean isDisposed();

   void dispose() throws Exception;
}
