package com.cerner.fsi.oen.queue.model;

public interface ManagedQueue
{
   void open() throws QueueException;

   void close() throws QueueException;

   boolean isOpen();

   int getSize();

   String getListenerAlias();

   int getCompressionChunkSize();

   int getCompressionLevel();

   boolean isForceRegistration();

   void setForceRegistration(boolean forceRegistration);

   String getListenerMetadata(String key);
}
