package com.cerner.fsi.oen.model.connection;

import java.net.URI;
import java.net.URISyntaxException;

public abstract class ConnectionURIAssembler<D extends ConnectionAdapterDescriptor>
{
   protected final D descriptor;

   public ConnectionURIAssembler(D descriptor)
   {
      this.descriptor = descriptor;
   }

   public abstract URI assembleConnectionURI() throws URISyntaxException;
}
