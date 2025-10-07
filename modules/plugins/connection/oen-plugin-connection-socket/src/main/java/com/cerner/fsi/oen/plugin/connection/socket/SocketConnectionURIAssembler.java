package com.cerner.fsi.oen.plugin.connection.socket;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class SocketConnectionURIAssembler extends ConnectionURIAssembler<SocketConnectionAdapterDescriptor>
{
   private static final String scheme = "tcp";

   public SocketConnectionURIAssembler(SocketConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      return new URI(scheme, null, descriptor.getRemoteHostName(), descriptor.getRemotePort(), null, null, null);
   }

}
