package com.cerner.fsi.oen.webservice.client.http.auth;

public class HttpLicenseAuthPolicy implements HttpAuthPolicy
{
   private String licenseKey;

   @Override
   public String getType()
   {
      return "License";
   }

   @Override
   public String getAuth()
   {
      return licenseKey;
   }

   public String getLicenseKey()
   {
      return licenseKey;
   }

   public void setLicenseKey(String licenseKey)
   {
      this.licenseKey = licenseKey;
   }

}
