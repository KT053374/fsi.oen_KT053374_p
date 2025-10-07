/**
 * Created: Oct 12, 2018
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Oct 12, 2018	rc019614         Initial Creation
 * 
 */

package com.cerner.fsi.oen.step.erx.util;

import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.erx.server.environmentlogical.EnvironmentLogicalDataReply;
import com.cerner.fsi.erx.server.environmentlogical.GetEnvironmentLogicalDelegate;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.erx.exception.EnvironmentValueLookupFailureException;
import com.cerner.fsi.oen.plugin.step.erx.i18n.OenErxStepI18n;
import com.cerner.system.instrument.logging.Tracer;
import com.cerner.system.instrument.logging.TracerManager;

/**
 * API to retrieve the type of environment.
 * 
 * @author [System Integration]
 *
 */
public class EnvironmentVariable
{
   private static final String PROD = "PROD";
      
   private final Tracer tracer= TracerManager.getManager().getTracer(EnvironmentVariable.class);
   
   /**
    * Gets the test message indicator.
    * @param messageContext 
    * 
    * @return false if the logical contains "PROD" somewhere in it's value (case insensitive). True
    *         if the logical doesn't contain "PROD" or an empty value is returned.
    * @throws EnvironmentValueLookupFailureException 
    */
   public boolean getTestMessageIndicator(String domain, FlowMessageContext messageContext) throws EnvironmentValueLookupFailureException
   {
      tracer.trace("Entering getTestMessageIndicator");
      boolean testMessageIndicator = false;

      try
      {
         GetEnvironmentLogicalDelegate environmentLogicalDelegate = new GetEnvironmentLogicalDelegate(tracer);
         EnvironmentLogicalDataReply logicalValue = environmentLogicalDelegate.call(domain);

         if (logicalValue != null && logicalValue.getStatusData() != null)
         {
            if ("F".equalsIgnoreCase((logicalValue.getStatusData().getStatus())))
            {
               String failureMessage = OenErxStepI18n.get("oen.step.erx.EnvironmentVariable.err.invalid_script_status",
                     logicalValue.getStatusData().getStatus());
               throw new EnvironmentValueLookupFailureException(failureMessage, messageContext);
            }
            else
            {
               if (!StringUtils.containsIgnoreCase(logicalValue.getEnvironment(), PROD))
               {
                  testMessageIndicator = true;
               }
               else
               {
                  tracer.trace("Environment variable value [{0}] contains prod", logicalValue.getEnvironment());
               }
            }
         }
         else
         {
            String failureMessage = OenErxStepI18n.get("oen.step.erx.EnvironmentVariable.err.script_failure");
            throw new EnvironmentValueLookupFailureException(failureMessage, messageContext);
         }
      }
      catch (Exception exception)
      {
         throw new EnvironmentValueLookupFailureException(exception.getMessage(), messageContext);
      }
      finally
      {
         tracer.trace("testMessageIndicator=[{0}]", testMessageIndicator);
         tracer.trace("Leaving getTestMessageIndicator");
      }
      
      return testMessageIndicator;
   }   
}