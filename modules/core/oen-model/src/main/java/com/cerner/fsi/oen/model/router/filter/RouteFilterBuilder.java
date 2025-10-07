/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.router.filter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class RouteFilterBuilder
{
   private static final Pattern filterSyntaxPattern = Pattern.compile("\\s*([\\w\\d]+)\\s*\\{\\s*(not)?\\s*([\\w\\d]+)\\s*(=\\s*([\\w\\d\\s]+))?\\}");

   private static final String FILTER_NAME_CONNECTION = "conn";

   private static final String FILTER_NAME_CHANNEL = "chann";

   public static RouteFilter createRouteFilter(final String filterCommand) throws RouteFilterSyntaxException
   {
      final Matcher matcher = filterSyntaxPattern.matcher(filterCommand);

      if (!matcher.matches())
      {
         throw new RouteFilterSyntaxException();
      }

      final int count = matcher.groupCount();
      int group = 1;

      final String filterName = matcher.group(group);

      group++;

      final boolean is = !"not".equalsIgnoreCase(matcher.group(group));

      group++;

      String parameterKey = matcher.group(group);

      group++;

      String parameterValue = matcher.group(group);
      if (parameterValue == null)
      {
         parameterValue = parameterKey;
         parameterKey = null;
      }

      final RouteFilter routeFilter;

      if (FILTER_NAME_CONNECTION.equals(filterName))
      {
         routeFilter = new ConnectionTypeRouteFilter(filterCommand, is, parameterValue);
      }
      else if (FILTER_NAME_CHANNEL.equals(filterName))
      {
         routeFilter = new ChannelTypeRouteFilter(filterCommand, is, parameterValue);
      }
      else
      {
         throw new RouteFilterSyntaxException();
      }

      return routeFilter;
   }

   @SuppressWarnings("serial")
   public static class RouteFilterSyntaxException extends Exception
   {
      public RouteFilterSyntaxException()
      {
         super();
      }

      public RouteFilterSyntaxException(String message)
      {
         super(message);
      }
   }
}
