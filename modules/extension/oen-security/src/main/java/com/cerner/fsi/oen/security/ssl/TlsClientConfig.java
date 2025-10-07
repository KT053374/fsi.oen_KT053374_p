package com.cerner.fsi.oen.security.ssl;

public interface TlsClientConfig extends SslOptions
{
   boolean DEFAULT_VERIFY_HOST = true;

   boolean isVerifyHost();
}