
package com.cerner.fsi.oen.queue.model;

import org.junit.Assert;

import org.junit.Test;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpointImpl;
import com.cerner.fsi.oen.model.endpoint.Endpoint;

public class ManagedQueueManualSkippedEventTest
{

   private OenContext oenContext = OenContextTestHelper.getOenContext();

   @Test
   public void testConstructorWithOenContext()
   {
      ManagedQueueManualSkippedEvent managedQueueManualSkippedEvent = new ManagedQueueManualSkippedEvent(oenContext);
      Assert.assertEquals(oenContext, managedQueueManualSkippedEvent.getOenContext());
   }
   
   @Test
   public void testContstructorWithEndpoint()
   {
      Endpoint endpoint = new DestinationEndpointImpl(oenContext);
      ManagedQueueManualSkippedEvent managedQueueManualSkippedEvent = new ManagedQueueManualSkippedEvent(endpoint);
      Assert.assertEquals(oenContext, managedQueueManualSkippedEvent.getOenContext());
   }
}
