package com.cerner.fsi.oen.http.client;

import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.state.Initializable;

public interface HttpClient extends Initializable, Disposable
{
   void init() throws HttpClientInitException;

   HttpClientRequest createRequest();

   HttpClientConfig getConfig();

   void dispose();
}
