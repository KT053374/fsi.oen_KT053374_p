
package com.cerner.fsi.oen.queue.model;

import org.junit.Assert;

import org.junit.Test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;

public class ManagedQueueTriggeredEventTest
{

   private OenContext oenContext = OenContextTestHelper.getOenContext();;

   @Test
   public void testConstructorWithOenContext()
   {
      ManagedQueueTriggeredEvent managedQueueTriggeredEvent = new ManagedQueueTriggeredEvent(oenContext);
      Assert.assertEquals(oenContext, managedQueueTriggeredEvent.getOenContext());
   }
   
   @Test
   public void testContstructorWithEndpoint()
   {
      Endpoint endpoint = new DestinationEndpointImpl(oenContext);
      ManagedQueueTriggeredEvent managedQueueTriggeredEvent = new ManagedQueueTriggeredEvent(endpoint);
      Assert.assertEquals(oenContext, managedQueueTriggeredEvent.getOenContext());
   }
}
