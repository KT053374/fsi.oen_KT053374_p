/**
 * Created: Sep 3, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Sep 3, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.millennium.common.timezone;

import java.security.PrivilegedExceptionAction;
import java.util.TimeZone;

import javax.security.auth.Subject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.millennium.common.MillenniumInfoImpl;

/**
 * Class to help retrieve Millennium {@link TimeZone} if possible or fall back on retrieving TimeZone based on configuration. Configuration is done by setting
 * oen.millennium.timezone property in oen-steup-millennium project. Example oen.millennium.timezone=GMT-5:00. For more information on values the property can 
 * take see TimeZone documentation
 * 
 * @see TimeZone
 * 
 * @author [Jigar Shah]
 * @author [System Integration]
 *
 */
public class DomainTimeZoneRetriever implements TimeZoneRetriever
{

   private static final Logger log = LoggerFactory.getLogger(DomainTimeZoneRetriever.class);

   private TimeZone timeZone = null;

   private String domainName;

   private MillenniumInfoImpl millenniumInfo = null;

   public DomainTimeZoneRetriever ()
   {
   }

   /**
    * Method to set the instance of {@link MillenniumInfoImpl}. MillenniumInfo must be set first before calling getTimeZone method, or else getTimeZone return null.
    * @param millenniumInfo
    */
   public void setMillenniumInfo (MillenniumInfoImpl millenniumInfo)
   {
      this.millenniumInfo = millenniumInfo;
   }

   /**
    * Method to return {@link TimeZone} of the domain. If domain time zone cannot be retrieved, it will fall back on the configuration and if configuration fails
    * it will return local TimeZone.
    * @return TimeZone of a domain that is logged in.
    */
   public synchronized TimeZone getTimeZone ()
   {
      if (timeZone == null)
      {
         if (millenniumInfo == null)
         {
            if (log.isWarnEnabled())
            {
               log.warn("MillenniumInfo object is null, returning local TimeZone");
            }
            return TimeZone.getDefault();
         }

         domainName = millenniumInfo.getValueForKey(MillenniumInfoImpl.MILLENNIUM_DOMAIN_NAME);
         try
         {

            Subject subject = millenniumInfo.getLoginContext().getSubject();
            PrivilegedExceptionAction<TimeZone> action = new GetTimeZoneAction(domainName);
            timeZone = (TimeZone) Subject.doAs(subject, action);
         }
         catch (Exception e)
         {
            String timeZoneProperty = millenniumInfo.getValueForKey(MillenniumInfoImpl.MILLENNIUM_TIMEZONE_STRING);
            timeZone = TimeZone.getTimeZone(timeZoneProperty);
         }
      }
      return timeZone;
   }

}
