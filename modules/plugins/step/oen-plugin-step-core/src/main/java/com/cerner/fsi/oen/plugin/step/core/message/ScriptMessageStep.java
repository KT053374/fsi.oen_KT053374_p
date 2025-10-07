package com.cerner.fsi.oen.plugin.step.core.message;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContext.MessageDirection;
import com.cerner.fsi.oen.model.message.MessageContext.MessageRole;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageExchange;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.script.BaseScriptStep;
import com.cerner.fsi.oen.plugin.step.core.script.GeneralMessageLevelScriptException;
import com.cerner.fsi.oen.plugin.step.core.script.GeneralProcessLevelScriptException;
import com.cerner.fsi.oen.script.ScriptException;
import com.cerner.fsi.oen.script.ScriptExecutionException;
import com.cerner.fsi.oen.script.compiler.Script;
import com.cerner.fsi.oen.script.compiler.ScriptCompilationException;
import com.cerner.fsi.oen.script.loader.ScriptLoader;
import com.cerner.fsi.oen.script.loader.ScriptLoadingException;
import com.cerner.fsi.oen.script.loader.ScriptReference;
import com.cerner.fsi.oen.script.shell.ScriptShell;

@HandledEventTypes({ MessageLevelEvent.class, ProcessLevelEvent.class })
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.scriptmessage.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.scriptmessage.description")
public class ScriptMessageStep extends BaseScriptStep
{
   private static final Logger log = LoggerFactory.getLogger(ScriptMessageStep.class);

   private static final String MESSAGE_PARAMETER_NAME = "oen_message";

   private static final String HEADERS_PARAMETER_NAME = "oen_headers";

   private static final String EXCHANGE_HEADERS_PARAMETER_NAME = "oen_exchange_headers";

   private static final String LOG_PARAMETER_NAME = "log";

   @Property
   private String scriptName;

   @Property
   private List<String> scriptNames;

   @Property
   private String scriptGroupName;

   @Property
   private String eval;

   @Property
   private String contentType = "String";

   public ScriptMessageStep()
   {
   }

