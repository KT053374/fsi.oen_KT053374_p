
package com.cerner.fsi.oen.queue.model;


public class QueueException extends Exception
{
   private static final long serialVersionUID = -4110090756673027414L;
   
   private ManagedQueue managedQueue;

   public QueueException(ManagedQueue managedQueue)
   {
      super();
      this.managedQueue = managedQueue;
   }

   public QueueException(String message, Throwable cause, ManagedQueue managedQueue)
   {
      super(message, cause);
      this.managedQueue = managedQueue;
   }

   public QueueException(String message, ManagedQueue managedQueue)
   {
      super(message);
      this.managedQueue = managedQueue;
   }

   public QueueException(Throwable cause, ManagedQueue managedQueue)
   {
      super(cause);
      this.managedQueue = managedQueue;
   }

   public ManagedQueue getManagedQueue()
   {
      return managedQueue;
   }
}
