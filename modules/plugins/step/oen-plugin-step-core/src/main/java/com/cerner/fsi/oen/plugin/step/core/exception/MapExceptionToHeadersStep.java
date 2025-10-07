///CLOVER:OFF
package com.cerner.fsi.oen.plugin.step.core.exception;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageExchange;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;

/**
 * Pass some data from the exception back to the client in the form of message headers.
 * <p>
 * bf3174 - Jesse wanted me to take my default Throwable handling logic out of my class
 * com.cerner.fsi.oen.plugin.step.xml.soap.MapSoapFaultToHeadersStep and put it in this class. Then
 * he wanted com.cerner.fsi.oen.plugin.step.xml.soap.MapSoapFaultToHeadersStep to extend this class.
 * </p>
 * 
 * @author [System Integration]
 */
@HandledEventTypes(ReceiveAcknowledgmentException.class)
public class MapExceptionToHeadersStep extends BaseStep
{
   @Property
   @PropertyRequired(false)
   private boolean exchange;

   @Property
   @PropertyRequired(false)
   private String exceptionDescriptionHeader;

   private static final Logger LOG = LoggerFactory.getLogger(MapExceptionToHeadersStep.class);

   ///CLOVER:ON
   @Override
   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      LOG.trace("entering handleEvent");
      if (event instanceof Throwable)
      {
         Throwable throwable = (Throwable) event;
         Throwable cause = ExceptionUtils.getRootCause(throwable);
         MessageContext messageContext = event.getMessageContext();
         MessageExchange messageExchange = messageContext.getMessageExchange();
         MessageHeaders messageHeaders;
         if (isExchange())
         {
            messageHeaders = messageExchange.getMessageHeaders();
         }
         else
         {
            messageHeaders = messageContext.getMessageHeaders();
         }
         handleThrowable(cause, messageHeaders);
      }
      else
      {
         LOG.trace("Event is not a Throwable.  It is a '{}'", event.getClass().getName());
         throw new IllegalArgumentException("Was expecting 'Throwable' instead of '" + event.getClass().getName() + "'");

      }
      LOG.trace("leaving handleEvent");
   }

   protected void handleThrowable(Throwable cause, MessageHeaders messageHeaders) throws OpenEngineException, InterruptedException
   {
      LOG.trace("entering handleThrowable.  Exception is a '{}'", cause.getClass().getName());
      LOG.trace("exceptionDescriptionHeader = '{}'.", exceptionDescriptionHeader);

      //The check for the header property verifies the step configured in the template
      //has the property set. If the header value gets set without a header key, this
      //can cause a NullPointerException when mapping headers.
      if (this.getExceptionDescriptionHeader() != null)
      {
         if (!StringUtils.isEmpty(cause.getMessage()))
         {
            messageHeaders.set(this.getExceptionDescriptionHeader(), cause.getMessage());
            LOG.trace("Exception reason = '{}'.", cause.getMessage());
         }
         else
         {
            messageHeaders.set(this.getExceptionDescriptionHeader(), cause.getClass().getName());
            LOG.trace("Exception reason = '{}'.", cause.getClass().getName());
         }
      }

      LOG.trace("leaving handleThrowable");
   }

   ///CLOVER:OFF
   public boolean isExchange()
   {
      return exchange;
   }

   public void setExchange(boolean exchange)
   {
      this.exchange = exchange;
   }

   public String getExceptionDescriptionHeader()
   {
      return exceptionDescriptionHeader;
   }

   public void setExceptionDescriptionHeader(String exceptionDescriptionHeader)
   {
      this.exceptionDescriptionHeader = exceptionDescriptionHeader;
   }
}