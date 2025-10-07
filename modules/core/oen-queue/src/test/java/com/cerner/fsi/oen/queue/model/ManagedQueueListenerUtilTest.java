package com.cerner.fsi.oen.queue.model;

import junit.framework.TestCase;

import com.cerner.fsi.oen.model.context.MappedOenContext;
import com.cerner.fsi.oen.model.endpoint.SourceEndpointImpl;

public class ManagedQueueListenerUtilTest extends TestCase
{
   public void testDeriveListenerAlias()
   {
      @SuppressWarnings("unused")
      SourceEndpointImpl sourceEndpoint = new SourceEndpointImpl(new MappedOenContext("testContext"));
   }
}
