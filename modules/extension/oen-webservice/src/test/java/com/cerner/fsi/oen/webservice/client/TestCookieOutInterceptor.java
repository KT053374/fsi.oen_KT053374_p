package com.cerner.fsi.oen.webservice.client;

import java.util.LinkedList;
import java.util.List;

import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.apache.cxf.transport.http.Headers;

public class TestCookieOutInterceptor extends AbstractPhaseInterceptor<Message>
{
   private static final List<String> cookieList = new LinkedList<String>();

   public TestCookieOutInterceptor()
   {
      super(Phase.SETUP);
   }

   @Override
   public void handleMessage(Message message) throws Fault
   {
      new Headers(message).headerMap().put("Set-Cookie", cookieList);
   }

   public static List<String> getCookieList()
   {
      return cookieList;
   }

}
