package com.cerner.fsi.oen.subscription;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import com.cerner.fsi.oen.subscription.test.EventSubscriberTestMock;
import com.cerner.fsi.oen.subscription.test.SubscribableEventMultiPropTestMock;
import com.cerner.fsi.oen.subscription.test.SubscribableEventTestMock;

public class EventSubscriptionRegistryTest
{
   private EventSubscriptionRegistry<EventSubscriberTestMock, SubscribableEventTestMock> registry;

   @Before
   public void setUp() throws Exception
   {
      registry = new EventSubscriptionRegistry<EventSubscriberTestMock, SubscribableEventTestMock>();
   }

   @After
   public void tearDown() throws Exception
   {
      registry = null;
   }

   /**
    * Subscribe with a subscription that has an event but no facets, then unsubscribe it.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndUnsubscribeWithNoFacets() throws EventSubscriptionException
   {
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            new SubscribableEventTestMock("A"));

      registry.subscribe(subscription);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      registry.unsubscribe(subscription);

      Assert.assertEquals(0, registry.getAllSubscriptions().size());
   }

   /**
    * Subscribe with a subscription that has an event and a single facet, then unsubscribe it.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndUnsubscribeWithOneFacet() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber = new EventSubscriberTestMock("subscriber1");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber, event));

      registry.subscribe(subscription);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      registry.unsubscribe(subscription);

      Assert.assertEquals(0, registry.getAllSubscriptions().size());
   }

   /**
    * Subscribe with a subscription that has an event and multiple facets. Verify the facets are
    * retrieved from the registered subscription in their natural order of subscription.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeWithMultipleFacets() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event));

      registry.subscribe(subscription);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription = registry.getSubscription(event);

      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());

      Assert.assertEquals(subscriber2, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());

      Assert.assertEquals(subscriber3, retrievedSubscription.getFacets().get(2).getSubscriber());
      Assert.assertEquals(new Integer(2), retrievedSubscription.getFacets().get(2).getSequence());
   }

   /**
    * Subscribe with a subscription that has an event and multiple facets with defined sequences.
    * Verify the facets are retrieved from the registered subscription in their explicit order of
    * subscription, even if they were subscribed in a different order.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeWithMultipleFacetsSequenced() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event, 0));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event, 2));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event, 1));

      registry.subscribe(subscription);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription = registry.getSubscription(event);

      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());

      Assert.assertEquals(subscriber3, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());

      Assert.assertEquals(subscriber2, retrievedSubscription.getFacets().get(2).getSubscriber());
      Assert.assertEquals(new Integer(2), retrievedSubscription.getFacets().get(2).getSequence());
   }

   /**
    * Subscribe with a subscription that has an event and multiple facets with some sequences
    * defined and other undefined. Verify the facets are retrieved from the registered subscription
    * in their explicit/implicit order of subscription.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeWithMultipleFacetsSequencedAndUnsequenced() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");
      EventSubscriberTestMock subscriber4 = new EventSubscriberTestMock("subscriber4");
      EventSubscriberTestMock subscriber5 = new EventSubscriberTestMock("subscriber5");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event, 0));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event, 2));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber4, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber5, event, 4));

      registry.subscribe(subscription);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription = registry.getSubscription(event);

      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());

      Assert.assertEquals(subscriber2, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());

      Assert.assertEquals(subscriber3, retrievedSubscription.getFacets().get(2).getSubscriber());
      Assert.assertEquals(new Integer(2), retrievedSubscription.getFacets().get(2).getSequence());

      Assert.assertEquals(subscriber4, retrievedSubscription.getFacets().get(3).getSubscriber());
      Assert.assertEquals(new Integer(3), retrievedSubscription.getFacets().get(3).getSequence());

      Assert.assertEquals(subscriber5, retrievedSubscription.getFacets().get(4).getSubscriber());
      Assert.assertEquals(new Integer(4), retrievedSubscription.getFacets().get(4).getSequence());
   }

   /**
    * Subscribe with a subscription that has an event and multiple facets with some sequences
    * defined and other undefined. Verify the facets are retrieved from the registered subscription
    * in their explicit/implicit order of subscription.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndUnsubscribeWithMultipleFacets() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event));

      registry.subscribe(subscription);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      registry.unsubscribe(subscription);

      Assert.assertEquals(0, registry.getAllSubscriptions().size());
   }

   /**
    * Subscribe with a subscription that has an event and no facets and verify that the subscription
    * key determines whether the same subscription is being overwritten; that is, even if equivalent
    * objects or even the same exact reference are used to subscribe with multiple times, the same
    * subscription is overwritten.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndUnsubscribeMultipleSame() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription3 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            new SubscribableEventTestMock("A"));

      Assert.assertTrue(subscription1.getEvent().getSubscriptionKey().equals(subscription2.getEvent().getSubscriptionKey()));

      // Same reference
      registry.subscribe(subscription1);
      registry.subscribe(subscription1);

      // Same equivalent object
      registry.subscribe(subscription2);
      registry.subscribe(subscription2.clone());
      registry.subscribe(subscription1.clone());
      registry.subscribe(subscription3);
      registry.subscribe(subscription3.clone());

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      registry.unsubscribe(subscription1);

      Assert.assertEquals(0, registry.getAllSubscriptions().size());
   }

   /**
    * Subscribe with three subscriptions with different subscription keys and verify that three
    * separate subscription registrations exist.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndUnsubscribeMultipleDifferent() throws EventSubscriptionException
   {
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            new SubscribableEventTestMock("A"));

      // Same event class, different property "B"
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            new SubscribableEventTestMock("B")
            {
            });

      // Different event class (inner class), same property "A"
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription3 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            new SubscribableEventTestMock("A")
            {
            });

      Assert.assertFalse(subscription1.getEvent().getSubscriptionKey().equals(subscription2.getEvent().getSubscriptionKey()));
      Assert.assertFalse(subscription1.getEvent().getSubscriptionKey().equals(subscription3.getEvent().getSubscriptionKey()));
      Assert.assertFalse(subscription2.getEvent().getSubscriptionKey().equals(subscription3.getEvent().getSubscriptionKey()));

      registry.subscribe(subscription1);
      registry.subscribe(subscription1);

      registry.subscribe(subscription2);
      registry.subscribe(subscription2);

      registry.subscribe(subscription3);
      registry.subscribe(subscription3);

      Assert.assertEquals(3, registry.getAllSubscriptions().size());

      registry.unsubscribe(subscription1);
      Assert.assertEquals(2, registry.getAllSubscriptions().size());

      registry.unsubscribe(subscription2);
      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      registry.unsubscribe(subscription3);
      Assert.assertEquals(0, registry.getAllSubscriptions().size());
   }

   /**
    * Subscribe with a subscription with no facets, then add three facets to the subscription and
    * verify the subscription has three facets when it is retrieved.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndAddFacets() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      registry.subscribe(subscription);

      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event));

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      subscription = registry.getSubscription(event);

      Assert.assertEquals(3, subscription.getFacets().size());
   }

   /**
    * Subscribe with a subscription with no facets, then add multiple facets to the subscription and
    * overwrite them.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndReplaceFacets() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");
      EventSubscriberTestMock subscriber4 = new EventSubscriberTestMock("subscriber4");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      registry.subscribe(subscription);

      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event, 0));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event, 1));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event, 1));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber4, event, 0));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event, 2));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event, 3));

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription = registry.getSubscription(event);

      Assert.assertEquals(subscriber4, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());

      Assert.assertEquals(subscriber3, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());

      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(2).getSubscriber());
      Assert.assertEquals(new Integer(2), retrievedSubscription.getFacets().get(2).getSequence());

      Assert.assertEquals(subscriber2, retrievedSubscription.getFacets().get(3).getSubscriber());
      Assert.assertEquals(new Integer(3), retrievedSubscription.getFacets().get(3).getSequence());
   }

   /**
    * Subscribe with no subscription, only facets, verifying that a subscriptions is implicitly
    * created to hold the facets.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeWithFacetsOnly() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event));

      Assert.assertEquals(1, registry.getAllSubscriptions().size());
   }

   /**
    * Subscribe with a subscription with facets, then attempt to illegally alter the subscription by
    * directly removing facets from the subscription used to subscribe. Verify the registered
    * subscription retrieved is unaffected.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndAlterFacets() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event));
      subscription.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event));

      registry.subscribe(subscription);

      subscription.getFacets().remove(0);

      // Subscription should be unaffected with all facets still intact.
      Assert.assertEquals(3, registry.getAllSubscriptions().iterator().next().getFacets().size());
   }

   /**
    * Subscribe with a subscription with no facets, then add three facets to the subscription and
    * verify the subscription has three facets when it is retrieved. Remove and re-add facets.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeAndUnsubscribeWithFacetsOnly() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock> facet1 = new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(
            subscriber1, event, 0);
      EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock> facet2 = new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(
            subscriber2, event, 1);
      EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock> facet3 = new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(
            subscriber3, event, 2);

      registry.subscribe(facet1);
      registry.subscribe(facet2);
      registry.subscribe(facet3);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      // Remove the second facet.
      registry.unsubscribe(facet2);

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription = registry.getSubscription(event);

      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());

      Assert.assertEquals(subscriber3, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());

      // Add the second facet back (it should replace the facet tied to subscriber3).
      registry.subscribe(facet2);

      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());

      Assert.assertEquals(subscriber2, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());

      // Add the third facet back.
      registry.subscribe(facet3);

      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());

      Assert.assertEquals(subscriber2, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());

      Assert.assertEquals(subscriber3, retrievedSubscription.getFacets().get(2).getSubscriber());
      Assert.assertEquals(new Integer(2), retrievedSubscription.getFacets().get(2).getSequence());
   }

   /**
    * Subscribe with multiple subscriptions with different facets, and verify that subscribing with
    * a different subscription with equivalent subscription properties will overwrite the previous.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testOverwriteSubscriptions() throws EventSubscriptionException
   {
      SubscribableEventTestMock event1 = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      // Event with prop A has 2 subscribers.
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, false);
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event1));

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription;

      registry.subscribe(subscription1);
      retrievedSubscription = registry.getSubscription(event1);

      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Second subscription using same subscription prop A but with one subscriber will overwrite
      // the first with two subscribers.
      SubscribableEventTestMock event2 = new SubscribableEventTestMock("A");
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, true);
      subscription2.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event2));

      registry.subscribe(subscription2);

      // Retrieve using the first event to see if it was overwritten by the second.
      retrievedSubscription = registry.getSubscription(event1);

      // The second subscription overwrote the first.
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());
   }

   /**
    * Subscribe a literal subscription, then add a wildcard subscription and ensure they remain two
    * distinct subscriptions. Retrieve the literal subscription with exact subscription properties
    * but retrieve the wildcard subscription when the property doesn't match the literal
    * subscription's properties. Ensure that the literal subscription can't unsubscribe the wildcard
    * subscription, but a subscription with matching wildcard properties can unsubscribe itself.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testWildcardSubscription() throws EventSubscriptionException
   {
      SubscribableEventTestMock event1 = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      // Event with prop A has 2 subscribers.
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, false);
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event1));

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription;

      registry.subscribe(subscription1);
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Wildcard subscription with one subscriber will not overwrite the first with two
      // subscribers.
      SubscribableEventTestMock event2 = new SubscribableEventTestMock(null);
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event2, true);
      subscription2.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event2));

      registry.subscribe(subscription2);
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Wildcard subscription didn't overwrite the first but is a separate subscription.
      Assert.assertEquals(2, registry.getAllSubscriptions().size());

      // But literal subscription can be used to retrieved the wildcard subscription with one
      // subscriber.
      SubscribableEventTestMock event3 = new SubscribableEventTestMock("B");
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // The same literal subscription can't be used however to unsubscribe the wildcard
      // subscription.
      NonexistentEventSubscriptionException exception = null;
      try
      {
         registry.unsubscribe(new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(event3));
      }
      catch (NonexistentEventSubscriptionException e)
      {
         exception = e;
      }
      Assert.assertNotNull(exception);

      // But the wildcard subscription can be used to unsubscribe, leaving only the literal
      // subscription.
      registry.unsubscribe(new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(event2));
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertNull(retrievedSubscription);

      Assert.assertEquals(1, registry.getAllSubscriptions().size());

      // Literal subscrition still there.
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());
   }

   /**
    * Subscribe a literal subscription, then add a wildcard subscription and ensure they remain two
    * distinct subscriptions. Retrieve the literal subscription with exact subscription properties
    * but retrieve the wildcard subscription when the property doesn't match the literal
    * subscription's properties. Overwrite the wildcard subscription and ensure the literal
    * subscription wasn't overwritten.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testOverwriteWildcardSubscription() throws EventSubscriptionException
   {
      SubscribableEventTestMock event1 = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      // Event with prop A has 2 subscribers.
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, false);
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event1));

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription;

      registry.subscribe(subscription1);
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Wildcard subscription with one subscriber will not overwrite the first with two
      // subscribers.
      SubscribableEventTestMock event2 = new SubscribableEventTestMock(null);
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event2, true);
      subscription2.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event2));

      registry.subscribe(subscription2);

      // Wildcard properties will match the literal subscription.
      retrievedSubscription = registry.getSubscription(event2);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // But wildcard properties that don't match the literal will match the wildcard.
      SubscribableEventTestMock event3 = new SubscribableEventTestMock("B");
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // Overwrite the wildcard to have 3 subscribers.
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription3 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event2, true);
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event2));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event2));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event2));

      registry.subscribe(subscription3);

      // Now matching the wildcard with literal properties that don't match the literal returns 3
      // subscribers.
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());

      // But matching the literal still works.
      retrievedSubscription = registry.getSubscription(event2);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());
   }

   /**
    * Subscribe a wildcard subscription rather than a literal subscription first (as above), then
    * subscribe literal subscriptions and ensure that the literal subscriptions are preferred over
    * the wildcard subscription. Ensure that wildcard subscription properties will match one of the
    * literals (FIFO). Also ensure that a literal with no matching literal will match the wildcard.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testLiteralSubscriptionPrecedenceOverWildcard() throws EventSubscriptionException
   {
      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      // Subscribe with an event that has a wildcard subscription property (null).
      SubscribableEventTestMock event1 = new SubscribableEventTestMock(null);
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, true);
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event1));

      registry.subscribe(subscription1);

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription;

      // Retrieving with the wildcard matching works.
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Retrieving with a literal subscription property works.
      SubscribableEventTestMock event2 = new SubscribableEventTestMock("A");
      retrievedSubscription = registry.getSubscription(event2);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Adding two other literal subscription properties; they should take precedence.
      SubscribableEventTestMock event3 = new SubscribableEventTestMock("B");
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event3, true);
      subscription2.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event3));

      registry.subscribe(subscription2);

      SubscribableEventTestMock event4 = new SubscribableEventTestMock("C");
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription3 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event4, true);
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event4));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event4));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event4));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event4));

      registry.subscribe(subscription3);

      // Literals take precedence over the wildcard.
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());
      retrievedSubscription = registry.getSubscription(event4);
      Assert.assertEquals(4, retrievedSubscription.getFacets().size());

      // But wildcard will also find literals.
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // And a new literal with no literal matching subscription will still match the wildcard.
      SubscribableEventTestMock event5 = new SubscribableEventTestMock("D");
      retrievedSubscription = registry.getSubscription(event5);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());
   }

   /**
    * Subscribe a literal subscription, then add a multi-wildcard subscription and ensure they
    * remain two distinct subscriptions. Retrieve the literal subscription with exact subscription
    * properties but retrieve the multi-wildcard subscription when one or both of the properties
    * don't match the literal subscription's properties. Retrieve the multi-wildcard subscription
    * with a partial wildcard subscription, and retrieve the literal subscription with a partial
    * wildcard subscription, where the non-wildcard property matches the literal subscription's
    * property.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testMultipleWildcardsSubscription() throws EventSubscriptionException
   {
      SubscribableEventTestMock event1 = new SubscribableEventMultiPropTestMock("A", "1");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      // Event with props A,1 has 2 subscribers.
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, false);
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event1));

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription;

      registry.subscribe(subscription1);
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Full wildcard subscription will not overwrite the first.
      SubscribableEventTestMock event2 = new SubscribableEventMultiPropTestMock(null, null);
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event2, true);
      subscription2.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event2));

      registry.subscribe(subscription2);
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Wildcard subscription didn't overwrite the first but is a separate subscription.
      Assert.assertEquals(2, registry.getAllSubscriptions().size());

      // But literal subscription can be used to retrieved the wildcard subscription.
      SubscribableEventTestMock event3 = new SubscribableEventMultiPropTestMock("B", "2");
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // And a partial wildcard subscription can be used to retrieved the wildcard subscription.
      SubscribableEventTestMock event4 = new SubscribableEventMultiPropTestMock("B", null);
      retrievedSubscription = registry.getSubscription(event4);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // Or a partial wildcard subscription can match the literal subscription.
      SubscribableEventTestMock event5 = new SubscribableEventMultiPropTestMock("A", null);
      retrievedSubscription = registry.getSubscription(event5);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Partial wildcard subscription will not overwrite the first two.
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription3 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event4, true);
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event4));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event4));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event4));

      registry.subscribe(subscription3);
      retrievedSubscription = registry.getSubscription(event4);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());

      // Wildcard subscription didn't overwrite the first but is a separate subscription.
      Assert.assertEquals(3, registry.getAllSubscriptions().size());

      // Literal subscription prefers matching the partial wildcard subscription over the fully
      // wildcard subscription.
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());
   }

   /**
    * Subscribe a wildcard subscription, then subscribe partial wildcard subscriptions. Ensure that
    * partials are preferred over full wildcards. If a literal subscription matches neither partial,
    * then ensure the full wildcard matches. If literal subscription properties match two different
    * partials, then ensure they are preferred in FIFO order.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testMultipleWildcardSubscriptionPrecedence() throws EventSubscriptionException
   {
      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription;

      // Subscribe with an event that has multiple wildcard subscription properties.
      SubscribableEventTestMock event1 = new SubscribableEventMultiPropTestMock(null, null);
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, true);
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event1));

      registry.subscribe(subscription1);

      // Retrieving with the wildcard matching works.
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Subscribe with an event that has one wildcard subscription property and one literal.
      SubscribableEventTestMock event2 = new SubscribableEventMultiPropTestMock("A", null);
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription2 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event2, true);
      subscription2.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));

      registry.subscribe(subscription2);

      // Retrieving with the wildcard matching prefers the subscription with one literal.
      retrievedSubscription = registry.getSubscription(event2);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // Retrieving with the literal matching prefers the subscription with one literal.
      SubscribableEventTestMock event3 = new SubscribableEventMultiPropTestMock("A", "1");
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // But literal properties that don't match the partial wildcard still match the full wildcard.
      SubscribableEventTestMock event4 = new SubscribableEventMultiPropTestMock("B", "1");
      retrievedSubscription = registry.getSubscription(event4);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // And partial wildcard properties that don't match the partial wildcard still match the full
      // wildcard.
      SubscribableEventTestMock event5 = new SubscribableEventMultiPropTestMock("B", null);
      retrievedSubscription = registry.getSubscription(event5);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());

      // Subscribe with an event that has one wildcard subscription property and one literal.
      SubscribableEventTestMock event6 = new SubscribableEventMultiPropTestMock(null, "1");
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription3 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event6, true);
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event6));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event6));
      subscription3.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event6));

      registry.subscribe(subscription3);

      // Matching the new wildcard works.
      retrievedSubscription = registry.getSubscription(event6);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());

      // The new wildcard takes precedence over the full wildcard matched earlier.
      retrievedSubscription = registry.getSubscription(event4);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());

      // But properties that match both partial wildcard subscriptions will match the first partial
      // wildcard.
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // Finally a literal that matches neither partial wildcard will still match the full wildcard.
      SubscribableEventTestMock event7 = new SubscribableEventMultiPropTestMock("B", "2");
      retrievedSubscription = registry.getSubscription(event7);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());
   }

   /**
    * Subscribe a wildcard subscription with two facets. Subscribe an additional facet with the same
    * wildcard and ensure the original wildcard subscription was modified. Subscribe a facet with a
    * literal property and ensure the wildcard subscription was not modified, but instead that a
    * separate new literal subscription was created. Subscribe a facet with a wildcard property and
    * ensure both literal and wildcard subscriptions are modified. Subscribe another literal facet
    * and ensure a second separate subscription is created, then subscribe another wildcard facet
    * and ensure both literal subscriptions and the wildcard subscription are modified.
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testSubscribeWildcardSubscriptionAndAddFacets() throws EventSubscriptionException
   {
      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription;

      // Subscribe with an event that has a wildcard subscription property.
      SubscribableEventTestMock event1 = new SubscribableEventTestMock(null);
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription1 = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event1, true);
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event1));
      subscription1.getFacets().add(
            new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event1));

      registry.subscribe(subscription1);

      // Subscribe a facet with a wildcard and ensure the original wildcard subscription was
      // modified.
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event1));
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());

      // Subscribe another facet with a literal property and ensure the original wildcard
      // subscription was not modified.
      SubscribableEventTestMock event2 = new SubscribableEventTestMock("A");
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event2));

      // But the literal facet created a separate subscription.
      Assert.assertEquals(2, registry.getAllSubscriptions().size());
      retrievedSubscription = registry.getSubscription(event2);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // Now the newly created literal is preferred over the wildcard when retrieving with wildcard.
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // And literal properties that don't match the literal will match the wildcard.
      SubscribableEventTestMock event3 = new SubscribableEventTestMock("X");
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());

      // Subscribe a facet with a wildcard and ensure both wildcard and literal subscriptions were
      // modified.
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event1));
      retrievedSubscription = registry.getSubscription(event1);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(4, retrievedSubscription.getFacets().size());

      // Subscribe a facet with a literal that doesn't match the literal subscription which will
      // create a second literal subscription.
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event3));
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(1, retrievedSubscription.getFacets().size());

      // Subscribe a facet with a wildcard and ensure that both literal subscriptions were modified
      // as well as the wildcard.
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event1));
      retrievedSubscription = registry.getSubscription(event2);
      Assert.assertEquals(3, retrievedSubscription.getFacets().size());
      retrievedSubscription = registry.getSubscription(event3);
      Assert.assertEquals(2, retrievedSubscription.getFacets().size());
      SubscribableEventTestMock event4 = new SubscribableEventTestMock("Y");
      retrievedSubscription = registry.getSubscription(event4);
      Assert.assertEquals(5, retrievedSubscription.getFacets().size());
   }
   
   /**
    * Test that when the no clobber option is set on a subscription facet that it inserts into the
    * list shifting subsequent items rather than overwriting the current facet at the insert index
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testNoClobberSubscribeInsertion() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      registry.subscribe(subscription);

      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event, 0));
      
      EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock> facet = new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event, 0);
      registry.subscribe(facet, true);
      
      Assert.assertEquals(1, registry.getAllSubscriptions().size());
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription = registry.getSubscription(event);

      Assert.assertEquals(2, retrievedSubscription.getFacets().size());
      
      Assert.assertEquals(subscriber2, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());
      
      Assert.assertEquals(subscriber1, retrievedSubscription.getFacets().get(1).getSubscriber());
      Assert.assertEquals(new Integer(1), retrievedSubscription.getFacets().get(1).getSequence());
   }
   
   
   /**
    * Tests support for negative subscription indexing (indexing relative to the end of the list
    * rather than the beginning)
    * 
    * @throws EventSubscriptionException
    */
   @Test
   public void testNegativeSubscriptionIndex() throws EventSubscriptionException
   {
      SubscribableEventTestMock event = new SubscribableEventTestMock("A");

      EventSubscriberTestMock subscriber1 = new EventSubscriberTestMock("subscriber1");
      EventSubscriberTestMock subscriber2 = new EventSubscriberTestMock("subscriber2");
      EventSubscriberTestMock subscriber3 = new EventSubscriberTestMock("subscriber3");
      EventSubscriberTestMock subscriber4 = new EventSubscriberTestMock("subscriber4");
      EventSubscriberTestMock subscriber5 = new EventSubscriberTestMock("subscriber5");
      EventSubscriberTestMock subscriber6 = new EventSubscriberTestMock("subscriber6");

      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> subscription = new EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock>(
            event);

      registry.subscribe(subscription);

      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber1, event, 0));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber2, event, 1));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber3, event, 2));
      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber4, event, 3));
      
      Assert.assertEquals(1, registry.getAllSubscriptions().size());
      EventSubscription<EventSubscriberTestMock, SubscribableEventTestMock> retrievedSubscription = registry.getSubscription(event);

      Assert.assertEquals(4, retrievedSubscription.getFacets().size());
      

      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber5, event, -1));
      
      Assert.assertEquals(4, retrievedSubscription.getFacets().size());
      Assert.assertEquals(subscriber5, retrievedSubscription.getFacets().get(3).getSubscriber());
      Assert.assertEquals(new Integer(3), retrievedSubscription.getFacets().get(3).getSequence());
      

      registry.subscribe(new EventSubscriptionFacet<EventSubscriberTestMock, SubscribableEventTestMock>(subscriber6, event, -20));
      
      Assert.assertEquals(4, retrievedSubscription.getFacets().size());
      Assert.assertEquals(subscriber6, retrievedSubscription.getFacets().get(0).getSubscriber());
      Assert.assertEquals(new Integer(0), retrievedSubscription.getFacets().get(0).getSequence());
   }
}
