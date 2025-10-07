package com.cerner.fsi.oen.plugin.step.esi;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Map;

import javax.security.auth.login.LoginException;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.common.esi.reply.status.ESIReplyStatusCode;
import com.cerner.fsi.common.esi.reply.status.ESIReplyStatusDetail;
import com.cerner.fsi.common.status.SiStatusSeverity;
import com.cerner.fsi.esi.communicator.ESICommunicator;
import com.cerner.fsi.esi.communicator.OEInfo;
import com.cerner.fsi.esi.communicator.SiESIMessage;
import com.cerner.fsi.oen.common.context.OenGlobalContext;
import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType.ValidDisplayType;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.millennium.common.MillenniumInfoImpl;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaderConstants;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.osgi.compat.jaas.LoginModuleOsgiCompatibilityWrapper;
import com.cerner.fsi.oen.plugin.step.core.GeneralProcessLevelTypeConversionException;
import com.cerner.fsi.oen.plugin.step.esi.i18n.OenEsiStepI18n;
import com.cerner.fsi.oen.queue.connection.ManagedQueueMessageHeaderConstants;
import com.cerner.security.enterprise.jaas.login.EnterpriseLoginModule;
import com.cerner.system.enterprise.client.DomainCallException;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;

@TypeDisplay(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.step.esi.display")
@TypeDescription(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.step.esi.description")
@HandledEventTypes(ProcessLevelEvent.class)
public class SendToEsiStep extends BaseStep
{
   private static final Logger log = LoggerFactory.getLogger(SendToEsiStep.class);

   public static final String DEFAULT_CHARSET = "UTF-8";

   @Property
   @PropertyDisplay(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.step.properties.esi.servicename.display")
   @PropertyDescription(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.step.properties.esi.servicename.description")
   @PropertyRequired(false)
   private String serviceName;

   @Property
   @PropertyDisplay(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.step.properties.esi.charset.display")
   @PropertyDescription(i18nClass = OenEsiStepI18n.class, i18nKey = "oen.step.properties.esi.charset.description")
   @PropertyDisplayType(ValidDisplayType.CHARSET)
   @PropertyRequired(false)
   private String charset = DEFAULT_CHARSET;

   private boolean isLoggedIn;

   private OsgiCompatibilityWrapper osgiCompatibilityWrapper;

   public SendToEsiStep()
   {
   }

   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException
   {
      login(event);
      Instance reply = sendToEsi(event);
      processReplyStatus(reply, event);
   }

   private synchronized void login(ProcessLevelEvent event) throws MillenniumLoginStepException
   {
      if (isLoggedIn)
      {
         return;
      }

      MillenniumInfoImpl millenniumInfo = event.getOenContext().getObject(MillenniumInfoImpl.class,
            MillenniumInfoImpl.MILLENNIUM_INFO_OBJECT_NAME);

      String domain = millenniumInfo.getValueForKey(MillenniumInfoImpl.MILLENNIUM_DOMAIN_NAME);
      String username = millenniumInfo.getValueForKey(MillenniumInfoImpl.MILLENNIUM_USER_NAME);
      String password = millenniumInfo.getValueForKey(MillenniumInfoImpl.MILLENNIUM_PASSWORD);

      if (domain == null)
      {
         throw new MillenniumLoginStepException(OenEsiStepI18n.get("oen.step.esi.missing_domain_name"), event.getMessageContext());
      }

      try
      {
         osgiCompatibilityWrapper = new OsgiCompatibilityWrapper(domain, username, password, serviceName);
         osgiCompatibilityWrapper.init();
      }
      catch (LoginException e)
      {
         throw new MillenniumLoginStepException(e, event.getMessageContext());
      }

      isLoggedIn = true;
   }

   private Instance sendToEsi(ProcessLevelEvent event) throws EsiServerCallException, GeneralProcessLevelTypeConversionException
   {
      FlowMessageContext messageContext = event.getMessageContext();
      MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      MessagePayload<?> messagePayload = messageContext.getMessagePayload();

      String payload;
      try
      {
         payload = messagePayload.getContent(String.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         throw new GeneralProcessLevelTypeConversionException(e, messageContext);
      }

      String messageId = messageContext.getId().toString();

      ESICommunicator esiCommunicator = osgiCompatibilityWrapper.communicator;

      OEInfo oeinfo = new OEInfo();

      Long queueIdLong = (Long) messageHeaders.get(ManagedQueueMessageHeaderConstants.MESSAGE_HEADER_QUEUE_QUEUE_ID);
      if (queueIdLong != null)
      {
         oeinfo.setQueueId(queueIdLong.doubleValue());
      }
      else
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenEsiStepI18n.get("oen.step.esi.err.no_queue_id", event));
         }
      }

      oeinfo.setMessageId(messageId);
      oeinfo.setInternalMessageIdent(messageId);
      oeinfo.setTxKey("");
      oeinfo.setEsiTxKey("");

      SiESIMessage.Format messageFormat = SiESIMessage.Format.valueOf((String) messageContext.getMessageHeaders().get(
            MessageHeaderConstants.MESSAGE_HEADER_MESSAGE_CLASS));

      SiESIMessage esiMessage = new SiESIMessage(messageFormat, charset, payload, oeinfo);

      Instance reply;
      try
      {
         reply = esiCommunicator.sendToJavaEsi(esiMessage, SiStatusSeverity.WARNING);
      }
      catch (DomainCallException dce)
      {
         throw new EsiServerCallException(dce, event.getMessageContext());
      }

      return reply;
   }

   private void processReplyStatus(Instance reply, ProcessLevelEvent event) throws BaseEsiStepException
   {
      final long replyStatus = reply.getLong(I_SystemIntegrationESI.Reply.STATUS);

      if (log.isDebugEnabled())
      {
         log.debug("[replyStatus = " + replyStatus + "]");
      }

      if (replyStatus == ESIReplyStatusCode.ESI_STAT_SUCCESS.getFlagValue())
      {
         // There is one case where if Invalid Contributor System is provided to ESI it will return success with detailed status
         // code that indicates failure.
         final long detailReplyStatus = reply.getLong(I_SystemIntegrationESI.Reply.STATUS_DETAIL);
         if (detailReplyStatus == ESIReplyStatusDetail.INVALID_CONTRIBUTOR_SYSTEM.getFlagValue())
         {
            throw new EsiInvalidContributorSystemException(
                  OenEsiStepI18n.get("oen.step.esi.err.invalid_contributor_system", event), event.getMessageContext());
         }

         if (log.isDebugEnabled())
         {
            log.debug("[eventId = ", formattedReplyEventId(reply) + "]");
         }
      }
      else if (replyStatus == ESIReplyStatusCode.ESI_STAT_WARNING.getFlagValue())
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenEsiStepI18n.get("oen.step.esi.err.warning", event, getStatusText(reply)));
         }
      }
      else if (replyStatus == ESIReplyStatusCode.ESI_STAT_RETRY.getFlagValue())
      {
         throw new EsiRequestResendException(OenEsiStepI18n.get("oen.step.esi.err.retry", event), event.getMessageContext());
      }
      else if (replyStatus == ESIReplyStatusCode.ESI_STAT_FAILURE.getFlagValue())
      {
         throw new EsiServerCallFailureException(OenEsiStepI18n.get("oen.step.esi.err.failure", event, getStatusText(reply)),
               event.getMessageContext());
      }
      else if (replyStatus == ESIReplyStatusCode.ESI_STAT_TERMINATE.getFlagValue())
      {
         throw new EsiRequestTerminateException(OenEsiStepI18n.get("oen.step.esi.err.terminate", event, getStatusText(reply)),
               event.getMessageContext());
      }
      else
      {
         throw new IllegalStateException();
      }
   }

   /**
    * Get the status text from the detail status list.
    * 
    * @param reply
    * @return String generated by putting together all status detail string from the ESI reply.
    */
   private String getStatusText(Instance reply)
   {
      StringBuilder strBuilder = new StringBuilder(100);
      strBuilder.append(reply.getString(I_SystemIntegrationESI.Reply.STATUS_TEXT));
      Sequence statusList = reply.getList(I_SystemIntegrationESI.Reply.STATUS_LIST);
      int detailStatusCount = statusList.size();
      Instance detailStatusInstance;
      for (int i = 0; i < detailStatusCount; i++)
      {
         detailStatusInstance = statusList.get(i);
         strBuilder.append(";");
         strBuilder.append(detailStatusInstance.getString(I_SystemIntegrationESI.Reply.STATUS_LIST_.STATUS_MESSAGE));
      }

      return strBuilder.toString();
   }

   private double getReplyEventId(Instance reply)
   {
      // Retrieve event_id from JSI server reply
      double eventId = -1;
      Sequence entityList = reply.getList(I_SystemIntegrationESI.Reply.ENTITY_LIST);
      for (int i = 0; i < entityList.size(); i++)
      {
         if (entityList.get(i).getString(I_SystemIntegrationESI.Reply.ENTITY_LIST_.TYPE).equals("EVENT_ID"))
         {
            eventId = entityList.get(i).getDouble(I_SystemIntegrationESI.Reply.ENTITY_LIST_.ID);
            break;
         }
      }

      return eventId;
   }

   private String formattedReplyEventId(Instance reply)
   {
      // Log out event_id
      NumberFormat df = new DecimalFormat("############.0");
      String buf = "" + df.format(getReplyEventId(reply));
      return buf;
   }

   public String getServiceName()
   {
      return serviceName;
   }

   public void setServiceName(String serviceName)
   {
      this.serviceName = serviceName;
   }

   public String getCharset()
   {
      return charset;
   }

   public void setCharset(String charset)
   {
      this.charset = charset;
   }

   private static class OsgiCompatibilityWrapper
   {
      OsgiCompatibleESICommunicator communicator;

      String username;

      String password;

      String domain;

      String serviceName;

      OsgiCompatibilityWrapper(String domain, String username, String password, String serviceName)
      {
         this.domain = domain;
         this.username = username;
         this.password = password;
         this.serviceName = serviceName;
      }

      void init() throws LoginException
      {
         final ClassLoader savedClassLoader = Thread.currentThread().getContextClassLoader();
         Thread.currentThread().setContextClassLoader(getClass().getClassLoader());

         try
         {
            // If EJS or any other logged in application is using the adapter there is no need for user name and password.
            if (username == null || password == null)
            {
               communicator = new OsgiCompatibleESICommunicator(domain);
            }
            else
            {
               communicator = new OsgiCompatibleESICommunicator(domain, username, password, serviceName);
            }
         }
         finally
         {
            Thread.currentThread().setContextClassLoader(savedClassLoader);
         }
      }

      private static class OsgiCompatibleESICommunicator extends ESICommunicator
      {
         static final String BUNDLE_CONTEXT_NAME = "oenEsiCommunicatorBundleContext";

         Bundle bundle;

         OsgiCompatibleESICommunicator(String domain, String user, String password, String serviceName) throws LoginException
         {
            super(domain, user, password, serviceName);
         }

         OsgiCompatibleESICommunicator(String domain)
         {
            super(domain);
         }

         @Override
         protected String getLoginModuleClass()
         {
            return LoginModuleOsgiCompatibilityWrapper.class.getName();
         }

         @Override
         protected Map<String, Object> getLoginOptions()
         {
            Map<String, Object> options = new HashMap<String, Object>(2);
            options.put(LoginModuleOsgiCompatibilityWrapper.PROPERTY_BUNDLE, getBundle());
            options.put(LoginModuleOsgiCompatibilityWrapper.PROPERTY_MODULE, EnterpriseLoginModule.class.getName());

            return options;
         }

         private Bundle getBundle()
         {
            if (bundle == null)
            {
               BundleContext bundleContext = OenGlobalContext.get().getObject(BundleContext.class, BUNDLE_CONTEXT_NAME);
               if (bundleContext == null)
               {
                  throw new IllegalStateException();
               }

               bundle = bundleContext.getBundle();
            }

            return bundle;
         }
      }
   }
}
