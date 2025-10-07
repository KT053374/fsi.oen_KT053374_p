package com.cerner.fsi.oen.plugin.connection.socket;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class ServerSocketConnectionURIAssembler extends ConnectionURIAssembler<ServerSocketConnectionAdapterDescriptor>
{
   private static final String scheme = "tcp";

   public ServerSocketConnectionURIAssembler(ServerSocketConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      return new URI(scheme, null, descriptor.getLocalHostName(), descriptor.getLocalPort(), null, null, null);
   }
}