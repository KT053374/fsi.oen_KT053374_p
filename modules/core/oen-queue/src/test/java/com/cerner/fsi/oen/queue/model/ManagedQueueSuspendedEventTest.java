
package com.cerner.fsi.oen.queue.model;

import org.junit.Assert;

import org.junit.Test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;

public class ManagedQueueSuspendedEventTest
{
   private OenContext oenContext = OenContextTestHelper.getOenContext();;

   @Test
   public void testConstructorWithOenContext()
   {
      ManagedQueueSuspendedEvent managedQueueSuspendedEvent = new ManagedQueueSuspendedEvent(oenContext);
      Assert.assertEquals(oenContext, managedQueueSuspendedEvent.getOenContext());
   }
   
   @Test
   public void testContstructorWithEndpoint()
   {
      Endpoint endpoint = new DestinationEndpointImpl(oenContext);
      ManagedQueueSuspendedEvent managedQueueSuspendedEvent = new ManagedQueueSuspendedEvent(endpoint);
      Assert.assertEquals(oenContext, managedQueueSuspendedEvent.getOenContext());
   }
}
