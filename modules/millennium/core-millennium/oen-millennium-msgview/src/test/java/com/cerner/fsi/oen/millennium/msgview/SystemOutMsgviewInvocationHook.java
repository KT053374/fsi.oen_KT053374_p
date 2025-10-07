package com.cerner.fsi.oen.millennium.msgview;

import java.text.DateFormat;
import java.util.Date;

import com.cerner.foundation.middleware.Msg;
import com.cerner.fsi.oen.model.event.framework.logger.OenEventLogger.LogLevel;

public class SystemOutMsgviewInvocationHook implements MsgviewInvocationHook
{
   @Override
   public void writeEx(int handle, int commit, String user, String location, String source, String sourceref, String event,
         int level, String data)
   {
      System.out.println("\tentry:\t\t" + handle);
      System.out.println("\tdate:\t\t" + DateFormat.getDateInstance().format(new Date()));
      System.out.println("\tuser:\t\t" + user);
      System.out.println("\tlocation:\t\t" + location);
      System.out.println("\tsource:\t\t" + source);
      System.out.println("\tsourceref:\t\t" + sourceref);
      System.out.println("\tevent:\t\t" + event);
      System.out.println("\tlevel:\t\t" + mapLevel(level));
      System.out.println("\n<text>\n" + data);
   }

   private static LogLevel mapLevel(int level)
   {
      switch (level)
      {
         case Msg.LEVEL_AUDIT:
            return LogLevel.AUDIT;
         case Msg.LEVEL_WARNING:
            return LogLevel.WARN;
         case Msg.LEVEL_ERROR:
            return LogLevel.ERROR;
         default:
            throw new IllegalArgumentException("level = " + level);
      }
   }
}