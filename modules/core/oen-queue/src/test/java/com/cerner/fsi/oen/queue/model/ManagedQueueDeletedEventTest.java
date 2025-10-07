
package com.cerner.fsi.oen.queue.model;

import org.junit.Assert;

import org.junit.Test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;

public class ManagedQueueDeletedEventTest
{
   private OenContext oenContext = OenContextTestHelper.getOenContext();

   @Test
   public void testConstructorWithOenContext()
   {
      ManagedQueueDeletedEvent managedQueueDeletedEvent = new ManagedQueueDeletedEvent(oenContext);
      Assert.assertEquals(oenContext, managedQueueDeletedEvent.getOenContext());
   }
   
   @Test
   public void testContstructorWithEndpoint()
   {
      Endpoint endpoint = new DestinationEndpointImpl(oenContext);
      ManagedQueueDeletedEvent managedQueueDeletedEvent = new ManagedQueueDeletedEvent(endpoint);
      Assert.assertEquals(oenContext, managedQueueDeletedEvent.getOenContext());
   }
}
