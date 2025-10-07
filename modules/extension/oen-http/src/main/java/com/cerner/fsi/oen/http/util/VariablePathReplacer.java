package com.cerner.fsi.oen.http.util;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VariablePathReplacer
{
   public static final String SLASH_PATTERN = "[\\/\\\\]";

   private static final Pattern pathVariablePattern = Pattern.compile(SLASH_PATTERN + ":.*?((?=" + SLASH_PATTERN + ")|$)");

   private static final Pattern pathInlineVariablePattern = Pattern.compile("\\[:.*?((?=" + "\\]" + ")|$)");

   private final String path;

   public VariablePathReplacer(String path)
   {
      this.path = path;
   }

   public String replacePathVariables(Map<String, String> params)
   {
      String path = this.path;
      path = replacePathVariables(path, pathVariablePattern, params);
      path = replacePathVariables(path, pathInlineVariablePattern, params);
      return path;
   }

   private String replacePathVariables(String path, Pattern pattern, Map<String, String> params)
   {
      final boolean inline = pathInlineVariablePattern.equals(pattern);

      StringBuilder literalPathBuilder = new StringBuilder();

      int lastEndOffset = 0;
      Matcher pathMatcher = pattern.matcher(path);
      boolean match = false;
      while (pathMatcher.find())
      {
         match = true;

         int startIndex = pathMatcher.start();
         int endOffset = pathMatcher.end();

         if (startIndex >= 0)
         {
            if (startIndex - lastEndOffset > 0)
            {
               literalPathBuilder.append(path.substring(lastEndOffset, startIndex));
            }

            String variable;

            variable = pathMatcher.group().replaceAll("[\\[\\]\\/\\\\:]", "");

            String value = params.get(variable);

            if (value != null)
            {
               if (!inline)
               {
                  literalPathBuilder.append("/");
               }
               literalPathBuilder.append(value);
            }
         }

         lastEndOffset = endOffset;
      }

      if (inline && match)
      {
         lastEndOffset++;
      }

      final int pathLen = path.length();

      if (lastEndOffset < pathLen)
      {
         literalPathBuilder.append(path.substring(lastEndOffset, pathLen));
      }

      return literalPathBuilder.toString();
   }
}
