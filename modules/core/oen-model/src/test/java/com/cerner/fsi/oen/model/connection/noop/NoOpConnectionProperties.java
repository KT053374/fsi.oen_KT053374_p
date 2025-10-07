package com.cerner.fsi.oen.model.connection.noop;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;

public class NoOpConnectionProperties extends BaseConnectionProperties
{
   private static final long serialVersionUID = 1L;

   public NoOpConnectionProperties()
   {
   }

   public NoOpConnectionProperties(long prepareConnectionTimeout, long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public ConnectionProperties clone()
   {
      return new NoOpConnectionProperties(prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public String toString()
   {
      return "NoOpConnectionProperties [prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout="
            + closeConversationTimeout + "]";
   }

}
