package com.cerner.fsi.oen.webservice.client.http.auth;

public class HttpBasicAuthPolicy implements HttpAuthPolicy
{
   private String username;

   private String password;

   @Override
   public String getType()
   {
      return "Basic";
   }

   @Override
   public String getAuth()
   {
      return username + ":" + password;
   }

   public String getUsername()
   {
      return username;
   }

   public void setUsername(String username)
   {
      this.username = username;
   }

   public String getPassword()
   {
      return password;
   }

   public void setPassword(String password)
   {
      this.password = password;
   }

}
