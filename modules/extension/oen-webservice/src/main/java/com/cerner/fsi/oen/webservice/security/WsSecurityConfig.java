package com.cerner.fsi.oen.webservice.security;

public class WsSecurityConfig extends WsSecurityOptions
{
   /**
    * Whether or not to enable WS-Security. When disabled, all configurations defined by {@link WsSecurityConfig} are ignored.
    */
   private boolean wsSecurityEnabled;

   /**
    * Configurations for signature certificate management.
    */
   private CryptoConfig signatureCryptoConfig;

   public boolean isWsSecurityEnabled()
   {
      return wsSecurityEnabled;
   }

   public void setWsSecurityEnabled(boolean wsSecurityEnabled)
   {
      this.wsSecurityEnabled = wsSecurityEnabled;
   }

   public CryptoConfig getSignatureCryptoConfig()
   {
      return signatureCryptoConfig;
   }

   public void setSignatureCryptoConfig(CryptoConfig cryptoConfig)
   {
      this.signatureCryptoConfig = cryptoConfig;
   }
}
