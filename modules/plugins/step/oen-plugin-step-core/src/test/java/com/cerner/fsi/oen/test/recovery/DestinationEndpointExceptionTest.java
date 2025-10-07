package com.cerner.fsi.oen.test.recovery;

import org.junit.Test;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.router.RouteException;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.plugin.step.core.route.RouteStep;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;

public abstract class DestinationEndpointExceptionTest extends BaseErrorRecoveryTest
{
   @Test
   public void testRouteExceptionRecovery()
   {
      RouteStep routeStep = new RouteStep();      
      
      EventSubscription<Step, OpenEngineEvent> subscription = new EventSubscription<Step, OpenEngineEvent>(new RouteException(oenContext));
      
      //subscription.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(routeStep, new RouteException(oenContext), ));
      
      destinationEndpoint.subscribe(subscription);
      
   }
}
