package com.cerner.fsi.oen.webservice.client;

import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.webservice.client.session.SessionData;
import com.cerner.fsi.oen.webservice.client.session.SessionData.SessionDataEntry;

public class WebserviceClientResponse
{
   private final Object object;

   private final Map<String, Object> responseContext;

   private final Exception fault;

   private final SessionData<?> sessionData;

   WebserviceClientResponse(Object object, Map<String, Object> responseContext, SessionData<?> sessionData, Exception fault)
   {
      this.object = object;
      this.responseContext = responseContext;
      this.sessionData = sessionData != null ? sessionData : new EmptySessionData();
      this.fault = fault;
   }

   public Object getObject()
   {
      return object;
   }

   public Map<String, Object> getResponseContext()
   {
      return responseContext;
   }

   public SessionData<?> getSessionData()
   {
      return sessionData;
   }

   public Exception getFault()
   {
      return fault;
   }

   private static class EmptySessionData extends SessionData<SessionDataEntry>
   {
      public EmptySessionData()
      {
         super(new HashMap<String, SessionDataEntry>(0));
      }
   }
}
