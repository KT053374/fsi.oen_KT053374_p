package com.cerner.fsi.oen.plugin.step.core.exception;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageExchange;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

/**
 * Generated test case.
 * 
 * @author junit_generate
 */
@Ignore
public class MapExceptionToHeadersStep_HandleEvent_Test
{
   class TestMessageLevelEvent extends Throwable implements MessageLevelEvent
   {

      public TestMessageLevelEvent()
      {
         super();
      }

      public TestMessageLevelEvent(String message, Throwable cause)
      {
         super(message, cause);
      }

      public TestMessageLevelEvent(String message)
      {
         super(message);
      }

      public TestMessageLevelEvent(Throwable cause)
      {
         super(cause);
      }

      @Override
      public Conversation getConversation()
      {
         return null;
      }

      @Override
      public Boolean getAcknowledgable()
      {
         return null;
      }

      @Override
      public void setAcknowledgable(Boolean acknowledgable)
      {

      }

      @Override
      public Boolean getMultiSession()
      {
         return null;
      }

      @Override
      public void setMultiSession(Boolean multiSession)
      {

      }

      @Override
      public String getConnectionType()
      {
         return null;
      }

      @Override
      public void setConnectionType(String connectionType)
      {

      }

      @Override
      public String getApplicationProtocolName()
      {
         return null;
      }

      @Override
      public void setApplicationProtocolName(String applicationProtocolName)
      {

      }

      @Override
      public String[] getApplicationProtocolVersion()
      {
         return null;
      }

      @Override
      public void setApplicationProtocolVersion(String[] applicationProtocolVersion)
      {

      }

      @Override
      public boolean isCompleted()
      {
         return false;
      }

      @Override
      public void complete()
      {

      }

      @Override
      public void addEventCompletionListener(EventCompletionListener eventCompletionListener)
      {

      }

      @Override
      public void removeEventCompletionListener(EventCompletionListener eventCompletionListener)
      {

      }

      @Override
      public Nameable getLevelObject()
      {
         return null;
      }

      @Override
      public SubscriptionKey getSubscriptionKey()
      {
         return null;
      }

      @Override
      public boolean compareSubscriptionProperties(SubscribableEvent event)
      {
         return false;
      }

      @Override
      public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
      {
         return null;
      }

      @Override
      public String getName()
      {
         return null;
      }

      @Override
      public OenContext getOenContext()
      {
         return null;
      }

      @Override
      public Set<String> getDirtyProperties(MappingRule... mappingRules)
      {
         return null;
      }

      @Override
      public Endpoint getEndpoint()
      {
         return null;
      }

      @Override
      public Connection<?> getConnection()
      {
         return null;
      }

      @Override
      public MessageContext getMessageContext()
      {
         return null;
      }
   }

   MapExceptionToHeadersStep mapExceptionToHeadersStep;
   MessageHeaders messageHeaders;

   @Before
   public void before()
   {
      mapExceptionToHeadersStep = spy(new MapExceptionToHeadersStep());
      messageHeaders = spy(new MessageHeaders());
   }
   @After
   public void after()
   {
      mapExceptionToHeadersStep = null;
      messageHeaders = null;
   }

   @Test(expected = IllegalArgumentException.class)
   public void testThrowsExceptionWhenEventIsNotThrowable() throws Exception
   {
      MessageLevelEvent event = mock(MessageLevelEvent.class);
      mapExceptionToHeadersStep.handleEvent(event);
   }

   @Test
   public void testWhenExchangePropSet_ThenHeadersShouldBePulledFromMessageContextObject() throws Exception
   {
      when(mapExceptionToHeadersStep.getExceptionDescriptionHeader()).thenReturn("exceptionDescriptionHeader");
      MessageLevelEvent event = spy(new TestMessageLevelEvent(new Throwable("Test throwable message")));
      MessageContext messageContext = mock(MessageContext.class);
      doReturn(messageContext).when(event).getMessageContext();
      when(messageContext.getMessageHeaders()).thenReturn(messageHeaders);
      doReturn(false).when(mapExceptionToHeadersStep).isExchange();
      mapExceptionToHeadersStep.handleEvent(event);
      
      verify(mapExceptionToHeadersStep, times(1)).handleThrowable(any(Throwable.class), eq(messageHeaders));
      assertEquals("Test throwable message", messageHeaders.get("exceptionDescriptionHeader"));
   }

   @Test
   public void testWhenExchangePropSet_ThenHeadersShouldBePulledFromExchangeObject() throws Exception
   {
      when(mapExceptionToHeadersStep.getExceptionDescriptionHeader()).thenReturn("exceptionDescriptionHeader");
      MessageLevelEvent event = spy(new TestMessageLevelEvent(new Throwable()));
      MessageContext messageContext = mock(MessageContext.class);
      doReturn(messageContext).when(event).getMessageContext();
      MessageExchange messageExchange = mock(MessageExchange.class);
      when(messageContext.getMessageExchange()).thenReturn(messageExchange);
      when(messageExchange.getMessageHeaders()).thenReturn(messageHeaders);
      doReturn(true).when(mapExceptionToHeadersStep).isExchange();
      mapExceptionToHeadersStep.handleEvent(event);
      
      verify(mapExceptionToHeadersStep, times(1)).handleThrowable(any(Throwable.class), eq(messageHeaders));
      assertEquals("java.lang.Throwable", messageHeaders.get("exceptionDescriptionHeader"));
   }
   
   @Test
   public void testWhenExchangePropSet_NullThrowable() throws Exception
   {
      when(mapExceptionToHeadersStep.getExceptionDescriptionHeader()).thenReturn("exceptionDescriptionHeader");
      MessageLevelEvent event = spy(new TestMessageLevelEvent());
      MessageContext messageContext = mock(MessageContext.class);
      doReturn(messageContext).when(event).getMessageContext();
      MessageExchange messageExchange = mock(MessageExchange.class);
      when(messageContext.getMessageExchange()).thenReturn(messageExchange);
      when(messageExchange.getMessageHeaders()).thenReturn(messageHeaders);
      doReturn(true).when(mapExceptionToHeadersStep).isExchange();
      mapExceptionToHeadersStep.handleEvent(event);
      
      verify(mapExceptionToHeadersStep, times(1)).handleThrowable(any(Throwable.class), eq(messageHeaders));
      assertEquals("java.lang.Throwable", messageHeaders.get("exceptionDescriptionHeader"));
   }
   
}
