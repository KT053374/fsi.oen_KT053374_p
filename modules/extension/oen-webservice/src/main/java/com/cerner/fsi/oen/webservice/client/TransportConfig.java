package com.cerner.fsi.oen.webservice.client;

import com.cerner.fsi.oen.webservice.client.session.SessionConfig;

public interface TransportConfig
{
   String getScheme();

   SessionConfig getSessionConfig();

   RequestParameters createRequestParameters();

   RequestParameters getDefaultRequestParameters();
}
