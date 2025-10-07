///CLOVER:OFF
package com.cerner.fsi.oen.plugin.step.xml.soap;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.connection.webservice.SoapFaultReadException;
import com.cerner.fsi.oen.plugin.step.core.exception.MapExceptionToHeadersStep;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;

/**
 * I want to be able to reconstitute the soap problem on the client side. This class adds the soap
 * exception attributes to response headers.
 * <p>
 * Jesse suggested that I remove my default throwable logic out of this class and into
 * {@link MapExceptionToHeadersStep} and then extend from {@link MapExceptionToHeadersStep}. /
 * <p>
 * 
 * @author [System Integration]
 */
@HandledEventTypes(ReceiveAcknowledgmentException.class)
public class MapSoapFaultToHeadersStep extends MapExceptionToHeadersStep
{
   @Property
   @PropertyRequired(false)
   private String faultCodeHeader;

   @Property
   @PropertyRequired(false)
   private String faultSubCodeHeader;

   @Property
   @PropertyRequired(false)
   private String faultNodeHeader;

   @Property
   @PropertyRequired(false)
   private String faultRoleHeader;

   @Property
   @PropertyRequired(false)
   private String faultReasonHeader;

   @Property
   @PropertyRequired(false)
   private String faultDetailHeader;

   private static final Logger LOG = LoggerFactory.getLogger(MapSoapFaultToHeadersStep.class);

   ///CLOVER:OFF
   @Override
   protected void handleThrowable(Throwable cause, MessageHeaders messageHeaders) throws OpenEngineException, InterruptedException
   {
      if (cause instanceof SoapFaultReadException)
      {
         SoapFaultReadException soapFaultReadException = (SoapFaultReadException) cause;
         handleSoapFaultReadException(soapFaultReadException, messageHeaders);
      }
      else
      {
         super.handleThrowable(cause, messageHeaders);
      }
   }

   ///CLOVER:ON

   protected void handleSoapFaultReadException(SoapFaultReadException soapFaultReadException, MessageHeaders messageHeaders)
         throws OpenEngineException, InterruptedException
   {
      LOG.trace("entering handleSoapFaultReadException");

      //The check for the header property verifies the step configured in the template
      //has the property set. If the header value gets set without a header key, this
      //can cause a NullPointerException when mapping headers.
      if (this.getFaultCodeHeader() != null && StringUtils.isNotBlank(soapFaultReadException.getCode()))
      {
         messageHeaders.set(this.getFaultCodeHeader(), soapFaultReadException.getCode());
         LOG.trace("Exception code = '{}'.", soapFaultReadException.getCode());
      }
      else
      {
         LOG.trace("No code is set on exception.");
      }

      if (this.getFaultSubCodeHeader() != null && StringUtils.isNotBlank(soapFaultReadException.getSubCode()))
      {
         messageHeaders.set(this.getFaultSubCodeHeader(), soapFaultReadException.getSubCode());
         LOG.trace("Exception subcode = '{}'.", soapFaultReadException.getSubCode());
      }
      else
      {
         LOG.trace("No subcode is set on exception.");
      }

      if (this.getFaultNodeHeader() != null && StringUtils.isNotBlank(soapFaultReadException.getNode()))
      {
         messageHeaders.set(this.getFaultNodeHeader(), soapFaultReadException.getNode());
         LOG.trace("Exception node = '{}'.", soapFaultReadException.getNode());
      }
      else
      {
         LOG.trace("No node is set on exception.");
      }

      if (this.getFaultRoleHeader() != null && StringUtils.isNotBlank(soapFaultReadException.getRole()))
      {
         messageHeaders.set(this.getFaultRoleHeader(), soapFaultReadException.getRole());
         LOG.trace("Exception role = '{}'.", soapFaultReadException.getRole());
      }
      else
      {
         LOG.trace("No role is set on exception.");
      }

      if (this.getFaultReasonHeader() != null && StringUtils.isNotBlank(soapFaultReadException.getReason()))
      {
         messageHeaders.set(this.getFaultReasonHeader(), soapFaultReadException.getReason());
         LOG.trace("Exception reason = '{}'.", soapFaultReadException.getReason());
      }
      else
      {
         LOG.trace("No reason is set on exception.");
      }

      if (this.getFaultDetailHeader() != null && soapFaultReadException.getDetails() != null
            && !soapFaultReadException.getDetails().isEmpty())
      {
         messageHeaders.append(this.getFaultDetailHeader(), soapFaultReadException.getDetails());

         LOG.trace("Exception details = '{}'.", soapFaultReadException.getDetails());
      }
      else
      {
         LOG.trace("No details are set on exception.");
      }

      LOG.trace("leaving handleSoapFaultReadException");
   }

   ///CLOVER:OFF
   public String getFaultCodeHeader()
   {
      return faultCodeHeader;
   }

   public void setFaultCodeHeader(String faultCodeHeader)
   {
      this.faultCodeHeader = faultCodeHeader;
   }

   public String getFaultSubCodeHeader()
   {
      return faultSubCodeHeader;
   }

   public void setFaultSubCodeHeader(String faultSubCodeHeader)
   {
      this.faultSubCodeHeader = faultSubCodeHeader;
   }

   public String getFaultNodeHeader()
   {
      return faultNodeHeader;
   }

   public void setFaultNodeHeader(String faultNodeHeader)
   {
      this.faultNodeHeader = faultNodeHeader;
   }

   public String getFaultRoleHeader()
   {
      return faultRoleHeader;
   }

   public void setFaultRoleHeader(String faultRoleHeader)
   {
      this.faultRoleHeader = faultRoleHeader;
   }

   public String getFaultReasonHeader()
   {
      return faultReasonHeader;
   }

   public void setFaultReasonHeader(String faultReasonHeader)
   {
      this.faultReasonHeader = faultReasonHeader;
   }

   public String getFaultDetailHeader()
   {
      return faultDetailHeader;
   }

   public void setFaultDetailHeader(String faultDetailHeader)
   {
      this.faultDetailHeader = faultDetailHeader;
   }

}
