package com.cerner.fsi.oen.plugin.connection.http.server;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class HttpServerConnectionURIAssembler extends ConnectionURIAssembler<HttpServerConnectionAdapterDescriptor>
{
   public HttpServerConnectionURIAssembler(HttpServerConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      String scheme = descriptor.isSslEnabled() ? "https" : "http";

      return new URI(scheme, null, descriptor.getHost(), descriptor.getPort(), descriptor.getServletPath(), null, null);
   }

}
