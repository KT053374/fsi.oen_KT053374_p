package com.cerner.fsi.oen.facade;

public interface OenRequestReplyServerFacade extends OenServerFacade
{
   void onMessageRequest();

   void onMessageAck();

   void onMessageNack();

   void onMessageReply();
}
