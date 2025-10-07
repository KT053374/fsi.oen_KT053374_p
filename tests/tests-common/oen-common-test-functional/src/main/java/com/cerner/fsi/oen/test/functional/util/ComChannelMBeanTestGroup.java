package com.cerner.fsi.oen.test.functional.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.management.MBeanServerConnection;
import javax.management.Notification;
import javax.management.ObjectName;

import org.junit.Assert;

import com.cerner.fsi.oen.common.jmx.JmxNotificationThreadPauser;
import com.cerner.fsi.oen.common.jmx.ObjectNameUtils;
import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.comserver.jmx.ComChannelMBean;
import com.cerner.fsi.oen.stats.ComChannelStats.ChannelState;

public class ComChannelMBeanTestGroup
{
   public static final int DEFAULT_TIMEOUT = 30000; // 30 seconds

   protected final MBeanServerConnection serverConnection;

   protected final String oenContextName;

   protected final ComChannelMBean[] comChannelMbeans;

   protected String[] comChannelNames;

   public ComChannelMBeanTestGroup(MBeanServerConnection serverConnection, String oenContextName, ComChannelMBean... comChannelMbeans)
   {
      this.serverConnection = serverConnection;
      this.oenContextName = oenContextName;
      this.comChannelMbeans = comChannelMbeans;
   }

   public boolean identifyComChannels()
   {
      if (comChannelMbeans == null)
      {
         return true;
      }

      List<String> comChannelNames = new ArrayList<String>(comChannelMbeans.length);
      boolean all = identifyComChannels(comChannelMbeans, comChannelNames);

      this.comChannelNames = comChannelNames.toArray(new String[comChannelMbeans.length]);

      return all;
   }

   protected static boolean identifyComChannels(ComChannelMBean[] comChannelMbeans, List<String> comChannelNames)
   {
      System.out.println("IDENTIFYING COMCHANNELS ...");

      boolean all = true;

      if (comChannelMbeans != null)
      {
         for (ComChannelMBean comChannelMbean : comChannelMbeans)
         {
            try
            {
               comChannelNames.add(identifyComChannel(comChannelMbean));
            }
            catch (Exception e)
            {
               // Print error but don't necessary fail the test yet.
               e.printStackTrace();
               all = false;
            }
         }
      }

      System.out.println("COMCHANNELS IDENTIFIED: " + comChannelNames);

      return all;
   }

   protected static String identifyComChannel(ComChannelMBean comChannelMbean)
   {
      try
      {
         String name = comChannelMbean.getName();

         System.out.println("COMCHANNEL IDENTIFIED: [" + name + "].");

         return name;
      }
      catch (IOException e)
      {
         throw new RuntimeException(e);
      }
   }

   public boolean closeComChannels()
   {
      return closeComChannels(comChannelMbeans);
   }

   protected static boolean closeComChannels(ComChannelMBean... comChannelMbeans)
   {
      System.out.println("CLOSING COMCHANNELS ...");

      boolean all = true;

      if (comChannelMbeans != null)
      {
         for (ComChannelMBean comChannelMbean : comChannelMbeans)
         {
            try
            {
               closeComChannel(comChannelMbean);
            }
            catch (Exception e)
            {
               // Print error but don't necessary fail the test yet.
               e.printStackTrace();
               all = false;
            }
         }
      }

      return all;
   }

   protected static void closeComChannel(ComChannelMBean comChannelMbean)
   {
      try
      {
         comChannelMbean.close();
      }
      catch (IOException e)
      {
         throw new RuntimeException();
      }
   }

   public boolean openComChannels()
   {
      return openComChannels(comChannelMbeans);
   }

   protected static boolean openComChannels(ComChannelMBean... comChannelMbeans)
   {
      System.out.println("COMCHANNELS OPENING ...");

      boolean all = true;

      if (comChannelMbeans != null)
      {
         for (ComChannelMBean comChannelMbean : comChannelMbeans)
         {
            try
            {
               openComChannel(comChannelMbean);
            }
            catch (Exception e)
            {
               // Print error but don't necessary fail the test yet.
               e.printStackTrace();
               all = false;
            }
         }
      }

      return all;
   }