   public ScriptMessageStep(String scriptName)
   {
      this.scriptName = scriptName;
   }

   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      try
      {
         scriptMessage(event, event.getMessageContext());
      }
      catch (ClassNotFoundException e)
      {
         throw new GeneralMessageLevelScriptException(e, event.getMessageContext());
      }
      catch (ScriptException e)
      {
         throw new GeneralMessageLevelScriptException(e, event.getMessageContext());
      }
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      try
      {
         scriptMessage(event, event.getMessageContext());
      }
      catch (ClassNotFoundException e)
      {
         throw new GeneralProcessLevelScriptException(e, event.getMessageContext());
      }
      catch (ScriptException e)
      {
         throw new GeneralProcessLevelScriptException(e, event.getMessageContext());
      }
   }

   private void scriptMessage(OpenEngineEvent event, MessageContext messageContext) throws ScriptException, ClassNotFoundException
   {
      final ScriptLoader scriptLoader = getScriptLoader(event.getOenContext());

      final List<String> scriptNames = getAllScriptNames();
      final String eval = getEval();

      if (eval != null)
      {
         executeEval(event, messageContext, eval, scriptLoader);
      }
      else
      {
         List<Script> scripts = loadScripts(event, messageContext, scriptNames, scriptLoader);

         if (scripts.size() == 0)
         {
            if (log.isTraceEnabled())
            {
               log.trace(OenCoreStepI18n.get("oen.step.script_message.no_script", event));
            }

            return;
         }

         executeScripts(event, messageContext, scripts);
      }
   }

   private List<Script> loadScripts(OpenEngineEvent event, MessageContext messageContext, List<String> scriptNames,
         ScriptLoader scriptLoader) throws ScriptLoadingException, ScriptCompilationException
   {
      List<Script> scripts;

      if (scriptNames.size() > 0)
      {
         scripts = new ArrayList<Script>(scriptNames.size());
         for (String scriptName : scriptNames)
         {
            Script script = scriptLoader.loadScript(scriptName);
            scripts.add(script);
         }
      }
      else
      {
         String[] context = constructContext(messageContext);

         ScriptReference[] scriptRefs = scriptLoader.findScripts(context);

         scripts = new ArrayList<Script>(scriptRefs.length);
         for (ScriptReference scriptRef : scriptRefs)
         {
            Script script = scriptLoader.loadScript(scriptRef);
            scripts.add(script);
         }
      }

      return scripts;
   }

   private String[] constructContext(MessageContext messageContext)
   {
      List<String> contextParts = new ArrayList<String>(2);
      String channelName = null;
      String groupName = getScriptGroupName();

      FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(messageContext);
      if (flowMessage != null)
      {
         channelName = flowMessage.getComChannel().getName();
      }

      if (channelName != null)
      {
         contextParts.add(channelName);
      }
      if (groupName != null)
      {
         contextParts.add(groupName);
      }

      return contextParts.toArray(new String[2]);
   }

   private void executeScripts(OpenEngineEvent event, MessageContext messageContext, List<Script> scripts)
         throws ClassNotFoundException, ScriptCompilationException, ScriptExecutionException
   {
      for (Script script : scripts)
      {
         String scriptName = script.getRef().getScriptName();

         Map<String, Object> parameters = createScriptParams(messageContext);

         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.script_message.run", event, scriptName, parameters));
         }

         script.run(parameters);

         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.script_message.complete", event, scriptName));
         }
      }
   }

   private void executeEval(OpenEngineEvent event, MessageContext messageContext, String eval, ScriptLoader scriptLoader)
         throws ClassNotFoundException, ScriptLoadingException, ScriptCompilationException, ScriptExecutionException
   {
      Map<String, Object> parameters = createScriptParams(messageContext);

      if (log.isDebugEnabled())
      {
         log.debug(OenCoreStepI18n.get("oen.step.script_message.eval_run", event, eval, parameters));
      }

      ScriptShell scriptShell = getScriptLoader(event.getOenContext()).getScriptShell();
      scriptShell.evaluate(eval, parameters);

      if (log.isDebugEnabled())
      {
         log.debug(OenCoreStepI18n.get("oen.step.script_message.eval_complete", event, eval));
      }
   }

   private Map<String, Object> createScriptParams(MessageContext messageContext) throws ClassNotFoundException
   {
      Map<String, Object> parameters = new HashMap<String, Object>(1);
      parameters.put(MESSAGE_PARAMETER_NAME,
            createScriptMessageContext(getContentTypeClass(contentType, getClass().getClassLoader()), messageContext));
      parameters.put(HEADERS_PARAMETER_NAME, messageContext.getMessageHeaders());
      parameters.put(EXCHANGE_HEADERS_PARAMETER_NAME, messageContext.getMessageExchange().getMessageHeaders());
      parameters.put(LOG_PARAMETER_NAME, log);

      return parameters;
   }

   private List<String> getAllScriptNames()
   {
      String scriptName = getScriptName();
      List<String> scriptNames = getScriptNames();

      List<String> allScriptNames = new ArrayList<String>(scriptNames != null ? scriptNames.size() + 1 : 1);
      if (scriptName != null)
      {
         allScriptNames.add(scriptName);
      }
      if (scriptNames != null)
      {
         allScriptNames.addAll(scriptNames);
      }

      return allScriptNames;
   }

   public String getScriptName()
   {
      return scriptName;
   }

   public void setScriptName(String scriptName)
   {
      this.scriptName = scriptName;
   }

   public List<String> getScriptNames()
   {
      return scriptNames;
   }

   public void setScriptNames(List<String> scriptNames)
   {
      this.scriptNames = scriptNames;
   }

   public String getScriptGroupName()
   {
      return scriptGroupName;
   }

   public void setScriptGroupName(String scriptGroupName)
   {
      this.scriptGroupName = scriptGroupName;
   }

   public String getEval()
   {
      return eval;
   }

   public void setEval(String eval)
   {
      this.eval = eval;
   }

   public String getContentType()
   {
      return contentType;
   }

   public void setContentType(String contentType)
   {
      this.contentType = contentType;
   }

   private static Class<?> getContentTypeClass(String contentType, ClassLoader classLoader) throws ClassNotFoundException
   {
      Class<?> contentTypeClass;

      if ("String".equals(contentType))
      {
         contentTypeClass = String.class;
      }
      else
      {
         contentTypeClass = Class.forName(contentType, true, classLoader);
      }

      if (log.isTraceEnabled())
      {
         log.trace("[contentTypeClass = " + contentTypeClass + "]");
      }

      return contentTypeClass;
   }

   private static BaseScriptMessageContext<?> createScriptMessageContext(Class<?> payloadObjectContentType,
         MessageContext messageContext)
   {
      if (messageContext instanceof SourceMessageContext)
      {
         return new ScriptSourceMessageContext(payloadObjectContentType, (SourceMessageContext) messageContext);
      }
      else if (messageContext instanceof FlowMessageContext)
      {
         return new ScriptFlowMessageContext(payloadObjectContentType, (FlowMessageContext) messageContext);
      }
      else if (messageContext instanceof DestinationMessageContext)
      {
         return new ScriptDestinationMessageContext(payloadObjectContentType, (DestinationMessageContext) messageContext);
      }
      else if (messageContext instanceof AckMessageContext)
      {
         return new ScriptAckMessageContext(payloadObjectContentType, (AckMessageContext) messageContext);
      }
      else
      {
         throw new IllegalStateException();
      }
   }

   private static abstract class BaseScriptMessageContext<M extends MessageContext>
   {
      protected final Class<?> payloadObjectContentType;

      protected final M messageContext;

      protected final ScriptMessageExchange scriptMessageExchange;

      protected final ScriptConversation scriptConversation;

      protected final ScriptConnection scriptConnection;

      protected final ScriptEndpoint scriptEndpoint;

      private boolean skippedByScript;

      private boolean failedByScript;

      public BaseScriptMessageContext(Class<?> payloadObjectContentType, M messageContext)
      {
         this.payloadObjectContentType = payloadObjectContentType;
         this.messageContext = messageContext;
         this.scriptMessageExchange = new ScriptMessageExchange(messageContext.getMessageExchange());
         this.scriptConversation = new ScriptConversation(messageContext.getConversation());
         this.scriptConnection = new ScriptConnection(messageContext.getConnection());
         this.scriptEndpoint = new ScriptEndpoint(messageContext.getEndpoint());
      }

      protected void skip()
      {
         FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(messageContext);
         if (flowMessage != null)
         {
            if (flowMessage.skip())
            {
               skippedByScript = true;
            }
         }
      }

      protected boolean isSkipped()
      {
         FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(messageContext);
         if (flowMessage != null)
         {
            return flowMessage.isSkipped();
         }
         return false;
      }

      private boolean isSkippedByScript()
      {
         return skippedByScript;
      }

      public void fail()
      {
         SourceMessageContext sourceMessage = MessageContextUtils.getSourceMessage(messageContext);
         if (sourceMessage.fail())
         {
            failedByScript = true;
         }
      }

      public boolean isFailed()
      {
         SourceMessageContext sourceMessage = MessageContextUtils.getSourceMessage(messageContext);
         return sourceMessage.isFailed();
      }

      private boolean isFailedByScript()
      {
         return failedByScript;
      }

      public MessageRole getRole()
      {
         return messageContext.getMessageRole();
      }

      public MessageDirection getDirection()
      {
         return messageContext.getMessageDirection();
      }

      public ScriptMessageExchange getExchange()
      {
         return scriptMessageExchange;
      }

      public MessageHeaders getHeaders()
      {
         return messageContext.getMessageHeaders();
      }

      public Object getPayload() throws UnsupportedTypeConversionException
      {
         return messageContext.getMessagePayload().getContent(payloadObjectContentType);
      }

      public String getPayloadRaw() throws UnsupportedTypeConversionException
      {
         return messageContext.getMessagePayload().getContent(String.class);
      }

      public Object getPayloadOriginal() throws UnsupportedTypeConversionException
      {
         return messageContext.getOriginalMessagePayload().getContent(payloadObjectContentType);
      }

      public String getPayloadOriginalRaw() throws UnsupportedTypeConversionException
      {
         return messageContext.getOriginalMessagePayload().getContent(String.class);
      }

      public void transform(Object transformedContent)
      {
         messageContext.transformMessagePayload(createPayload(payloadObjectContentType, transformedContent));
      }

      private <T> MessagePayload<T> createPayload(Class<T> payloadObjectContentType, Object content)
      {
         return MessagePayloadBuilder.copyUnchecked(messageContext.getMessagePayload(), payloadObjectContentType, content);
      }

      public UUID getId()
      {
         return messageContext.getId();
      }

      public String getName()
      {
         return messageContext.getName();
      }

      public ScriptConversation getConversation()
      {
         return scriptConversation;
      }

      public ScriptConnection getConnection()
      {
         return scriptConnection;
      }

      public ScriptEndpoint getEndpoint()
      {
         return scriptEndpoint;
      }

      public static class ScriptConversation
      {
         protected final Conversation<?> conversation;

         public ScriptConversation(Conversation<?> conversation)
         {
            this.conversation = conversation;
         }

         public String getName()
         {
            return conversation.getName();
         }
      }

      public static class ScriptConnection
      {
         protected final Connection<?> connection;

         public ScriptConnection(Connection<?> connection)
         {
            this.connection = connection;
         }

         public String getName()
         {
            return connection.getName();
         }
      }

      public static class ScriptEndpoint
      {
         protected final Endpoint endpoint;

         public ScriptEndpoint(Endpoint endpoint)
         {
            this.endpoint = endpoint;
         }

         public String getName()
         {
            return endpoint.getName();
         }
      }

      public static class ScriptMessageExchange
      {
         protected final MessageExchange messageExchange;

         ScriptMessageExchange(MessageExchange messageExchange)
         {
            this.messageExchange = messageExchange;
         }

         public MessageHeaders getHeaders()
         {
            return messageExchange.getMessageHeaders();
         }

         public UUID getId()
         {
            return messageExchange.getId();
         }

         public UUID getLinkedId()
         {
            return messageExchange.getLinkedId();
         }

         public String getName()
         {
            return messageExchange.getName();
         }

         public String getMessageId()
         {
            return messageExchange.getMessageId();
         }

         public String getLinkedMessageId()
         {
            return messageExchange.getLinkedMessageId();
         }
      }

      public static class ScriptComChannel
      {
         protected final ComChannel comChannel;

         public ScriptComChannel(ComChannel comChannel)
         {
            this.comChannel = comChannel;
         }

         public String getName()
         {
            return comChannel.getName();
         }
      }

   }

   protected static class ScriptSourceMessageContext extends BaseScriptMessageContext<SourceMessageContext>
   {
      public ScriptSourceMessageContext(Class<?> payloadObjectContentType, SourceMessageContext messageContext)
      {
         super(payloadObjectContentType, messageContext);
      }
   }

   protected static class ScriptFlowMessageContext extends BaseScriptMessageContext<FlowMessageContext>
   {
      protected final ScriptComChannel scriptComChannel;

      public ScriptFlowMessageContext(Class<?> payloadObjectContentType, FlowMessageContext messageContext)
      {
         super(payloadObjectContentType, messageContext);

         this.scriptComChannel = new ScriptComChannel(messageContext.getComChannel());
      }

      public void skip()
      {
         super.skip();
      }

      public ScriptComChannel getComChannel()
      {
         return scriptComChannel;
      }
   }

   protected static class ScriptDestinationMessageContext extends BaseScriptMessageContext<DestinationMessageContext>
   {
      protected final ScriptComChannel scriptComChannel;

      public ScriptDestinationMessageContext(Class<?> payloadObjectContentType, DestinationMessageContext messageContext)
      {
         super(payloadObjectContentType, messageContext);

         scriptComChannel = new ScriptComChannel(messageContext.getComChannel());
      }

      public void skip()
      {
         super.skip();
      }

      public ScriptComChannel getComChannel()
      {
         return scriptComChannel;
      }
   }

   protected static class ScriptAckMessageContext extends BaseScriptMessageContext<AckMessageContext>
   {
      protected final ScriptComChannel scriptComChannel;

      public ScriptAckMessageContext(Class<?> payloadObjectContentType, AckMessageContext messageContext)
      {
         super(payloadObjectContentType, messageContext);

         FlowMessageContext flowMessage = MessageContextUtils.getFlowMessage(messageContext.getAckSubjectMessage());
         scriptComChannel = flowMessage != null ? new ScriptComChannel(flowMessage.getComChannel()) : null;
      }

      public void skip()
      {
         super.skip();
      }

      public ScriptComChannel getComChannel()
      {
         return scriptComChannel;
      }
   }
}
