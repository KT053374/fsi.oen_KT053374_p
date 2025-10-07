package com.cerner.fsi.oen.plugin.connection.comchannel.listener;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

public class ComChannelListenerConnectionURIAssembler extends ConnectionURIAssembler <ComChannelListenerConnectionAdapterDescriptor>
{
   private static final String scheme = "comchannel";
   private static final Pattern ILLEGAL_CHARACTERS = Pattern.compile("[^a-zA-Z0-9-_]");
   public ComChannelListenerConnectionURIAssembler(ComChannelListenerConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      String uriString = descriptor.getListenerAlias();

      if (uriString != null && ILLEGAL_CHARACTERS.matcher(uriString).find())
      {
         throw new IllegalArgumentException("Comchannel Contains illegal URI character that violates RFC 2396 specification. "
               + "Only '-','_' or alphanumeric characters are allowed");
      }

      return new URI(scheme + "://" + uriString);
   }
}
