package com.cerner.fsi.oen.security.ssl;

import java.util.List;

public interface SslOptions
{
   String DEFAULT_SSL_PROTOCOL = "TLSv1.2";

   boolean DEFAULT_USE_KEYSTORE_AS_TRUSTSTORE = true;

   boolean isSslEnabled();

   String getSslProtocol();

   String getKeystore();

   String getKeystorePassword();

   String getKeyPassword();

   String getTruststore();

   String getTrustPassword();

   boolean isLoadCaCerts();

   List<String> getIncludeCypherFilters();

   List<String> getExcludeCypherFilters();
}
