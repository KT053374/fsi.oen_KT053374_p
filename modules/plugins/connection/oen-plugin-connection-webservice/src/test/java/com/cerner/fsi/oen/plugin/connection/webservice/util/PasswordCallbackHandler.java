/**
 * 
 */
package com.cerner.fsi.oen.plugin.connection.webservice.util;

import java.io.IOException;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;

import org.apache.wss4j.common.ext.WSPasswordCallback;

/**
 * @author SS6485
 */
public class PasswordCallbackHandler implements CallbackHandler
{

   /* (non-Javadoc)
    * @see javax.security.auth.callback.CallbackHandler#handle(javax.security.auth.callback.Callback[])
    */
   public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException
   {
      WSPasswordCallback passwordCallback = (WSPasswordCallback) callbacks[0];
      passwordCallback.setPassword("password");
   }

}
