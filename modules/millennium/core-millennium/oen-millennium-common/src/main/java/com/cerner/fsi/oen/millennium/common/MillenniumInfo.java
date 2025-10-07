/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.millennium.common;

import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface MillenniumInfo
{
   String MILLENNIUM_INFO_OBJECT_NAME = "oenmillenniumInfo";
   String MILLENNIUM_DOMAIN_NAME = "domain";
   String MILLENNIUM_USER_NAME = "userName";
   String MILLENNIUM_PASSWORD = "password";
   String MILLENNIUM_TIMEZONE_STRING = "timeZoneString";

   String getValueForKey(String key);

   void login() throws LoginException;

   LoginContext getLoginContext();

}