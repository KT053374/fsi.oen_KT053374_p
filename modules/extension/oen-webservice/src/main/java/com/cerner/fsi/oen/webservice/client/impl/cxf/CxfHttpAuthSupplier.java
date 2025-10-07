package com.cerner.fsi.oen.webservice.client.impl.cxf;

import java.net.URI;

import org.apache.cxf.common.util.Base64Utility;
import org.apache.cxf.configuration.security.AuthorizationPolicy;
import org.apache.cxf.message.Message;
import org.apache.cxf.transport.http.auth.HttpAuthSupplier;

/**
 * Generic supplier for authorization headers
 * 
 * @author [System Integration]
 */
public class CxfHttpAuthSupplier implements HttpAuthSupplier
{
   @Override
   public boolean requiresRequestCaching()
   {
      return false;
   }

   @Override
   public String getAuthorization(AuthorizationPolicy authPolicy, URI uri, Message message, String fullHeader)
   {
      if (authPolicy.getAuthorizationType() != null && authPolicy.getAuthorization() != null)
         return authPolicy.getAuthorizationType() + " " + Base64Utility.encode(authPolicy.getAuthorization().getBytes());
      else
         return null;
   }
}