package com.cerner.fsi.oen.model.step;

import static org.mockito.Matchers.argThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.Collection;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatcher;
import org.mockito.InOrder;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.common.util.ReflectionUtils;
import com.cerner.fsi.oen.model.context.BaseOenContext;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseOpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent.EventCompletionListener;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistryImpl;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.model.step.nullstep.NullStep;
import com.cerner.fsi.oen.subscription.EventSubscriptionFacet;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-model-test.xml")
public class StepManagerTest
{
   private StepManager stepManager;

   private OenContext oenContext;

   private OenEventSubscriptionRegistry subscriptionRegistry;

   @Before
   public void setUp()
   {
      subscriptionRegistry = new OenEventSubscriptionRegistryImpl(OpenEngineEvent.class, oenContext.getName());
      ((BaseOenContext) oenContext).setDefaultSubscriptionRegistry(subscriptionRegistry);
      stepManager.init();

      ReflectionUtils.innerClassHack = new ReflectionUtils.InnerClassHack(this)
      {
         public Object newInstance(Constructor<?> constructor, Object... parameters) throws Exception
         {
            return constructor.newInstance(parameters);
         }
      };
   }

   public static NullStep createTestStep(NullStep step)
   {
      step = spy(step);

      return step;
   }

   /**
    * Successfully submit an event.
    * 
    * @throws InterruptedException
    */
   @Test
   public void testSubmitEventWithNoStepSubscription() throws InterruptedException
   {
      final OpenEngineEvent event = new BaseOpenEngineEvent(oenContext)
      {
      };
      final EventCompletionListener listener = mock(EventCompletionListener.class);
      event.addEventCompletionListener(listener);

      stepManager.submitEvent(event);
      verify(listener).notifyEventCompletion(event);
   }

