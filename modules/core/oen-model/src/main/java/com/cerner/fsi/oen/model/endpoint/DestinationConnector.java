package com.cerner.fsi.oen.model.endpoint;

import com.cerner.fsi.oen.model.connection.conversation.Conversation;

public class DestinationConnector extends BaseConnector
{
   public DestinationConnector(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   public void doRun()
   {
      try
      {
         Conversation<?> conversation = connect();
         releaseConnection(conversation.getConnection());
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
      }
   }

   @Override
   protected void doActivate()
   {
   }

}
