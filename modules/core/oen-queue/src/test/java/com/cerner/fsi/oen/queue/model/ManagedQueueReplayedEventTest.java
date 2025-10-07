
package com.cerner.fsi.oen.queue.model;

import org.junit.Assert;

import org.junit.Test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;

public class ManagedQueueReplayedEventTest
{
   private OenContext oenContext = OenContextTestHelper.getOenContext();;

   @Test
   public void testConstructorWithOenContext()
   {
      ManagedQueueReplayedEvent managedQueueReplayedEvent = new ManagedQueueReplayedEvent(oenContext);
      Assert.assertEquals(oenContext, managedQueueReplayedEvent.getOenContext());
   }
   
   @Test
   public void testContstructorWithEndpoint()
   {
      Endpoint endpoint = new DestinationEndpointImpl(oenContext);
      ManagedQueueReplayedEvent managedQueueReplayedEvent = new ManagedQueueReplayedEvent(endpoint);
      Assert.assertEquals(oenContext, managedQueueReplayedEvent.getOenContext());
   }
}
