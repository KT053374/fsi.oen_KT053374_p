package com.cerner.fsi.oen.common.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

public class LaunchParametersUtil
{
   public static String toString(Map<String, String> launchParametersMap)
   {
      if (launchParametersMap == null || launchParametersMap.size() == 0)
      {
         return "";
      }

      StringBuilder launchParametersString = new StringBuilder();

      Set<Entry<String, String>> paramEntries = launchParametersMap.entrySet();
      int i = 0;
      for (Entry<String, String> paramEntry : paramEntries)
      {
         launchParametersString.append(paramEntry.getKey());
         launchParametersString.append("=");
         launchParametersString.append(paramEntry.getValue());

         if (++i < paramEntries.size())
            launchParametersString.append(";");
      }

      return launchParametersString.toString();
   }

   public static Map<String, String> toMap(String launchParameters)
   {
      if (launchParameters == null)
      {
         return new HashMap<String, String>(0);
      }

      String[] paramEntries = launchParameters.split(";");
      Map<String, String> launchParametersMap = new HashMap<String, String>(paramEntries.length);

      for (String paramEntry : paramEntries)
      {
         int keyIndex = paramEntry.indexOf("=");
         if (keyIndex > 0)
         {
            String key = paramEntry.substring(0, keyIndex);

            if (paramEntry.length() > keyIndex + 1)
            {
               String value = paramEntry.substring(keyIndex + 1);
               launchParametersMap.put(key, value);
            }
            else
            {
               launchParametersMap.put(key, null);
            }
         }
      }

      return launchParametersMap;
   }

   public static String mergeJvmArgs(String oldJvmArgs, String newJvmArgs)
   {
      if (oldJvmArgs == null)
      {
         return newJvmArgs;
      }

      if (newJvmArgs == null)
      {
         return oldJvmArgs;
      }

      SortedMap<String, String> mergedJvmArgs = new TreeMap<String, String>();

      mergeJvmArgs0(mergedJvmArgs, oldJvmArgs);
      mergeJvmArgs0(mergedJvmArgs, newJvmArgs);

      StringBuilder mergedJvmArgsString = new StringBuilder();

      for (Entry<String, String> mergedArgEntry : mergedJvmArgs.entrySet())
      {
         String key = mergedArgEntry.getKey();
         String value = mergedArgEntry.getValue();

         mergedJvmArgsString.append(key);
         if (value != null)
         {
            mergedJvmArgsString.append(value);
         }
         mergedJvmArgsString.append(" ");
      }

      // Remove trailing space.
      if (' ' == mergedJvmArgsString.charAt(mergedJvmArgsString.length() - 1))
      {
         mergedJvmArgsString.deleteCharAt(mergedJvmArgsString.length() - 1);
      }

      return mergedJvmArgsString.toString();
   }

   private static void mergeJvmArgs0(Map<String, String> mergedJvmArgs, String jvmArgs)
   {
      String[] argsSplit = jvmArgs.split("\\s");
      for (String arg : argsSplit)
      {
         String[] argNvPair = arg.split("=", 2);

         // Arg follows a -[X|D|XX:]key=value format
         if (argNvPair.length == 2)
         {
            mergedJvmArgs.put(argNvPair[0], "=" + argNvPair[1]);
         }
         // Arg follows a -[XX:[+|-]]key format
         else if (argNvPair[0].startsWith("-XX:+") || argNvPair[0].startsWith("-XX:-"))
         {
            String key = argNvPair[0].substring(5);

            // Remove old -XX:+key or -XX:-key if either exists.
            mergedJvmArgs.remove("-XX:+" + key);
            mergedJvmArgs.remove("-XX:-" + key);

            mergedJvmArgs.put(argNvPair[0], null);
         }
         // Arg follows a -X nonstandard format.
         else if (argNvPair[0].startsWith("-X"))
         {
            // The boundary between key and value may be a :.
            argNvPair = argNvPair[0].split(":", 2);

            if (argNvPair.length == 2)
            {
               mergedJvmArgs.put(argNvPair[0], ":" + argNvPair[1]);
            }
            // Arg follows a -X[yy]value format, where yy is exactly a two-letter key and value
            // begins with a number.
            else if (argNvPair[0].length() > 4)
            {
               String key = argNvPair[0].substring(2, 4);
               String value = argNvPair[0].substring(4);

               if (Character.isDigit(value.charAt(0)))
               {
                  mergedJvmArgs.put("-X" + key, value);
               }
               else
               {
                  mergedJvmArgs.put(argNvPair[0], null);
               }
            }
            else
            {
               mergedJvmArgs.put(argNvPair[0], null);
            }
         }
         else
         {
            mergedJvmArgs.put(argNvPair[0], null);
         }
      }
   }
}
