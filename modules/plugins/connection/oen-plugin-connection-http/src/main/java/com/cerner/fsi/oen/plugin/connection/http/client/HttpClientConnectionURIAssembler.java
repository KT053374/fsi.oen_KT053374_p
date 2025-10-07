package com.cerner.fsi.oen.plugin.connection.http.client;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class HttpClientConnectionURIAssembler extends ConnectionURIAssembler<HttpClientConnectionAdapterDescriptor>
{
   public HttpClientConnectionURIAssembler(HttpClientConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      String scheme = descriptor.isSslEnabled() ? "https" : "http";

      URI uri = new URI(descriptor.getRequestUri());

      return new URI(scheme, null, uri.getHost(), uri.getPort(), uri.getPath(), null, null);
   }
}
