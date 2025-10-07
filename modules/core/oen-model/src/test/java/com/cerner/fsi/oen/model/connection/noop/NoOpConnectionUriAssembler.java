package com.cerner.fsi.oen.model.connection.noop;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class NoOpConnectionUriAssembler extends ConnectionURIAssembler<NoOpConnectionAdapterDescriptor>
{

   public NoOpConnectionUriAssembler(NoOpConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      return new URI("noop");
   }

}
