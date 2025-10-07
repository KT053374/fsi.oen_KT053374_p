package com.cerner.fsi.oen.main;

import com.cerner.fsi.oen.osgi.launcher.OenOsgiLauncher;

public class Main
{
   private static final String ARG_SERVER = "-server";

   private static final String ARG_RMI_PORT = "-rmiPort";

   private static final String ARG_JMX_SERVICE_URL = "-jmxServiceUrl";

   private static final String ARG_TYPE = "-type";

   private static final String ARG_CONSOLE = "-console";
   
   public static void main(String[] args) throws InterruptedException
   {
      processArgsAndLaunch(args);
      
      // TODO shutdown
      Thread.currentThread().join();
   }

   private static void processArgsAndLaunch(String[] args)
   {
      String serverName = null;
      String rmiPort = null;
      String jmxServiceUrl = null;
      String type = null;
      boolean console = false;

      for (int i = 0; i < args.length; i++)
      {
         String arg = args[i];
         String argValue = i + 1 < args.length ? args[i + 1] : null;

         if (ARG_SERVER.equals(arg))
         {
            serverName = argValue;
         }
         else if (ARG_RMI_PORT.equals(arg))
         {
            rmiPort = argValue;
         }
         else if (ARG_JMX_SERVICE_URL.equals(arg))
         {
            jmxServiceUrl = argValue;
         }
         else if (ARG_TYPE.equals(arg))
         {
            type = argValue;
         }
         else if (ARG_CONSOLE.equals(arg))
         {
            console = true;
         }
      }
      System.out.println("jmxServiceUrl: " + jmxServiceUrl);
      System.out.println("rmiPort: " + rmiPort);
      System.out.println("serverName: " + serverName);
      System.out.println("type: " + type);
      OenOsgiLauncher launcher = new OenOsgiLauncher(serverName, rmiPort, jmxServiceUrl, type);
      launcher.launch(console);
   }
}