   protected static void openComChannel(ComChannelMBean comChannelMbean)
   {
      try
      {
         comChannelMbean.open();
      }
      catch (IOException e)
      {
         throw new RuntimeException();
      }
   }

   public void waitForComChannelState(final ChannelState state)
   {
      waitForComChannelState(state, DEFAULT_TIMEOUT);
   }

   public void waitForComChannelState(final ChannelState state, long timeout)
   {
      waitForComChannelState(comChannelMbeans, state, comChannelNames, serverConnection, oenContextName, timeout);
   }

   protected static void waitForComChannelState(final ComChannelMBean[] comChannelMbeans, final ChannelState state,
         String[] comChannelNames, MBeanServerConnection serverConnection, String oenContextName, long timeout)
   {
      if (comChannelMbeans != null)
      {
         for (int i = 0; i < comChannelMbeans.length; i++)
         {
            waitForComChannelState(comChannelMbeans[i], state, comChannelNames != null ? comChannelNames[i] : null,
                  serverConnection, oenContextName, timeout);
         }
      }
   }

   protected static void waitForComChannelState(final ComChannelMBean comChannelMbean, final ChannelState state,
         String comChannelName, MBeanServerConnection serverConnection, String oenContextName, long timeout)
   {
      timeout = timeout > 0 ? timeout : DEFAULT_TIMEOUT;

      try
      {
         ObjectName objectName = ObjectNameUtils.createObjectName("Comserver", oenContextName);

         new JmxNotificationThreadPauser(serverConnection, objectName, new OenLock())
         {
            @Override
            protected boolean wakeupCondition()
            {
               try
               {
                  return state.ordinal() == comChannelMbean.getChannelState();
               }
               catch (IOException e)
               {
                  // Print error but don't necessary fail the test yet.
                  e.printStackTrace();
                  return false;
               }
            }
         }.pause(timeout);

         int actualState = comChannelMbean.getChannelState();
         Assert.assertEquals("Comchannel [" + comChannelName + "] unexpected state: ", state.ordinal(), actualState);
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }
   }

   public void waitForProcessedCount(int expectedProcessedCount)
   {
      waitForProcessedCount(expectedProcessedCount, DEFAULT_TIMEOUT);
   }

   public void waitForProcessedCount(int expectedProcessedCount, long timeout)
   {
      waitForProcessedCount(comChannelMbeans, expectedProcessedCount, comChannelNames, serverConnection, oenContextName, timeout);
   }

   protected static void waitForProcessedCount(ComChannelMBean[] comChannelMbeans, int expectedProcessedCount,
         String[] comChannelNames, MBeanServerConnection serverConnection, String oenContextName, long timeout)
   {
      if (comChannelMbeans != null)
      {
         for (int i = 0; i < comChannelMbeans.length; i++)
         {
            waitForProcessedCount(comChannelMbeans[i], expectedProcessedCount, comChannelNames != null ? comChannelNames[i] : null,
                  serverConnection, oenContextName, timeout);
         }
      }
   }

   protected static int waitForProcessedCount(final ComChannelMBean comChannelMbean, final int expectedProcessedCount,
         String comChannelName, MBeanServerConnection serverConnection, String oenContextName, long timeout)
   {
      timeout = timeout > 0 ? timeout : DEFAULT_TIMEOUT;

      try
      {
         ObjectName objectName = ObjectNameUtils.createObjectName("Comserver", oenContextName);

         new JmxNotificationThreadPauser(serverConnection, objectName, new OenLock())
         {
            @Override
            public boolean checkForWakeup(Notification notification)
            {
               return "oen.message.processed".equals(notification.getType());
            }

            @Override
            protected boolean wakeupCondition()
            {
               int count;
               try
               {
                  count = comChannelMbean.getProcessedMessagesCount();
               }
               catch (IOException e)
               {
                  throw new RuntimeException(e);
               }
               return count >= expectedProcessedCount;
            }
         }.pause(timeout);

         int actualProcessedCount = comChannelMbean.getProcessedMessagesCount();
         Assert.assertTrue("Expected: " + expectedProcessedCount + ", Actual: " + actualProcessedCount,
               actualProcessedCount >= expectedProcessedCount);

         return actualProcessedCount;
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }
   }
}
