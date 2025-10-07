package com.cerner.fsi.oen.plugin.connection.comservice;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class ComServiceListenerConnectionURIAssembler extends ConnectionURIAssembler <ComServiceListenerConnectionAdapterDescriptor>
{
   private static final String scheme = "comservice";
   private static final Pattern ILLEGAL_CHARACTERS = Pattern.compile("[^a-zA-Z0-9-_]");

   public ComServiceListenerConnectionURIAssembler(ComServiceListenerConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      checkIllegalCharacter(descriptor.getServiceClass(), ILLEGAL_CHARACTERS, "Service Class");
      checkIllegalCharacter(descriptor.getServiceType(), ILLEGAL_CHARACTERS, "Service Type");
      checkIllegalCharacter(descriptor.getServiceSubType(), ILLEGAL_CHARACTERS, "Service SubType");

      StringBuilder sb = new StringBuilder();
      sb.append(scheme);
      sb.append("://");
      sb.append((StringUtils.isBlank(descriptor.getServiceClass()) ? "*" : descriptor.getServiceClass()));
      sb.append("/");
      sb.append((StringUtils.isBlank(descriptor.getServiceType()) ? "*" : descriptor.getServiceType()));
      sb.append("/");
      sb.append((StringUtils.isBlank(descriptor.getServiceSubType()) ? "*" : descriptor.getServiceSubType()));

      return new URI(sb.toString());
   }

   private void checkIllegalCharacter(String stringToCheck, Pattern illegalCharacters, String descriptorSegmentName)
   {
      if (stringToCheck != null && !StringUtils.isBlank(stringToCheck) && illegalCharacters.matcher(stringToCheck).find())
      {
         throw new IllegalArgumentException(
               "Comservice " + descriptorSegmentName + " Contains illegal URI character that violates RFC 2396 specification. "
                     + "Only '-','_' or alphanumeric characters are allowed");
      }
   }

}