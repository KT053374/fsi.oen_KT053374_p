package com.cerner.fsi.oen.plugin.step.xml.soap;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;


import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.plugin.connection.webservice.SoapFaultReadException;

public class MapSoapFaultToHeadersStep_HandleSoapFaultReadException_Test
{
   MapSoapFaultToHeadersStep mapSoapFaultToHeadersStep;
   SoapFaultReadException cause;
   MessageHeaders messageHeaders;

   @Before
   public void before()
   {
      mapSoapFaultToHeadersStep = spy(new MapSoapFaultToHeadersStep());
      cause = spy(new SoapFaultReadException(mock(OenContext.class)));
      messageHeaders = spy(new MessageHeaders());
   }

   @SuppressWarnings("rawtypes")
   @Test
   public void testCodeSubCodeAndReasonAreSetOntoMessageHeaders() throws Exception
   {
      when(cause.getCode()).thenReturn("theCode");
      when(cause.getSubCode()).thenReturn("theSubCode");
      when(cause.getNode()).thenReturn("theNode");
      when(cause.getRole()).thenReturn("theRole");
      when(cause.getReason()).thenReturn("theReason");
      List<String> details = new ArrayList<String>();
      details.add("theDetail");
      when(cause.getDetails()).thenReturn(details);
      
      when(mapSoapFaultToHeadersStep.isExchange()).thenReturn(true);
      when(mapSoapFaultToHeadersStep.getFaultCodeHeader()).thenReturn("faultCodeHeader");
      when(mapSoapFaultToHeadersStep.getFaultSubCodeHeader()).thenReturn("faultSubCodeHeader");
      when(mapSoapFaultToHeadersStep.getFaultNodeHeader()).thenReturn("faultNodeHeader");
      when(mapSoapFaultToHeadersStep.getFaultRoleHeader()).thenReturn("faultRoleHeader");
      when(mapSoapFaultToHeadersStep.getFaultReasonHeader()).thenReturn("faultReasonHeader");
      when(mapSoapFaultToHeadersStep.getFaultDetailHeader()).thenReturn("faultDetailHeader");
      mapSoapFaultToHeadersStep.handleSoapFaultReadException(cause, messageHeaders);
      
      Mockito.verify(messageHeaders, times(6)).set(anyString(), any());      
      assertEquals("theCode", messageHeaders.get("faultCodeHeader"));
      assertEquals("theSubCode", messageHeaders.get("faultSubCodeHeader"));
      assertEquals("theNode", messageHeaders.get("faultNodeHeader"));
      assertEquals("theRole", messageHeaders.get("faultRoleHeader"));
      assertEquals("theReason", messageHeaders.get("faultReasonHeader"));
      assertEquals("theDetail", ((List)messageHeaders.get("faultDetailHeader")).get(0));
   }

   @Test
   public void testExceptionParamsAreNullThenNoHeadersAreSet() throws Exception
   {
      when(cause.getCode()).thenReturn(null);
      when(cause.getSubCode()).thenReturn(null);
      when(cause.getReason()).thenReturn(null);
      when(mapSoapFaultToHeadersStep.isExchange()).thenReturn(true);
      mapSoapFaultToHeadersStep.handleSoapFaultReadException(cause, messageHeaders);
      Mockito.verify(messageHeaders, times(0)).set(anyString(), any());
   }
}