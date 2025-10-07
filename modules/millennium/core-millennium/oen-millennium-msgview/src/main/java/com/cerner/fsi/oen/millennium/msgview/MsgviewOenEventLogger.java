package com.cerner.fsi.oen.millennium.msgview;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;


import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.common.util.FailureReasonList;
import com.cerner.fsi.oen.common.util.FailureReasonList.FailureReason;
import com.cerner.fsi.oen.millennium.msgview.jni.JniMsgviewInvocationHook;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.ChannelLevelEvent;
import com.cerner.fsi.oen.model.event.EndpointLevelEvent;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.event.framework.logger.BaseOenEventLogger;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

@SuppressWarnings("deprecation")
public class MsgviewOenEventLogger extends BaseOenEventLogger
{
   public static final int MAX_LENGTH_COMCHANNEL_NAME = 40;

   public static final int MAX_LENGTH_MESSAGE = 255;

   public static final int MAX_LENGTH_SOURCE =63;

   public static final int MAX_LENGTH_EVENT = 31;

   private final ClassMappings classMappings;

   private final MsgviewInvocationHook msgview;

   public MsgviewOenEventLogger(ClassMappings classMappings)
   {
      this(classMappings, new JniMsgviewInvocationHook());
   }

   public MsgviewOenEventLogger(ClassMappings classMappings, MsgviewInvocationHook msgview)
   {
      this.classMappings = classMappings;
      this.msgview = msgview;
   }

   @Override
   protected void doLogEvent(LogLevel logLevel, String message, OpenEngineEvent openEngineEvent)
   {
      final String[] sources = mapSources(openEngineEvent);
      final String event = mapEvent(classMappings, openEngineEvent);
      final int level = mapLevel(logLevel);

      final List<FailureReason> additionalMessages = mapAdditionalMessages(openEngineEvent);
      for (ListIterator<FailureReason> additionalMessagesIt = additionalMessages.listIterator(additionalMessages.size()); additionalMessagesIt.hasPrevious();)
      {
         FailureReason additionalMessage = additionalMessagesIt.previous();
         msgview.writeEx(0, 0, null, null, sources[0], sources[1], additionalMessage.failureCode, level,
               additionalMessage.failureText);
      }

      final String topMessage = mapTopMessage(message, openEngineEvent);
      msgview.writeEx(0, 0, null, null, sources[0], sources[1], event, level, topMessage);
   }

   private static String[] mapSources(OpenEngineEvent event)
   {
      final String[] sources = new String[2];

      if (event instanceof ProcessLevelEvent)
      {
         ProcessLevelEvent processLevelEvent = ((ProcessLevelEvent) event);

         sources[0] = mapComChannelSource(processLevelEvent.getComChannel());
         sources[1] = mapMessageSource(processLevelEvent.getMessageContext());
      }
      else if (event instanceof MessageLevelEvent)
      {
         MessageLevelEvent messageLevelEvent = ((MessageLevelEvent) event);

         sources[0] = mapEndpointSource(messageLevelEvent.getEndpoint());
         sources[1] = mapMessageSource(((MessageLevelEvent) event).getMessageContext());
      }
      else if (event instanceof EndpointLevelEvent)
      {
         EndpointLevelEvent endpointLevelEvent = ((EndpointLevelEvent) event);

         Endpoint endpoint = endpointLevelEvent.getEndpoint();
         sources[0] = mapEndpointSource(endpoint);
         sources[1] = null;
      }
      else if (event instanceof ChannelLevelEvent)
      {
         ChannelLevelEvent channelLevelEvent = ((ChannelLevelEvent) event);

         ComChannel channel = channelLevelEvent.getComChannel();
         sources[0] = mapComChannelSource(channel);
         sources[1] = null;
      }
      else
      {
         OenContext oenContext = event.getOenContext();
         sources[0] = mapOenContextSource(oenContext);
         sources[1] = null;
      }

      return sources;
   }

   private static String mapOenContextSource(OenContext oenContext)
   {
      return mapSource("Context", oenContext.getName());
   }

