/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.queue.model;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class ManagedQueueListenerCallback
{
   public void onTrigger(long[] triggerIds, ManagedQueueListener managedQueueListener)
   {
   }

   public void onReplay(long[] triggerIds, ManagedQueueListener managedQueueListener)
   {
   }
   
   public void onSuspend(long[] triggerIds, ManagedQueueListener managedQueueListener)
   {
   }
   
   public void onNuke(long[] triggerIds, ManagedQueueListener managedQueueListener)
   {
   }
   
   public void onManualSkip(long[] triggerIds, ManagedQueueListener managedQueueListener)
   {
   }
}
