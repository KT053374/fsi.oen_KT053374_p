package com.cerner.fsi.oen.plugin.connection.socket.async;


public class SelectorException extends Exception
{
   private static final long serialVersionUID = 2682391032043581189L;

   private SelectorWorker selectorWorker;
   
   public SelectorException(Exception parentException, SelectorWorker selectorWorker)
   {
      super(parentException);
      this.selectorWorker = selectorWorker;
   }

   public SelectorWorker getSelectorWorker()
   {
      return selectorWorker;
   }

   public void setSelectorWorker(SelectorWorker selectorWorker)
   {
      this.selectorWorker = selectorWorker;
   }
}
