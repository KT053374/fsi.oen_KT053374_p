package com.cerner.fsi.oen.webservice.client.impl.cxf;

import java.util.HashMap;
import java.util.Map;

import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.apache.cxf.transport.Conduit;
import org.apache.cxf.transport.http.Cookie;
import org.apache.cxf.transport.http.HTTPConduit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.webservice.client.http.HttpSessionData;
import com.cerner.fsi.oen.webservice.client.session.SessionData;

public class CxfSessionInInterceptor extends AbstractPhaseInterceptor<Message>
{
   private static Logger log = LoggerFactory.getLogger(CxfSessionInInterceptor.class);

   private final String sessionDataProperty;

   public CxfSessionInInterceptor(String sessionDataProperty)
   {
      super(Phase.POST_INVOKE);

      this.sessionDataProperty = sessionDataProperty;
   }

   public void handleMessage(final Message message) throws Fault
   {
      Conduit conduit = message.getExchange().getConduit(message);

      SessionData<?> sessionData;

      if (conduit instanceof HTTPConduit)
      {
         Map<String, HttpSessionData.Cookie> entries = new HashMap<String, HttpSessionData.Cookie>();

         for (Cookie cookie : ((HTTPConduit) conduit).getCookies().values())
         {
            HttpSessionData.Cookie sessionDataEntry = new HttpSessionData.Cookie();
            sessionDataEntry.setName(cookie.getName());
            sessionDataEntry.setValue(cookie.getValue());
            sessionDataEntry.setPath(cookie.getPath());
            sessionDataEntry.setMaxAge(cookie.getMaxAge());

            entries.put(cookie.getName(), sessionDataEntry);
         }

         sessionData = new HttpSessionData(entries);
      }
      else
      {
         sessionData = null;
      }

      message.put(sessionDataProperty, sessionData);
   }
}