   private static String mapEndpointSource(Endpoint endpoint)
   {
      return mapSource("Endpoint", endpoint.getName());
   }

   private static String mapComChannelSource(ComChannel comChannel)
   {
      return mapSource("Comchannel", comChannel.getName());
   }

   private static String mapMessageSource(MessageContext messageContext)
   {
      return mapSource("Message", messageContext.getMessageExchange().getMessageId());
   }

   private static String mapSource(String sourceType, String sourceId)
   {
      return truncate((sourceId != null ? sourceType + "/" + sourceId : null), MAX_LENGTH_SOURCE);
   }

   private static String mapEvent(ClassMappings classMappings, OpenEngineEvent openEngineEvent)
   {
      String event = classMappings.get(openEngineEvent.getClass());

      if (openEngineEvent instanceof OpenEngineException)
      {
         event = truncateText(event, "Exception");
      }
      else
      {
         event = truncateText(event, "Event");
      }

      event = truncateText(event, "MessageLevel");
      event = truncateText(event, "ProcessLevel");

      return truncate(event, MAX_LENGTH_EVENT);
   }

   private static String truncateText(String data, String truncateText)
   {
      int pos = data.indexOf(truncateText);
      data = pos > 0 ? data.substring(0, pos) : data;
      return data;
   }

   private static int mapLevel(LogLevel level)
   {
      switch (level)
      {
         case AUDIT:
            return 2;
         case WARN:
            return 1;
         case ERROR:
            return 0;
         default:
            throw new IllegalArgumentException("level = " + level);
      }
   }

   private static String mapMessage(String message)
   {
      if (message == null)
      {
         return "";
      }

      return truncate(message, MAX_LENGTH_MESSAGE);
   }

   private static String mapTopMessage(String message, OpenEngineEvent openEngineEvent)
   {
      message = message == null ? "" : message;

      if (openEngineEvent instanceof ChannelLevelEvent)
      {
         String channelName = ((ChannelLevelEvent) openEngineEvent).getComChannel().getName();
         if (channelName.length() > MAX_LENGTH_COMCHANNEL_NAME)
         {
            channelName = truncate(channelName, MAX_LENGTH_COMCHANNEL_NAME + 3);
         }

         message = mapMessage(channelName + ": " + message);
      }
      else
      {
         message = mapMessage(message);
      }

      if (openEngineEvent instanceof OpenEngineException)
      {
         OpenEngineException exception = ((OpenEngineException) openEngineEvent);
         message += "\n" + severityChar(exception.getSeverityLevel()) + "try=" + exception.getTryCount();
      }

      return message;
   }

   private static String severityChar(int severityLevel)
   {
      switch (severityLevel)
      {
         case OenSeverityLevel.SEVERITY_LEVEL_NORMAL:
            return "-";
         case OenSeverityLevel.SEVERITY_LEVEL_HIGH:
            return "*";
         case OenSeverityLevel.SEVERITY_LEVEL_CRITICAL:
            return "!";
         case OenSeverityLevel.SEVERITY_LEVEL_FATAL:
            return "#";
         default:
            return "";
      }
   }

   private static List<FailureReason> mapAdditionalMessages(OpenEngineEvent event)
   {
      if (!(event instanceof OpenEngineException))
      {
         return new ArrayList<FailureReason>(0);
      }

      final Throwable cause = ((OpenEngineException) event).getCause();
      if (cause == null)
      {
         return new ArrayList<FailureReason>(0);
      }

      return new FailureReasonList(cause)
      {
         protected boolean clipList(Throwable exception)
         {
            return (exception instanceof OpenEngineException);
         }

         protected String buildFailureCode(Throwable exception)
         {
            return exception.getClass().getSimpleName();
         }

         protected String buildFailureText(Throwable exception)
         {
            return mapMessage(exception.getLocalizedMessage());
         }

      }.getFailureReasons();
   }

   private static String truncate(String data, int len)
   {
      if (data == null)
      {
         return data;
      }

      if (data.length() > len)
      {
         return data.substring(0, len - 3) + "...";
      }

      return data;
   }
}
