package com.cerner.fsi.oen.config;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;

import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.config.step.StepConfig;
import com.cerner.fsi.oen.config.workpool.WorkPoolConfig;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.event.test.MockEvent;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.step.test.SimpleTestStep;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;
import com.cerner.fsi.oen.subscription.EventSubscription;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;

public abstract class BaseSubscribableContextualConfigTest<O extends Nameable & OenContextual, D extends NameableDo, X extends NameableType>
      extends BaseContextualConfigTest<O, D, X>
{
   protected static final String STEP_PROP_NAME = "prop";

   protected StepConfig stepConfig;

   protected WorkPoolConfig workPoolConfig;

   protected abstract MockEvent newTestEvent(String prop);

   @Override
   public void setUp()
   {
      super.setUp();

      stepConfig.load();
      workPoolConfig.load();
   }

   protected void doSave(O nameable)
   {
      OenEventSubscriptionRegistry subscriptionRegistry = (OenEventSubscriptionRegistry) nameable;

      Step testStep = stepConfig.create(null, SimpleTestStep.class, null);
      stepConfig.registerNew(testStep);
      stepConfig.save(testStep);

      OpenEngineEvent event1 = newTestEvent("A");
      EventSubscription<Step, OpenEngineEvent> subscription1 = new EventSubscription<Step, OpenEngineEvent>(event1);
      subscription1.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event1));
      subscription1.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event1));
      subscriptionRegistry.subscribe(subscription1);
      incrementChangedPropertiesCount(1);

      OpenEngineEvent event2 = newTestEvent("B");
      EventSubscription<Step, OpenEngineEvent> subscription2 = new EventSubscription<Step, OpenEngineEvent>(event2);
      subscription2.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event2));
      subscriptionRegistry.subscribe(subscription2);
      incrementChangedPropertiesCount(1);

      super.doSave(nameable);
   }

   protected void assertSave(O savedNameable, O loadedNameable)
   {
      int count;

      // Expected subscription count is the the set plus the number of subscriptions.
      count = jdbcCount("select * from si_oen_subscription");
      Assert.assertEquals(6, count);

      // Expected subscription step relation count is the number of facets.
      count = jdbcCount("select * from si_oen_subscription_step_r");
      Assert.assertEquals(3, count);

      super.assertSave(savedNameable, loadedNameable);
   }

   protected void doUpdate(O nameable)
   {
      OenEventSubscriptionRegistry subscriptionRegistry = (OenEventSubscriptionRegistry) nameable;

      Map<String, String> props = new HashMap<String, String>();
      props.put(STEP_PROP_NAME, SimpleTestStep.DEFAULT_PROP);

      Step testStep = stepConfig.get(SimpleTestStep.class, props);

      // Modify a subscription.
      OpenEngineEvent event1 = newTestEvent("A");
      EventSubscription<Step, OpenEngineEvent> subscription = new EventSubscription<Step, OpenEngineEvent>(event1);
      subscription.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event1));
      subscription.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event1));
      subscription.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event1));
      subscriptionRegistry.subscribe(subscription);

      // Remove a subscription.
      OpenEngineEvent event2 = newTestEvent("B");
      EventSubscription<Step, OpenEngineEvent> subscription2 = new EventSubscription<Step, OpenEngineEvent>(event2);
      subscriptionRegistry.unsubscribe(subscription2);

      // Add a subscription.
      OpenEngineEvent event3 = newTestEvent("C");
      EventSubscription<Step, OpenEngineEvent> subscription3 = new EventSubscription<Step, OpenEngineEvent>(event3);
      subscription3.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event3));
      subscription3.getFacets().add(new EventSubscriptionFacet<Step, OpenEngineEvent>(testStep, event3));
      subscriptionRegistry.subscribe(subscription3);

      super.doUpdate(nameable);
   }

   protected void assertUpdate(O updatedNameable, O loadedNameable)
   {
      int count;

      // Expected subscription count is the the set plus the number of subscriptions (one additional
      // endpoint subscription set).
      count = jdbcCount("select * from si_oen_subscription");
      Assert.assertEquals(7, count);

      // Expected subscription step relation count is the number of facets.
      count = jdbcCount("select * from si_oen_subscription_step_r");
      Assert.assertEquals(5, count);

      super.assertUpdate(updatedNameable, loadedNameable);
   }

   @Autowired
   public void setStepConfig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   @Autowired
   public void setWorkPoolConfig(WorkPoolConfig workPoolConfig)
   {
      this.workPoolConfig = workPoolConfig;
   }
}
