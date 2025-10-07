package com.cerner.fsi.oen.queue.dao.data;


public interface ListenerDo
{
   long getListenerId();

   void setListenerId(long listenerId);

   String getListenerAlias();

   void setListenerAlias(String listenerAlias);

   int getCompressionLevel();

   void setCompressionLevel(int compressionLevel);

   int getChunkSize();

   void setChunkSize(int chunkSize);

   String getListenerProperty(String key);

   void setListenerProperty(String key, String value);
}