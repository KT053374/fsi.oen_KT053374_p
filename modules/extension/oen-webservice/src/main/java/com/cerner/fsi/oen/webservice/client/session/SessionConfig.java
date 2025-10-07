package com.cerner.fsi.oen.webservice.client.session;

public class SessionConfig<S extends SessionData<?>>
{
   private boolean sessionEnabled;

   private S defaultSessionData;

   public SessionConfig()
   {
   }

   public SessionConfig(S defaultSessionData)
   {
      this.defaultSessionData = defaultSessionData;
   }

   public boolean isSessionEnabled()
   {
      return sessionEnabled;
   }

   public void setSessionEnabled(boolean sessionEnabled)
   {
      this.sessionEnabled = sessionEnabled;
   }

   public S getDefaultSessionData()
   {
      return defaultSessionData;
   }

   public void setDefaultSessionData(S defaultSessionData)
   {
      this.defaultSessionData = defaultSessionData;
   }
}
