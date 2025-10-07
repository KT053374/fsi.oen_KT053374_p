package com.cerner.fsi.oen.plugin.connection.comchannel;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ComChannelContributorConnectionAdapterDescriptor;
import com.cerner.fsi.oen.plugin.connection.comchannel.contributor.ComChannelContributorConnectionProperties;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

public class ComChannelConnectionURIAssembler extends ConnectionURIAssembler<ComChannelContributorConnectionAdapterDescriptor>
{
   private static final String scheme = "comchannel";
   private static final Pattern ILLEGAL_CHARACTERS = Pattern.compile("[^a-zA-Z0-9-_]");

   public ComChannelConnectionURIAssembler(ComChannelContributorConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   protected Class<ComChannelContributorConnectionProperties> getConnectionPropertiesClass()
   {
      return ComChannelContributorConnectionProperties.class;
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      String uriComponent = descriptor.getChannelName();
      if (uriComponent != null && ILLEGAL_CHARACTERS.matcher(uriComponent).find())
      {
         throw new IllegalArgumentException("Comchannel Contains illegal URI character that violates RFC 2396 specification. "
               + "Only '-','_' or alphanumeric characters are allowed");
      }
      return new URI(scheme + "://" + uriComponent);
   }
}