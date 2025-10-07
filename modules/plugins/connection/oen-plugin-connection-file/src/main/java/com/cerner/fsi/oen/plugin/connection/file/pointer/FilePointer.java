package com.cerner.fsi.oen.plugin.connection.file.pointer;

import java.io.File;

import com.cerner.fsi.oen.model.comchannel.MultipleChannelContexts;

public interface FilePointer extends MultipleChannelContexts
{
   void setPointer(File file, long position);
   
   void commitPointer();
   
   void commitPointer(String channelName);
  
   File getFile();
   
   long getPosition();
}
