/**
 * Created: Dec 3, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Dec 3, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.millennium.common.timezone;

import java.security.PrivilegedExceptionAction;
import java.util.TimeZone;

import com.cerner.system.enterprise.domain.Domain;
import com.cerner.system.enterprise.domain.DomainDirectory;

/**
 * This class actually retrieves the TimeZone for the domain. Since getTimeZone of the {@link Domain} can throw exception, it extends {@link PrivilegedExceptionAction}.
 * @author [Jigar Shah]
 * @author [System Integration]
 * @see PrivilegedExceptionAction
 */
public class GetTimeZoneAction implements PrivilegedExceptionAction<TimeZone>
{

   private String domainName;

   public GetTimeZoneAction (String domainName)
   {
      this.domainName = domainName;
   }

   /**
    * Method that will be executed by Subject.doAs to retrieve TimeZone
    * @throws SecurityException - if the implementation required enterprise-client credentials, and none were present on the current AccessControlContext.
    * @throws com.cerner.system.enterprise.domain.DomainUnavailableException - if the domain could not be accessed in order to determine its time zone.

    */
   public TimeZone run () throws Exception
   {
      Domain domain = DomainDirectory.getDirectory().getDomain(domainName);
      TimeZone timeZone = domain == null ? null : domain.getTimeZone();
      return timeZone;
   }

}