   /**
    * Submit an event and successfully handle it with the subscribed step.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitEventWithStepSubscription() throws InterruptedException, OpenEngineException
   {
      final NullStep step = createTestStep(new NullStep());
      final OpenEngineEvent event = new BaseOpenEngineEvent(oenContext)
      {
      };
      final EventCompletionListener listener = mock(EventCompletionListener.class);
      event.addEventCompletionListener(listener);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step, event));

      stepManager.submitEvent(event);

      verify(step).handle(event);
      verify(listener).notifyEventCompletion(event);
   }

   /**
    * Submit an event and successfully handle it with the step subscribed to the event's superclass.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitEventWithStepSubscriptionToSuperClass() throws InterruptedException, OpenEngineException
   {
      final NullStep step = createTestStep(new NullStep());

      class SuperClassEvent extends BaseOpenEngineEvent
      {
         public SuperClassEvent(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      final OpenEngineEvent subClassEvent = new SuperClassEvent(oenContext)
      {
      };
      final EventCompletionListener listener = mock(EventCompletionListener.class);
      subClassEvent.addEventCompletionListener(listener);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step, new SuperClassEvent(oenContext)));

      stepManager.submitEvent(subClassEvent);

      verify(step).handle(subClassEvent);
      verify(listener).notifyEventCompletion(subClassEvent);
   }

   /**
    * Submit an exception event and successfully handle it with the subscribed step.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitExceptionWithStepSubscription() throws InterruptedException, OpenEngineException
   {
      final NullStep step = createTestStep(new NullStep());
      final OpenEngineException exception = new OpenEngineException(oenContext);
      final EventCompletionListener listener = mock(EventCompletionListener.class);
      exception.addEventCompletionListener(listener);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step, exception));

      stepManager.submitEvent(exception);

      verify(step).handle(exception);
      verify(listener).notifyEventCompletion(exception);
   }

   /**
    * Submit an exception and successfully handle it with the step subscribed to the exception's
    * superclass.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   @SuppressWarnings("serial")
   public void testSubmitExceptionWithStepSubscriptionToSuperClass() throws InterruptedException, OpenEngineException
   {
      final NullStep step = createTestStep(new NullStep());

      class SuperClassException extends OpenEngineException
      {
         @Property
         String superClassProp;

         public SuperClassException(OenContext oenContext, String superClassProp)
         {
            super(oenContext);
            this.superClassProp = superClassProp;
         }

         public boolean compareSubscriptionProperties(SubscribableEvent event)
         {
            if (super.compareSubscriptionProperties(event))
            {
               if (event instanceof SuperClassException)
               {
                  SuperClassException that = (SuperClassException) event;
                  return that.superClassProp == null || that.superClassProp.equals(this.superClassProp);
               }
            }

            return false;
         }
      }

      class SubClassException extends SuperClassException
      {
         @Property
         String subClassProp;

         public SubClassException(OenContext oenContext, String subClassProp, String superClassProp)
         {
            super(oenContext, superClassProp);
            this.subClassProp = subClassProp;
         }

         public boolean compareSubscriptionProperties(SubscribableEvent event)
         {
            if (super.compareSubscriptionProperties(event))
            {
               if (event instanceof SubClassException)
               {
                  SubClassException that = (SubClassException) event;
                  return that.subClassProp == null || that.subClassProp.equals(this.subClassProp);
               }
            }

            return false;
         }
      }

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step, new SuperClassException(oenContext,
            "super")));

      final SubClassException subClassException1 = new SubClassException(oenContext, "sub", "super");
      final SubClassException subClassException2 = new SubClassException(oenContext, "sub", "notsuper");
      final SubClassException subClassException3 = new SubClassException(oenContext, "whocares", "super");
      final EventCompletionListener listener1 = mock(EventCompletionListener.class);
      subClassException1.addEventCompletionListener(listener1);
      final EventCompletionListener listener2 = mock(EventCompletionListener.class);
      subClassException2.addEventCompletionListener(listener2);
      final EventCompletionListener listener3 = mock(EventCompletionListener.class);
      subClassException3.addEventCompletionListener(listener3);

      // First exception should hit the step.

      stepManager.submitEvent(subClassException1);
      verify(step, times(1)).handle((OpenEngineException) subClassException1);
      verify(listener1).notifyEventCompletion(subClassException1);

      // Second exception should not.

      stepManager.submitEvent(subClassException2);
      verify(step, never()).handle((OpenEngineException) subClassException2);
      verify(listener2).notifyEventCompletion(subClassException2);

      // Third exception should hit the step.

      stepManager.submitEvent(subClassException3);
      verify(step, times(1)).handle((OpenEngineException) subClassException3);
      verify(listener3).notifyEventCompletion(subClassException3);
   }

   /**
    * Submit a cascading exception event with cascaded exception events and successfully handle the
    * cascaded exception events, followed by the cascading exception event that holds them, with the
    * subscribed steps, and verify the steps were handled in the anticipated order.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   @SuppressWarnings("serial")
   public void testSubmitCascadedExceptionsWithStepSubscriptions() throws InterruptedException, OpenEngineException
   {
      final NullStep step1 = createTestStep(new NullStep());
      final NullStep step2 = createTestStep(new NullStep());
      final NullStep step3 = createTestStep(new NullStep());

      final OpenEngineException cascadedException1 = new OpenEngineException(oenContext);

      class AlternateException extends OpenEngineException
      {
         public AlternateException(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      final OpenEngineException cascadedException2 = new AlternateException(oenContext);

      final EventCompletionListener listener1 = mock(EventCompletionListener.class);
      cascadedException1.addEventCompletionListener(listener1);

      final EventCompletionListener listener2 = mock(EventCompletionListener.class);
      cascadedException2.addEventCompletionListener(listener2);

      class CascadingExceptionTestEvent extends OpenEngineException implements CascadingException<OpenEngineException>
      {
         public CascadingExceptionTestEvent(OenContext oenContext)
         {
            super(oenContext);
         }

         public Collection<OpenEngineException> getExceptionCascade()
         {
            return Arrays.asList(cascadedException1, cascadedException2);
         }
      }

      final OpenEngineException exception = new CascadingExceptionTestEvent(oenContext);
      final EventCompletionListener listener3 = mock(EventCompletionListener.class);
      exception.addEventCompletionListener(listener3);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, cascadedException1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, cascadedException2));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, exception));

      stepManager.submitEvent(exception);

      InOrder inOrder = inOrder(step1, step2, step3);

      inOrder.verify(step1).handle(cascadedException1);
      verify(step1, never()).handle(cascadedException2);
      verify(step1, never()).handle(exception);

      inOrder.verify(step2).handle(cascadedException2);
      verify(step2, never()).handle(cascadedException1);
      verify(step2, never()).handle(exception);

      inOrder.verify(step3).handle(exception);
      verify(step3, never()).handle(cascadedException1);
      verify(step3, never()).handle(cascadedException2);

      verify(listener1).notifyEventCompletion(cascadedException1);
      verify(listener2).notifyEventCompletion(cascadedException2);
      verify(listener3).notifyEventCompletion(exception);
   }

   /**
    * Submit exceptions of the same class that are subscribed to steps at different severity levels.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitExceptionsSubscribedWithDifferentSeverities() throws InterruptedException, OpenEngineException
   {
      final NullStep step1 = createTestStep(new NullStep());
      final NullStep step2 = createTestStep(new NullStep());
      final NullStep step3 = createTestStep(new NullStep());

      final OpenEngineException exception1 = new OpenEngineException(oenContext);
      exception1.setSeverityLevel(0);
      final OpenEngineException exception2 = new OpenEngineException(oenContext);
      exception2.setSeverityLevel(1);
      final OpenEngineException exception3 = new OpenEngineException(oenContext);
      exception3.setSeverityLevel(2);

      final EventCompletionListener listener1 = mock(EventCompletionListener.class);
      exception1.addEventCompletionListener(listener1);

      final EventCompletionListener listener2 = mock(EventCompletionListener.class);
      exception2.addEventCompletionListener(listener2);

      final EventCompletionListener listener3 = mock(EventCompletionListener.class);
      exception3.addEventCompletionListener(listener3);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, exception1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, exception2));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, exception3));

      stepManager.submitEvent(exception1);
      stepManager.submitEvent(exception2);
      stepManager.submitEvent(exception3);

      verify(step1).handle(exception1);
      verify(step1, never()).handle(exception2);
      verify(step1, never()).handle(exception3);

      verify(step2).handle(exception2);
      verify(step2, never()).handle(exception1);
      verify(step2, never()).handle(exception3);

      verify(step3).handle(exception3);
      verify(step3, never()).handle(exception1);
      verify(step3, never()).handle(exception2);

      verify(listener1).notifyEventCompletion(exception1);
      verify(listener2).notifyEventCompletion(exception2);
      verify(listener3).notifyEventCompletion(exception3);
   }

   /**
    * Submit exception that is subscribed to steps at different severity levels and process it
    * through all of its severity levels. A new exception instance is thrown by each step every
    * time.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitExceptionWithProgressingSeverityAndMultipleTries() throws InterruptedException, OpenEngineException
   {
      final NullStep step1 = createTestStep(new NullStep());
      final NullStep step2 = createTestStep(new NullStep());
      final NullStep step3 = createTestStep(new NullStep());

      final OpenEngineException exception1 = new OpenEngineException(oenContext);
      exception1.setSeverityLevel(0);
      exception1.setTryCount(3);
      final OpenEngineException exception2 = new OpenEngineException(oenContext);
      exception2.setSeverityLevel(1);
      exception2.setTryCount(1);
      final OpenEngineException exception3 = new OpenEngineException(oenContext);
      exception3.setSeverityLevel(2);
      exception3.setTryCount(2);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, exception1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, exception2));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, exception3));

      final OpenEngineException submittedException = new OpenEngineException(oenContext);

      class IsSameEventClass extends ArgumentMatcher<OpenEngineException>
      {
         public boolean matches(Object event)
         {
            return ((OpenEngineException) event).getClass().equals(submittedException.getClass());
         }
      }

      // All three steps will throw a new exception each time.
      for (Step step : Arrays.asList(new Step[] { step1, step2, step3 }))
      {
         doAnswer(new Answer<Object>()
         {
            public Object answer(InvocationOnMock invocation) throws Throwable
            {
               throw new OpenEngineException(oenContext);
            }
         }).when(step).handle(argThat(new IsSameEventClass()));
      }

      final EventCompletionListener listener = mock(EventCompletionListener.class);
      submittedException.addEventCompletionListener(listener);

      stepManager.submitEvent(submittedException);

      verify(step1, times(3)).handle(argThat(new IsSameEventClass()));
      verify(step2, times(1)).handle(argThat(new IsSameEventClass()));
      verify(step3, times(2)).handle(argThat(new IsSameEventClass()));
      verify(listener).notifyEventCompletion(submittedException);
   }

   /**
    * Submit exception that is subscribed to steps at different severity levels and process it
    * through all of its severity levels. The same exception is rethrown by each step.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitExceptionWithProgressingSeverityAndMultipleTriesRethrowSameException() throws InterruptedException,
         OpenEngineException
   {
      final NullStep step1 = createTestStep(new NullStep());
      final NullStep step2 = createTestStep(new NullStep());
      final NullStep step3 = createTestStep(new NullStep());

      final OpenEngineException exception1 = new OpenEngineException(oenContext);
      exception1.setSeverityLevel(0);
      exception1.setTryCount(3);
      final OpenEngineException exception2 = new OpenEngineException(oenContext);
      exception2.setSeverityLevel(1);
      exception2.setTryCount(1);
      final OpenEngineException exception3 = new OpenEngineException(oenContext);
      exception3.setSeverityLevel(2);
      exception3.setTryCount(2);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, exception1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, exception2));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, exception3));

      final OpenEngineException submittedException = new OpenEngineException(oenContext);

      class IsSameEventClass extends ArgumentMatcher<OpenEngineException>
      {
         public boolean matches(Object event)
         {
            return ((OpenEngineException) event).getClass().equals(submittedException.getClass());
         }
      }

      OpenEngineException thrownException = new OpenEngineException(oenContext);

      // All three steps will rethrow the same exception.
      for (Step step : Arrays.asList(new Step[] { step1, step2, step3 }))
      {
         doThrow(thrownException).when(step).handle(argThat(new IsSameEventClass()));
      }

      final EventCompletionListener listener = mock(EventCompletionListener.class);
      submittedException.addEventCompletionListener(listener);

      stepManager.submitEvent(submittedException);

      verify(step1, times(3)).handle(argThat(new IsSameEventClass()));
      verify(step2, times(1)).handle(argThat(new IsSameEventClass()));
      verify(step3, times(2)).handle(argThat(new IsSameEventClass()));
      verify(listener).notifyEventCompletion(submittedException);
   }

   /**
    * Submit exception that is subscribed to steps at different severity levels and process it
    * through all of its severity level. The steps to be executed are subscribed to the event's
    * parent class. A new exception instance is thrown by each step every time.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitExceptionWithProgressingSeverityAndMultipleTriesUsingParentSubscription() throws InterruptedException,
         OpenEngineException
   {
      final NullStep step1 = createTestStep(new NullStep());
      final NullStep step2 = createTestStep(new NullStep());
      final NullStep step3 = createTestStep(new NullStep());

      final OpenEngineException exception1 = new OpenEngineException(oenContext);
      exception1.setSeverityLevel(0);
      exception1.setTryCount(3);
      final OpenEngineException exception2 = new OpenEngineException(oenContext);
      exception2.setSeverityLevel(1);
      exception2.setTryCount(1);
      final OpenEngineException exception3 = new OpenEngineException(oenContext);
      exception3.setSeverityLevel(2);
      exception3.setTryCount(2);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, exception1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, exception2));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, exception3));

      @SuppressWarnings("serial")
      class ChildException extends OpenEngineException
      {
         public ChildException(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      final OpenEngineException submittedException = new ChildException(oenContext);

      class IsSameEventClass extends ArgumentMatcher<OpenEngineException>
      {
         public boolean matches(Object event)
         {
            return ((OpenEngineException) event).getClass().equals(submittedException.getClass());
         }
      }

      // All three steps will throw a new exception every time.
      for (Step step : Arrays.asList(new Step[] { step1, step2, step3 }))
      {
         doAnswer(new Answer<Object>()
         {
            public Object answer(InvocationOnMock invocation) throws Throwable
            {
               throw new ChildException(oenContext);
            }
         }).when(step).handle(argThat(new IsSameEventClass()));
      }

      final EventCompletionListener listener = mock(EventCompletionListener.class);
      submittedException.addEventCompletionListener(listener);

      stepManager.submitEvent(submittedException);

      verify(step1, times(3)).handle(argThat(new IsSameEventClass()));
      verify(step2, times(1)).handle(argThat(new IsSameEventClass()));
      verify(step3, times(2)).handle(argThat(new IsSameEventClass()));
      verify(listener).notifyEventCompletion(submittedException);
   }

   /**
    * Submit exception that is subscribed to steps at different severity levels and process it
    * through all of its severity level. The steps to be executed are subscribed to the event's
    * parent class. The same exception is rethrown by each step.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitExceptionWithProgressingSeverityAndMultipleTriesUsingParentSubscriptionRethrowSameException()
         throws InterruptedException, OpenEngineException
   {
      final NullStep step1 = createTestStep(new NullStep());
      final NullStep step2 = createTestStep(new NullStep());
      final NullStep step3 = createTestStep(new NullStep());

      final OpenEngineException exception1 = new OpenEngineException(oenContext);
      exception1.setSeverityLevel(0);
      exception1.setTryCount(3);
      final OpenEngineException exception2 = new OpenEngineException(oenContext);
      exception2.setSeverityLevel(1);
      exception2.setTryCount(1);
      final OpenEngineException exception3 = new OpenEngineException(oenContext);
      exception3.setSeverityLevel(2);
      exception3.setTryCount(2);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, exception1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, exception2));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, exception3));

      @SuppressWarnings("serial")
      class ChildException extends OpenEngineException
      {
         public ChildException(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      final OpenEngineException submittedException = new ChildException(oenContext);

      class IsSameEventClass extends ArgumentMatcher<OpenEngineException>
      {
         public boolean matches(Object event)
         {
            return ((OpenEngineException) event).getClass().equals(submittedException.getClass());
         }
      }

      OpenEngineException thrownException = new ChildException(oenContext);

      // All three steps will rethrow the same exception.
      for (Step step : Arrays.asList(new Step[] { step1, step2, step3 }))
      {
         doThrow(thrownException).when(step).handle(argThat(new IsSameEventClass()));
      }

      final EventCompletionListener listener = mock(EventCompletionListener.class);
      submittedException.addEventCompletionListener(listener);

      stepManager.submitEvent(submittedException);

      verify(step1, times(3)).handle(argThat(new IsSameEventClass()));
      verify(step2, times(1)).handle(argThat(new IsSameEventClass()));
      verify(step3, times(2)).handle(argThat(new IsSameEventClass()));
      verify(listener).notifyEventCompletion(submittedException);
   }

   /**
    * Submit exception that is subscribed to steps at different severity levels and process it
    * through all of its severity levels with other events and steps in the flow. Exception event A
    * is submitted and is handled by Step 1. Step 1 throws exception event A 3 times and progresses
    * event A through its maximum try count of 3 in severity 0. On the third attempt, Event B is
    * submitted and handled by Step 2. Step 2 throws exception event C, which is handled by Step 3.
    * Step 3 submits event B, which is handled again by Step 2, throwing exception event C again and
    * progressing the event through its maximum try count of 3 in severity 0 (as a result, Step 2
    * will be executed 4 times: once via Step 1, and 3 more times via Step 3). When exception event
    * 3 is thrown the fourth time it is processed in severity 1 and handled by Step 4. Step 4 throws
    * exception event A, which will be in severity 1 now because of having exceeded its try count
    * earlier in the same chain of events. Step 5 will handle the event once.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitExceptionWithProgressingSeverityAndMultipleTriesWithIntermediateEventsAndSteps()
         throws InterruptedException, OpenEngineException
   {
      @SuppressWarnings("serial")
      class OpenEngineEventA extends OpenEngineException
      {
         public OpenEngineEventA(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      class OpenEngineEventB extends BaseOpenEngineEvent
      {
         public OpenEngineEventB(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      @SuppressWarnings("serial")
      class OpenEngineEventC extends OpenEngineException
      {
         public OpenEngineEventC(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      @HandledEventTypes(OpenEngineEventA.class)
      class Step1 extends NullStep
      {
         int attempt;

         protected void handleEvent(OpenEngineException event) throws OpenEngineException, InterruptedException
         {
            if (++attempt == 3)
            {
               stepManager.submitEvent(new OpenEngineEventB(event.getOenContext()));
               return;
            }

            throw new OpenEngineEventA(event.getOenContext());
         }
      }

      @HandledEventTypes(OpenEngineEventB.class)
      class Step2 extends NullStep
      {
         protected void handleEvent(OpenEngineEvent event) throws OpenEngineException
         {
            throw new OpenEngineEventC(event.getOenContext());
         }
      }

      @HandledEventTypes(OpenEngineEventC.class)
      class Step3 extends NullStep
      {
         protected void handleEvent(OpenEngineException event) throws OpenEngineException, InterruptedException
         {
            stepManager.submitEvent(new OpenEngineEventB(event.getOenContext()));
         }
      }

      @HandledEventTypes(OpenEngineEventC.class)
      class Step4 extends NullStep
      {
         protected void handleEvent(OpenEngineException event) throws OpenEngineException
         {
            throw new OpenEngineEventA(event.getOenContext());
         }
      }

      final NullStep step1 = createTestStep(new Step1());
      final NullStep step2 = createTestStep(new Step2());
      final NullStep step3 = createTestStep(new Step3());
      final NullStep step4 = createTestStep(new Step4());
      final NullStep step5 = createTestStep(new NullStep());

      final OpenEngineException eventA1 = new OpenEngineEventA(oenContext);
      eventA1.setSeverityLevel(0);
      eventA1.setTryCount(3);
      final OpenEngineException eventA2 = new OpenEngineEventA(oenContext);
      eventA2.setSeverityLevel(1);
      eventA2.setTryCount(1);

      final OpenEngineEvent eventB = new OpenEngineEventB(oenContext);

      final OpenEngineException eventC1 = new OpenEngineEventC(oenContext);
      eventC1.setSeverityLevel(0);
      eventC1.setTryCount(3);
      final OpenEngineException eventC2 = new OpenEngineEventC(oenContext);
      eventC2.setSeverityLevel(1);
      eventC2.setTryCount(1);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, eventA1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, eventB));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, eventC1));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step4, eventC2));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step5, eventA2));

      final OpenEngineEvent submittedEvent = new OpenEngineEventA(oenContext);

      final EventCompletionListener listener = mock(EventCompletionListener.class);
      submittedEvent.addEventCompletionListener(listener);

      stepManager.submitEvent(submittedEvent);

      verify(step1, times(3)).handle(argThat(new IsSameEventClass(new OpenEngineEventA(oenContext)))); // FIXME
                                                                                                       // 3
                                                                                                       // or
                                                                                                       // 4?
      verify(step2, times(4)).handle(argThat(new IsSameEventClass(new OpenEngineEventB(oenContext))));
      verify(step3, times(3)).handle(argThat(new IsSameEventClass(new OpenEngineEventC(oenContext))));
      verify(step4, times(1)).handle(argThat(new IsSameEventClass(new OpenEngineEventC(oenContext))));
      verify(step5, times(1)).handle(argThat(new IsSameEventClass(new OpenEngineEventA(oenContext))));

      verify(listener).notifyEventCompletion(submittedEvent);
   }

   /**
    * Submit an event handled by a step that emits multiple exceptions, all handled at severity
    * level 1.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   public void testSubmitEventWithStepSubscriptionEmitsMultipleExceptions() throws InterruptedException, OpenEngineException
   {
      class OpenEngineEventA extends BaseOpenEngineEvent
      {
         public OpenEngineEventA(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      @SuppressWarnings("serial")
      class OpenEngineEventB extends OpenEngineException
      {
         public OpenEngineEventB(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      @HandledEventTypes(OpenEngineEventA.class)
      class Step1 extends NullStep
      {
         protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
         {
            for (int i = 0; i < 3; i++)
            {
               stepManager.submitEvent(new OpenEngineEventB(event.getOenContext()));
            }
         }
      }

      final NullStep step1 = createTestStep(new Step1());
      final NullStep step2 = createTestStep(new NullStep());

      final OpenEngineEvent eventA = new OpenEngineEventA(oenContext);
      final OpenEngineException eventB = new OpenEngineEventB(oenContext);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, eventA));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, eventB));

      final EventCompletionListener listener = mock(EventCompletionListener.class);
      eventA.addEventCompletionListener(listener);

      stepManager.submitEvent(eventA);

      verify(step1, times(1)).handle(argThat(new IsSameEventClass(new OpenEngineEventA(oenContext))));
      verify(step2, times(3)).handle(argThat(new IsSameEventClass(new OpenEngineEventB(oenContext))));

      verify(listener).notifyEventCompletion(eventA);
   }

   /**
    * Submit an event handled by a step that emits multiple events which in turn emits multiple
    * exceptions, all handled at severity level 1.
    * 
    * @throws InterruptedException
    * @throws OpenEngineException
    */
   @Test
   @Ignore
   public void testSubmitEventWithStepSubscriptionEmitsMultipleEventsWithStepSubscriptionsEmitsMultipleExceptions()
         throws InterruptedException, OpenEngineException
   {
      class OpenEngineEventA extends BaseOpenEngineEvent
      {
         public OpenEngineEventA(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      class OpenEngineEventB extends BaseOpenEngineEvent
      {
         public OpenEngineEventB(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      @SuppressWarnings("serial")
      class OpenEngineEventC extends OpenEngineException
      {
         public OpenEngineEventC(OenContext oenContext)
         {
            super(oenContext);
         }
      }

      @HandledEventTypes(OpenEngineEventA.class)
      class Step1 extends NullStep
      {
         protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
         {
            for (int i = 0; i < 3; i++)
            {
               stepManager.submitEvent(new OpenEngineEventB(event.getOenContext()));
            }
         }
      }

      @HandledEventTypes(OpenEngineEventB.class)
      class Step2 extends NullStep
      {
         protected void handleEvent(OpenEngineEvent event) throws OpenEngineException, InterruptedException
         {
            for (int i = 0; i < 3; i++)
            {
               stepManager.submitEvent(new OpenEngineEventC(event.getOenContext()));
            }
         }
      }

      final NullStep step1 = createTestStep(new Step1());
      final NullStep step2 = createTestStep(new Step2());
      final NullStep step3 = createTestStep(new NullStep());

      final OpenEngineEvent eventA = new OpenEngineEventA(oenContext);
      final OpenEngineEvent eventB = new OpenEngineEventB(oenContext);
      final OpenEngineEvent eventC = new OpenEngineEventC(oenContext);

      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step1, eventA));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step2, eventB));
      subscriptionRegistry.subscribe(new EventSubscriptionFacet<Step, OpenEngineEvent>(step3, eventC));

      final EventCompletionListener listener = mock(EventCompletionListener.class);
      eventA.addEventCompletionListener(listener);

      stepManager.submitEvent(eventA);

      verify(step1, times(1)).handle(argThat(new IsSameEventClass(new OpenEngineEventA(oenContext))));
      verify(step2, times(3)).handle(argThat(new IsSameEventClass(new OpenEngineEventB(oenContext))));
      // FIXME verify(step3, times(9)).handle(argThat(new IsSameEventClass(new OpenEngineEventC(oenContext))));

      verify(listener).notifyEventCompletion(eventA);
   }

   static class IsSameEventClass extends ArgumentMatcher<OpenEngineEvent>
   {
      OpenEngineEvent event;

      IsSameEventClass(OpenEngineEvent event)
      {
         this.event = event;
      }

      public boolean matches(Object event)
      {
         return ((OpenEngineEvent) event).getClass().equals(this.event.getClass());
      }
   }

   @Autowired
   public void setStepManager(StepManager stepManager)
   {
      this.stepManager = stepManager;
   }

   @Autowired
   public void setOenContext(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }
}
