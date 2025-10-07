package com.cerner.fsi.oen.model.connection.test;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class StringListTestConnectionURIAssembler extends ConnectionURIAssembler<StringListTestConnectionAdapterDescriptor>
{
   public StringListTestConnectionURIAssembler(StringListTestConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   protected Class<StringListTestConnectionProperties> getConnectionPropertiesClass()
   {
      return StringListTestConnectionProperties.class;
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      return new URI("stringlist://test");
   }
}
