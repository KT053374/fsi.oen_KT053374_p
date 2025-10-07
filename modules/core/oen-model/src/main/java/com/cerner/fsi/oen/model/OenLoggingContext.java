package com.cerner.fsi.oen.model;

import org.slf4j.MDC;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.message.MessageContext;

public class OenLoggingContext
{
   public static enum LoggingContext
   {
      ENDPOINT(
            Endpoint.class,
            "oen.logging_context.endpoint",
            0),
      CONVERSATION(
            Conversation.class,
            "oen.logging_context.conversation",
            1),
      CHANNEL(
            ComChannel.class,
            "oen.logging_context.comchannel",
            0),
      MESSAGE(
            MessageContext.class,
            "oen.logging_context.message",
            1),
      EVENT(
            OpenEngineEvent.class,
            "oen.logging_context.event",
            1);

      LoggingContext(Class<?> relatedClass, String messageKey, int nestingLevel)
      {
         this.relatedClass = relatedClass;
         this.messageKey = messageKey;
         this.nestingLevel = nestingLevel;
      }

      private Class<?> relatedClass;

      private String messageKey;

      private int nestingLevel;
   }

   private static ThreadLocal<Integer> currentNestingLevel = new ThreadLocal<Integer>()
   {
      protected Integer initialValue()
      {
         return -1;
      }
   };
   
   private static ThreadLocal<Integer> renestedLevelCount = new ThreadLocal<Integer>()
   {
      protected Integer initialValue()
      {
         return 0;
      }
   };
   
   public static void enter(LoggingContext context, Nameable nameable)
   {
      assert context.relatedClass.isAssignableFrom(nameable.getClass()) : "Nameable is not valid for this logging context.";

      if (context.nestingLevel > currentNestingLevel.get())
      {
         MDC.put(nameable.getName(), OenCommonI18n.get(context.messageKey, nameable.getName()));
         currentNestingLevel.set(context.nestingLevel);
      }
      else
      {
         renestedLevelCount.set(renestedLevelCount.get() + 1);
      }
   }
   
   public static void exit(int levels)
   {
      for (int i = 0; i < levels; i++)
         exit();
   }

   public static void exit()
   {
      final int n = renestedLevelCount.get();
      
      if (n == 0)
      {
         //MDC.remove(key);
      }
      else if (n > 0)
      {
         renestedLevelCount.set(n - 1);
      }
   }
}
