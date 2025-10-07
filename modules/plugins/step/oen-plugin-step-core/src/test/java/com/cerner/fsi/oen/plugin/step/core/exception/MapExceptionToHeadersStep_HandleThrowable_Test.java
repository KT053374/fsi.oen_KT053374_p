package com.cerner.fsi.oen.plugin.step.core.exception;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mockito;

import com.cerner.fsi.oen.model.message.MessageHeaders;

/**
 * @author [System Integration]
 */
@Ignore
public class MapExceptionToHeadersStep_HandleThrowable_Test
{
   MapExceptionToHeadersStep mapSoapFaultToHeadersStep;
   Exception cause;
   MessageHeaders messageHeaders;

   @Before
   public void before()
   {
      mapSoapFaultToHeadersStep = spy(new MapExceptionToHeadersStep());
      cause = spy(new Exception());
      messageHeaders = spy(new MessageHeaders());
   }

   @Test
   public void testExceptionReasonIsSetOntoMessageHeaders() throws Exception
   {
      when(cause.getMessage()).thenReturn("booga");
      when(mapSoapFaultToHeadersStep.isExchange()).thenReturn(true);
      mapSoapFaultToHeadersStep.handleThrowable(cause, messageHeaders);
      Mockito.verify(messageHeaders, times(1)).set(anyString(), any());
   }

   @Test
   public void testIfNoExceptionMessageThenClassTypeIsSetOnHeader() throws Exception
   {
      when(cause.getMessage()).thenReturn(null);
      when(mapSoapFaultToHeadersStep.isExchange()).thenReturn(true);
      mapSoapFaultToHeadersStep.handleThrowable(cause, messageHeaders);
      Mockito.verify(messageHeaders, times(1)).set(anyString(), eq(cause.getClass().getName()));
   }
}