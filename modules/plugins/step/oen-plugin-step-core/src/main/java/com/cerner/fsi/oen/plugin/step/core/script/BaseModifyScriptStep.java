package com.cerner.fsi.oen.plugin.step.core.script;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.script.ScriptException;
import com.cerner.fsi.oen.script.compiler.Script;

public abstract class BaseModifyScriptStep extends BaseScriptStep
{
   private static final Logger log = LoggerFactory.getLogger(BaseModifyScriptStep.class);

   private static final String REQUEST_PARAM_NAME = "oen_request";

   private static final String REPLY_PARAM_NAME = "oen_reply";

   public BaseModifyScriptStep()
   {
   }

   protected Object runScripts(final ProcessLevelEvent event) throws GeneralProcessLevelTypeConversionException,
         GeneralProcessLevelScriptException
   {
      final Object payload;

      try
      {
         payload = runScripts0(event);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, event.getMessageContext());
      }
      catch (ScriptException e)
      {
         throw new GeneralProcessLevelScriptException(e, event.getMessageContext());
      }

      return payload;
   }

   private Object runScripts0(final ProcessLevelEvent event) throws ScriptException, UnsupportedTypeConversionException
   {
      final MessageContext messageContext = event.getMessageContext();

      // If we have empty script list, there is no need to execute further.
      if (getScriptNames().size() == 0)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenCoreStepI18n.get("com.step.basescriptstep.no_scripts_assigned", this.getClass().getName()));
         }

         return null;
      }

      // Create request and reply objects.
      final OenRequest request = createOenRequest(messageContext);
      final OenReply reply = createOenReply(messageContext);

      // Must have at least one.
      if (request == null && reply == null)
      {
         throw new IllegalStateException();
      }

      // Create parameters to bind to the script.
      Map<String, Object> parameters = new HashMap<String, Object>(2);
      if (request != null)
      {
         parameters.put(REQUEST_PARAM_NAME, request);
      }
      if (reply != null)
      {
         parameters.put(REPLY_PARAM_NAME, reply);
      }

      for (Iterator<String> scriptNameIt = getScriptNames().iterator(); scriptNameIt.hasNext();)
      {
         final String scriptName = scriptNameIt.next();

         Script script = getScriptLoader(messageContext.getOenContext()).loadScript(scriptName);

         script.run(parameters);

         if (reply != null)
         {
            // If no reply payload was set, then the request payload is set as the reply payload.
            if (reply.getPayload() == null)
            {
               if (log.isWarnEnabled())
               {
                  log.warn(OenCoreStepI18n.get(this.getClass().getName() + ".err.after_execution.null_reply",
                        event.getSubscriptionKey()));
               }

               reply.setPayload(request != null ? request.getPayload() : null);
            }
            // If there was a reply payload, and there is a request object, update the request payload to the reply's for the next
            // script run.
            else if (request != null)
            {
               request.setPayload(reply.getPayload());
            }
         }
      }

      // The modified payload is in the reply object if it is being used, otherwise the request.
      Object payload = reply != null ? reply.getPayload() : request.getPayload();

      return payload;
   }

   protected abstract OenRequest createOenRequest(MessageContext messageContext) throws UnsupportedTypeConversionException;

   protected abstract OenReply createOenReply(MessageContext messageContext) throws UnsupportedTypeConversionException;

   protected abstract List<String> getScriptNames();

   protected static abstract class OenRequest extends OenScriptParameter
   {
   }

   protected static abstract class OenReply extends OenScriptParameter
   {
      public MessageHeaders headers;

      public boolean ignore;

      public boolean ignore_txt;
   }

   protected static abstract class OenScriptParameter
   {
      protected abstract String getOriginalMessage();

      protected abstract void setOriginalMessage(String originalMessage);

      protected abstract Object getPayload();

      protected abstract void setPayload(Object payload);

      public String toString()
      {
         Object payload = getPayload();
         return payload != null ? getPayload().toString() : null;
      }
   }
}
