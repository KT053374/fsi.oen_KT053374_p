package com.cerner.fsi.oen.common.util;

import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;

public class OenTestUtils
{
   public static int findFreePort() throws IOException
   {
      ServerSocket server = new ServerSocket(0);
      int port = server.getLocalPort();
      server.close();
      System.err.println("TEST PORT: " + port);
      return port;
   }

   public static final int PRINT_BAR_LENGTH = 300;

   public static final char PRINT_BAR_CHAR = '#';

   public static void printBarErr()
   {
      printBarErr(PRINT_BAR_LENGTH);
   }

   public static void printBarErr(int ln)
   {
      printBar(System.err, ln);
   }

   public static void printBarOut()
   {
      printBarOut(PRINT_BAR_LENGTH);
   }

   public static void printBarOut(int ln)
   {
      printBar(System.out, ln);
   }

   public static void printBar(PrintStream s, int ln)
   {
      printBar(s, PRINT_BAR_CHAR, ln);
   }

   public static void printBar(PrintStream s, char c, int ln)
   {
      StringBuilder sb = new StringBuilder(ln);
      for (int i = 0; i < ln; i++)
         sb.append(c);
      s.println(sb);
   }
}
