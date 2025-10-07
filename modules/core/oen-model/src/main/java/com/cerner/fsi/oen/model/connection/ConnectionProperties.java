package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.plugin.OenPluginProperties;

public interface ConnectionProperties extends ConnectionAdapterDescriptor, OenPluginProperties, Cloneable
{
   int DEFAULT_PREPARE_CONNECTION_TIMEOUT = 90000;

   int DEFAULT_CLOSE_CONVERSATION_TIMEOUT = 90000;

   void setPrepareConnectionTimeout(long prepareConnectionTimeout);

   void setCloseConversationTimeout(long closeConversationTimeout);

   /**
    * @see java.lang.Object#clone()
    */
   ConnectionProperties clone();
}