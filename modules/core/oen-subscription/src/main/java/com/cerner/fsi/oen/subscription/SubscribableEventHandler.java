package com.cerner.fsi.oen.subscription;



public interface SubscribableEventHandler<E extends SubscribableEvent> 
{
   void handle(E event) throws Exception;
}