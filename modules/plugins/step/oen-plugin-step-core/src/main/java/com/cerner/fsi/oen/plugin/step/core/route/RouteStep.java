package com.cerner.fsi.oen.plugin.step.core.route;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.message.model.Message;
import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType.ValidDisplayType;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.router.RouteException;
import com.cerner.fsi.oen.model.router.RouteList;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.router.RouterProperties;
import com.cerner.fsi.oen.model.router.filter.RouteFilter;
import com.cerner.fsi.oen.model.router.filter.RouteFilterBuilder;
import com.cerner.fsi.oen.model.router.filter.RouteFilterBuilder.RouteFilterSyntaxException;
import com.cerner.fsi.oen.model.router.filter.RouteFilterException;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;
import com.cerner.fsi.oen.plugin.step.core.script.BaseScriptStep;
import com.cerner.fsi.oen.script.ScriptException;
import com.cerner.fsi.oen.script.compiler.Script;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

@HandledEventTypes(ProcessLevelEvent.class)
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.routestep.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.routestep.description")
public class RouteStep extends BaseScriptStep implements RouteMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(RouteStep.class);

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.display")
   @PropertyDisplayType(ValidDisplayType.SCRIPT)
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.scriptname.description")
   @PropertyRecommended
   private volatile String scriptName;

   @Property
   @PropertyDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.filters.display")
   @PropertyDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.step.properties.base.filters.description")
   @PropertyRecommended
   private volatile List<String> filters;

   protected static final String REQUEST_PARAMETER_NAME = "oen_route";

   public RouteStep()
   {
   }

   public RouteStep(String scriptName, List<String> filters)
   {
      this.scriptName = scriptName;
      this.filters = filters;
   }

   protected void handleEvent(final ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      final FlowMessageContext messageContext = event.getMessageContext();
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final ComChannel channel = messageContext.getComChannel();
      final Router<?> router = channel.getRouter();

      if (router == null)
      {
         RouteException re = new RouteException(messageContext);
         re.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
         throw re;
      }

      if (messageContext.isSkipped())
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenCoreStepI18n.get("oen.step.route.err.skip_message", event, messageContext));
         }

         return;
      }

      List<RouteFilter> routeFilters = new LinkedList<RouteFilter>();

      List<String> filters = getFilters(messageHeaders);
      if (filters != null)
      {
         for (String filter : filters)
         {
            try
            {
               routeFilters.add(RouteFilterBuilder.createRouteFilter(filter));
            }
            catch (RouteFilterSyntaxException e)
            {
               if (log.isErrorEnabled())
               {
                  log.error("", e);
               }
            }
         }
      }

      final RouteList routeList = messageContext.getRouteList();
      routeList.reset();

      // Prepare scripting filter
      final String scriptName = getScriptName(event, messageHeaders, router.getRouterProperties());
      if (scriptName == null)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCoreStepI18n.get("oen.step.route.no_script", event));
         }
      }
      else
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCoreStepI18n.get("oen.step.route.script", event, scriptName, routeList));
         }

         final OenRoute oenRoute = new OenRoute();

         try
         {
            oenRoute.raw_msg = messageContext.getMessagePayload().getContent(String.class);
            oenRoute.obj_msg = messageContext.getMessagePayload().getContent(Message.class);
         }
         catch (UnsupportedTypeConversionException e)
         {
            throw new GeneralProcessLevelTypeConversionException(e, messageContext);
         }

         oenRoute.route_list = routeList;

         final Map<String, Object> parameters = new HashMap<String, Object>(1);
         parameters.put(REQUEST_PARAMETER_NAME, oenRoute);

         final RouteFilter scriptRouteFilter = new RouteFilter()
         {
            public void filterRouteList(RouteList routeList) throws RouteFilterScriptException
            {
               try
               {
                  Script script = getScriptLoader(event.getOenContext()).loadScript(scriptName);
                  script.run(parameters);
               }
               catch (ScriptException e)
               {
                  throw new RouteFilterScriptException(e);
               }

               if (log.isDebugEnabled())
               {
                  log.debug(OenCoreStepI18n.get("oen.step.route.script.complete", event, oenRoute.route_list));
               }
            }
         };

         // Script filter should be applied last, after all other filters are applied.
         routeFilters.add(scriptRouteFilter);
      }

      // Clear the routing headers before routing so they aren't sent.
      messageHeaders.clear(MESSAGE_HEADER_ROUTE_FILTERS);
      messageHeaders.clear(MESSAGE_HEADER_ROUTE_SCRIPT);
      
      //Clear all the message level exception before routing the message to destination
      getStepManager(event).getEventProcessingContext().getExceptionHistory().clearMessageLevelExceptions();

      // Perform routing
      try
      {
         router.route(messageContext, routeFilters.toArray(new RouteFilter[0]));
      }
      catch (RouteException e)
      {
         // Remember the filters and the script name used if the routing failed.
         messageHeaders.set(MESSAGE_HEADER_ROUTE_FILTERS, filters != null ? filters.toArray(new String[0]) : null);
         messageHeaders.set(MESSAGE_HEADER_ROUTE_SCRIPT, scriptName);

         // If the route script caused an exception, extract it from the route exception and throw
         // as a separate type of exception.
         Throwable cause = e.getCause();
         if (cause instanceof RouteFilterException)
         {
            cause = cause.getCause();
            if (cause instanceof RouteFilterScriptException)
            {
               throw new RouteScriptException((Exception) cause, messageContext);
            }
         }

         throw e;
      }
   }

   private synchronized String getScriptName(OpenEngineEvent event, MessageHeaders messageHeaders, RouterProperties routerProperties)
   {
      String scriptName = (String) messageHeaders.get(MESSAGE_HEADER_ROUTE_SCRIPT);
      if (scriptName != null)
      {
         return scriptName;
      }

      String defaultScriptName = routerProperties.getDefaultRouteScript();
      if (defaultScriptName != null)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCoreStepI18n.get("oen.step.route.default_script", event));
         }

         return defaultScriptName;
      }

      return this.scriptName;
   }

   public String getScriptName()
   {
      return scriptName;
   }

   public void setScriptName(String scriptName)
   {
      this.scriptName = scriptName;
   }

   private synchronized List<String> getFilters(MessageHeaders messageHeaders)
   {
      String[] filters = (String[]) messageHeaders.get(MESSAGE_HEADER_ROUTE_FILTERS);
      if (filters != null)
      {
         return new ArrayList<String>(Arrays.asList(filters));
      }

      return this.filters;
   }

   public List<String> getFilters()
   {
      return filters;
   }

   public void setFilters(List<String> filters)
   {
      this.filters = filters;
   }

   private static class OenRoute
   {
      @SuppressWarnings("unused")
      public String raw_msg;

      @SuppressWarnings("unused")
      public Message obj_msg;

      public RouteList route_list;
   }

   @SuppressWarnings("serial")
   private static class RouteFilterScriptException extends RouteFilterException
   {
      public RouteFilterScriptException(Throwable cause)
      {
         super(cause);
      }
   }
}
