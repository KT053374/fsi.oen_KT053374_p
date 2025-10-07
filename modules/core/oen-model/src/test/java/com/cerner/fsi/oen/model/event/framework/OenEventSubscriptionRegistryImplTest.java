package com.cerner.fsi.oen.model.event.framework;

import java.util.ArrayList;
import java.util.Collection;

import junit.framework.TestCase;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.event.BaseChannelLevelEvent;
import com.cerner.fsi.oen.model.event.BaseConnectionLevelEvent;
import com.cerner.fsi.oen.model.event.BaseConversationLevelEvent;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelEvent;
import com.cerner.fsi.oen.model.event.BaseMessageLevelEvent;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.ConnectionLevelEvent;
import com.cerner.fsi.oen.model.event.ConversationLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.subscription.EventSubscription;

@RunWith(Parameterized.class)
public class OenEventSubscriptionRegistryImplTest extends TestCase
{
   private static final OenContext oenContext = OenContextTestHelper.getOenContext();

   private OenEventSubscriptionRegistryImpl registry;

   private Class<? extends OpenEngineEvent> eventClass;

   public OenEventSubscriptionRegistryImplTest(Class<? extends OpenEngineEvent> eventClass)
   {
      this.eventClass = eventClass;
   }

   @Parameters
   public static Collection<Object[]> getTestParameters()
   {
      Collection<Object[]> params = new ArrayList<Object[]>();
      params.add(new Object[] { EndpointLevelEvent.class });
      params.add(new Object[] { ChannelLevelEvent.class });

      return params;
   }

   @Before
   public void setUp()
   {
      registry = new OenEventSubscriptionRegistryImpl(eventClass, eventClass.getName());
   }

   @Test
   public void testSubscribeEndpointLevel()
   {
      EndpointLevelEvent event = new BaseEndpointLevelEvent(oenContext)
      {
      };

      boolean success;
      try
      {
         success = registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(event));
      }
      catch (IllegalArgumentException e)
      {
         success = false;
      }

      assertTrue(success ^ ChannelLevelEvent.class.equals(eventClass));
   }

   @Test
   public void testSubscribeConnectionLevel()
   {
      ConnectionLevelEvent event = new BaseConnectionLevelEvent(oenContext)
      {
      };

      boolean success;
      try
      {
         success = registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(event));
      }
      catch (IllegalArgumentException e)
      {
         success = false;
      }

      assertTrue(success ^ ChannelLevelEvent.class.equals(eventClass));
   }

   @Test
   public void testSubscribeConversationLevel()
   {
      ConversationLevelEvent event = new BaseConversationLevelEvent(oenContext)
      {
      };

      boolean success;
      try
      {
         success = registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(event));
      }
      catch (IllegalArgumentException e)
      {
         success = false;
      }

      assertTrue(success ^ ChannelLevelEvent.class.equals(eventClass));
   }

   @Test
   public void testSubscribeMessageLevel()
   {
      MessageLevelEvent event = new BaseMessageLevelEvent(oenContext)
      {
      };

      boolean success;
      try
      {
         success = registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(event));
      }
      catch (IllegalArgumentException e)
      {
         success = false;
      }

      assertTrue(success ^ ChannelLevelEvent.class.equals(eventClass));
   }

   @Test
   public void testSubscribeChannelLevel()
   {
      ChannelLevelEvent event = new BaseChannelLevelEvent(oenContext)
      {
      };

      boolean success;
      try
      {
         success = registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(event));
      }
      catch (IllegalArgumentException e)
      {
         success = false;
      }

      assertTrue(success ^ EndpointLevelEvent.class.equals(eventClass));
   }

   @Test
   public void testSubscribeProcessLevel()
   {
      ProcessLevelEvent event = new BaseProcessLevelEvent(oenContext)
      {
      };

      boolean success;
      try
      {
         success = registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(event));
      }
      catch (IllegalArgumentException e)
      {
         success = false;
      }

      assertTrue(success ^ EndpointLevelEvent.class.equals(eventClass));
   }

   @Test
   public void testGetAllSubscriptions()
   {
      OenEventSubscriptionRegistryImpl parentRegistry = new MergableOenEventSubscriptionRegistryImpl(OpenEngineEvent.class, "event");
      registry.setParentRegistry(parentRegistry);

      parentRegistry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseEndpointLevelEvent(oenContext)
      {
      }));

      parentRegistry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseConnectionLevelEvent(oenContext)
      {
      }));

      parentRegistry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseConversationLevelEvent(oenContext)
      {
      }));

      parentRegistry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseMessageLevelEvent(oenContext)
      {
      }));
      
      parentRegistry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseChannelLevelEvent(oenContext)
      {
      }));

      parentRegistry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseProcessLevelEvent(oenContext)
      {
      }));
      
      if (EndpointLevelEvent.class.equals(eventClass))
      {
         registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseEndpointLevelEvent(oenContext)
         {
         }));
         
         Assert.assertEquals(1, registry.getAllSubscriptions(false).size());
         Assert.assertEquals(5, registry.getAllSubscriptions(true).size());
      }
      else
      {
         registry.subscribe(new EventSubscription<Step, OpenEngineEvent>(new BaseChannelLevelEvent(oenContext)
         {
         }));
         
         Assert.assertEquals(1, registry.getAllSubscriptions(false).size());
         Assert.assertEquals(3, registry.getAllSubscriptions(true).size());
      }
   }
}
