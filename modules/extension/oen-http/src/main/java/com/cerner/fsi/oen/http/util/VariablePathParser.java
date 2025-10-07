package com.cerner.fsi.oen.http.util;

import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Parses a variable path containing zero to many variable parameters
 * 
 * @author [System Integration]
 */
public class VariablePathParser
{
   public static final String SLASH_PATTERN = "[\\/\\\\]";
   private static final Pattern pathVariablePattern = Pattern.compile(SLASH_PATTERN + ":.*?((?=" + SLASH_PATTERN + ")|$)");
   
   private static final Logger log = LoggerFactory.getLogger(VariablePathParser.class);   
   
   private final List<String> pathParameters = new LinkedList<String>();

   private String pathPattern;
   private String wildcardMapping;

   /**
    * Constructor
    * 
    * @param path
    *           the path. May not be {@code null}
    */
   public VariablePathParser(String path)
   {
      parse(path);
   }

   private void parse(String path)
   {
      String firstParam = null;
      StringBuilder pathPatternBuilder = new StringBuilder();

      int index = 0;

      // Break the path into its components (variables and literal strings)
      List<PathComponent> pathComponents = getComponents(path);
      for (PathComponent component : pathComponents)
      {
         boolean islastComponent = ++index == pathComponents.size();
         if (component.isParameter)
         {
            if (firstParam == null)
            { // Keep track of the first parameter to build the wildcard mapping string
               firstParam = component.value;
            }
            pathParameters.add(component.value.replaceAll("[\\/\\\\:]", ""));

            if (!islastComponent || pathComponents.size() == 1)
            { // Add the separator along with a grouping capture for the parameter
               pathPatternBuilder.append(SLASH_PATTERN + "([^\\/\\\\]*?)");
            }
            else
            { // Since this is the last parameter we'll make it optional along with both separators
               pathPatternBuilder.append("(?:$|" + SLASH_PATTERN + ")($|[^\\/\\\\]*?)");
            }
            
            if (islastComponent)
            { // Add the optional trailing separator at the end
               pathPatternBuilder.append(SLASH_PATTERN + "?");
            }
         }
         else
         {
            if (!islastComponent)
            { // Since this is not the last component simply add the literal
               pathPatternBuilder.append(SLASH_PATTERN + Pattern.quote(component.value));
            }
            else
            { // This is the last component so we'll inject the escaped separator pattern if it exists in the string and if the
              // string ends with a separator we'll make it optional, otherwise, we'll add one optionally
               String remainingPathWithSlashPattern = component.value.replaceAll(SLASH_PATTERN,
                     StringEscapeUtils.escapeJava(SLASH_PATTERN));
               pathPatternBuilder.append(remainingPathWithSlashPattern);
               if (Pattern.matches(".*" + SLASH_PATTERN + "$", component.value))
               {
                  pathPatternBuilder.append("?");
               }
               else
               {
                  pathPatternBuilder.append(SLASH_PATTERN + "?");
               }
            }
         }
      }
      pathPattern = pathPatternBuilder.toString();
      
      int firstParamStartIndex = (firstParam != null) ? path.indexOf(firstParam) : -1;
      
      wildcardMapping = (firstParamStartIndex != -1 ? path.substring(0, firstParamStartIndex) + "/" : path);
      
      if(firstParamStartIndex > -1)
      {
         wildcardMapping = wildcardMapping + "*";
      }
   }

   private List<PathComponent> getComponents(String path)
   {
      if (log.isTraceEnabled())
      {
         log.trace("VariablePathParser.getComponents(String)");
         log.trace("[path= " + path + "]");
      }
      List<PathComponent> pathComponents = new LinkedList<PathComponent>();
      
      // Break the path into its parts looking for the existence of a variable parameter
      int lastEndOffset = 0;
      Matcher pathMatcher = pathVariablePattern.matcher(path);
      while (pathMatcher.find())
      {
         int startIndex = pathMatcher.start();
         if (startIndex >= 0)
         {
            if (startIndex - lastEndOffset > 0)
            { // Add the literal string between the start of this parameter and the end of the last one
               String literal = path.substring(lastEndOffset + 1, startIndex);
               pathComponents.add(new PathComponent(literal, false));
            }
            pathComponents.add(new PathComponent(pathMatcher.group(), true));
         }
         lastEndOffset = pathMatcher.end();
      }

      int pathLen = path.length();
      if (lastEndOffset < pathLen)
      {
         String remainingPath = path.substring(lastEndOffset, pathLen);
         if (!remainingPath.matches(SLASH_PATTERN) || pathComponents.isEmpty())
         { // Ignore an ending separator unless its the only thing in the path since we will always add one at the end
            pathComponents.add(new PathComponent(remainingPath, false));
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[pathComponents= " + pathComponents + "]");
      }
      return pathComponents;
   }
   
   /**
    * @return the variable parameters from the path. Will not be {@code null}
    */
   public List<String> getPathParameters()
   {
      return pathParameters;
   }

   /**
    * @return the pattern (regex) corresponding to the variable path. Will not be {@code null}
    */
   public String getPathPattern()
   {
      return pathPattern;
   }

   /**
    * @return the wildcard mapping relative to the first variable parameter in the path when available, otherwise, relative to the
    *         entire path. Will not be {@code null}
    */
   public String getWildcardMapping()
   {
      return wildcardMapping;
   }

   /**
    * A component within then path
    * 
    * @author [System Integration]
    */
   private static class PathComponent
   {
      private final String value;
      private final boolean isParameter;
      
      PathComponent(String value, boolean isParameter)
      {
         this.value = value;
         this.isParameter = isParameter;
      }

      @Override
      public String toString()
      {
         return "PathComponent [value=" + value + ", isParameter=" + isParameter + "]";
      }
   }
}
