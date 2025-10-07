/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.query;

import java.util.Calendar;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.common.codes.uid.CodeUIDAssistant;
import com.cerner.fsi.common.constants.datamap.SiCodeSetEnum;
import com.cerner.fsi.common.constants.query.SiQueryPersonReltnQueryStatusEnum;
import com.cerner.fsi.common.dataaccess.SiQueryPersonReltnAccessManager;
import com.cerner.fsi.common.dataaccess.object.SiQueryPersonReltn;
import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.millennium.common.MillenniumSupport;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3Constants;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3Protocol;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryConstants;
import com.cerner.fsi.oen.plugin.step.hl7v3.query.Hl7v3QueryMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.XdsMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.metadata.XdsMetadataException;
import com.cerner.fsi.oen.plugin.step.xds.pix.XdsPixManagerQueryResponseProcessedEvent;
import com.cerner.fsi.oen.plugin.step.xds.protocol.XdsProtocol;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.mid.core.ContributorSystemMID;
import com.cerner.mid.person.PersonMID;
import com.cerner.system.code.Code;
import com.cerner.system.code.CodeUID;
import com.cerner.system.util.ImmutableDate;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ ProcessLevelEvent.class, MessageLevelEvent.class })
public class XdsUpdateQueryStatusStep extends BaseStep implements XdsMessageHeaderConstants, XdsEbXmlSchemaConstants,
      Hl7v3QueryMessageHeaderConstants, Hl7v3QueryConstants, Hl7v3Constants
{
   private static final Logger log = LoggerFactory.getLogger(XdsUpdateQueryStatusStep.class);

   private final MillenniumSupport millenniumSupport = new MillenniumSupport();

   private volatile TimeZoneRetriever timeZoneRetriever;

   private volatile SiQueryPersonReltnAccessManager siQueryPersonReltnAccessManager;

   public XdsUpdateQueryStatusStep()
   {
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateQueryStatus(event, event.getMessageContext());
   }

   protected void handleEvent(MessageLevelEvent event) throws OpenEngineException, InterruptedException
   {
      updateQueryStatus(event, event.getMessageContext());
   }

   private void updateQueryStatus(final OpenEngineEvent event, final MessageContext messageContext)
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final SiQueryPersonReltnAccessManager siQueryPersonReltnAccessManager = getSiQueryPersonReltnAccessManager(event);

      final String domain = millenniumSupport.getDomain(event.getOenContext());

      final Number siQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_SI_XDOC_QUERY_PERSON_RELTN_ID);
      if (siQueryPersonReltnId == null)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[siQueryPersonReltnId == null]");
         }
         return;
      }

      final Number contributorSystemCd = (Number) messageHeaders.getRequired(MESSAGE_HEADER_CONTRIBUTOR_SYSTEM_CODE);
      final Number personId = (Number) messageHeaders.getRequired(MESSAGE_HEADER_PERSON_ID);
      Number childSiQueryPersonReltnId = (Number) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_CHILD_SI_XDOC_QUERY_PERSON_RELTN_ID);
      final String queryName = (String) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_QUERY_NAME);

      final AckMessageContext ackMessageContext = getAck(messageContext);

      if (log.isDebugEnabled())
      {
         log.debug("[siQueryPersonReltnId = " + siQueryPersonReltnId + "], [contributorSystemCd = " + contributorSystemCd
               + "], [personId = " + personId + "], [childSiQueryPersonReltnId = " + childSiQueryPersonReltnId + "], [queryName = "
               + queryName + "], [ackMessageContext = " + ackMessageContext + "]");
      }

      // Not a response.
      if (ackMessageContext == null)
      {
         Number messageLogId = (Number) messageContext.getMessageHeaders().get(
               AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);

         if (log.isDebugEnabled())
         {
            log.debug("[messageLogId = " + messageLogId + "]");
         }

         if (childSiQueryPersonReltnId == null)
         {
            // Initialize child query row.
            if (queryName != null)
            {
               // If status is success, then status is just querying since the row is being initialized.
               SiQueryPersonReltnQueryStatusEnum status = mapOpenEngineEventToQueryStatus(event);
               status = status.equals(SiQueryPersonReltnQueryStatusEnum.SUCCESS) ? SiQueryPersonReltnQueryStatusEnum.QUERYING
                     : status;

               SiQueryPersonReltn siQueryPersonReltn = new SiQueryPersonReltn(ContributorSystemMID.create(domain,
                     contributorSystemCd.longValue()), PersonMID.create(domain, personId.longValue()));
               siQueryPersonReltn.setSiParentXDocQueryPersonReltnId(siQueryPersonReltnId.longValue());

               String messageType = buildMessageType(queryName, messageHeaders);
               siQueryPersonReltn.setMessageType(messageType);

               siQueryPersonReltn.setQueryStartDate(new ImmutableDate(Calendar.getInstance(
                     getTimeZoneRetriever(event).getTimeZone()).getTimeInMillis()));
               siQueryPersonReltn.setQueryStatusCode(getQueryStatusCodeUID(event, status.getCdfMeaning()));
               siQueryPersonReltn.setSiMessageLogId(messageLogId != null ? messageLogId.longValue() : 0);

               childSiQueryPersonReltnId = siQueryPersonReltnAccessManager.writeChildSiQueryPersonReltn(siQueryPersonReltn);

               if (log.isDebugEnabled())
               {
                  log.debug("[childSiQueryPersonReltnId = " + childSiQueryPersonReltnId + "]");
               }

               messageHeaders.set(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_XDS_CHILD_SI_XDOC_QUERY_PERSON_RELTN_ID,
                     childSiQueryPersonReltnId);
            }
            // Update parent query row.
            else
            {
               SiQueryPersonReltnQueryStatusEnum status = mapOpenEngineEventToQueryStatus(event);
               status = resolveParentQueryStatusWithChildQueryStatuses(event, status, siQueryPersonReltnId);

               siQueryPersonReltnAccessManager.updateSiQueryPersonReltnStatus(siQueryPersonReltnId.longValue(),
                     getQueryStatusCodeUID(event, status.getCdfMeaning()), 0);
            }
         }
         // Update existing child row with message log id if it's available now.
         else if (messageLogId != null)
         {
            siQueryPersonReltnAccessManager.updateSiQueryPersonReltnMessageLogId(childSiQueryPersonReltnId.longValue(),
                  messageLogId.longValue());
         }
      }
      // Update child row with response info.
      else if (childSiQueryPersonReltnId != null)
      {
         SiQueryPersonReltnQueryStatusEnum status = mapResponseToQueryStatus(event, ackMessageContext);

         Number ackMessageLogId = (Number) ackMessageContext.getMessageHeaders().get(
               AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID);

         siQueryPersonReltnAccessManager.updateSiQueryPersonReltnStatus(childSiQueryPersonReltnId.longValue(),
               getQueryStatusCodeUID(event, status.getCdfMeaning()), ackMessageLogId != null ? ackMessageLogId.longValue() : 0);
      }
   }

   private static AckMessageContext getAck(MessageContext messageContext)
   {
      AckMessageContext ack = null;

      if (messageContext instanceof AckMessageContext)
      {
         ack = (AckMessageContext) messageContext;
      }
      else if (messageContext instanceof DestinationMessageContext)
      {
         ack = ((DestinationMessageContext) messageContext).getAckMessageContext();
      }

      return ack;
   }

   private static String buildMessageType(String queryName, MessageHeaders messageHeaders)
   {
      assert queryName != null;

      // Also show the return type for EBXML queries.
      String returnType = (String) messageHeaders.get(EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_RETURN_TYPE);

      return queryName + (returnType != null ? "(" + returnType + ")" : "");
   }

   private synchronized SiQueryPersonReltnAccessManager getSiQueryPersonReltnAccessManager(OpenEngineEvent event)
   {
      if (siQueryPersonReltnAccessManager == null)
      {
         siQueryPersonReltnAccessManager = SiQueryPersonReltnAccessManager.getManager(millenniumSupport.getDomain(event.getOenContext()));
      }
      return siQueryPersonReltnAccessManager;
   }

   private CodeUID getQueryStatusCodeUID(OpenEngineEvent event, String cdfMeaning)
   {
      Code responseCode = millenniumSupport.getCodeSet(event.getOenContext(), SiCodeSetEnum.QueryStatusCode_4002658.getCodeSet())
            .getCode(cdfMeaning);
      if (responseCode == null)
      {
         throw new IllegalStateException(OenXdsStepI18n.get("oen.step.xds.update_query_status.err.no_response_code",
               millenniumSupport.getDomain(event.getOenContext()), cdfMeaning));
      }
      return CodeUIDAssistant.newCodeUID(millenniumSupport.getDomain(event.getOenContext()), responseCode.getValueAsLong());
   }

   private static SiQueryPersonReltnQueryStatusEnum mapResponseToQueryStatus(OpenEngineEvent event, MessageContext messageContext)
   {
      if (event instanceof AcknowledgmentReceivedEvent || event instanceof XdsPixManagerQueryResponseProcessedEvent)
      {
         return mapAckResponseToQueryStatus(messageContext);
      }
      else
      {
         return mapOpenEngineEventToQueryStatus(event);
      }
   }

   private static SiQueryPersonReltnQueryStatusEnum mapAckResponseToQueryStatus(MessageContext ackMessageContext)
   {
      final MessageHeaders messageHeaders = ackMessageContext.getMessageHeaders();
      final String applicationProtocolName = ackMessageContext.getEndpoint().getActiveProtocol().getApplicationProtocolName();

      String queryResponse;

      if (XdsProtocol.DEFAULT_APPLICATION_PROTOCOL_NAME.equals(applicationProtocolName))
      {
         queryResponse = (String) messageHeaders.get(MESSAGE_HEADER_EBXML_RESPONSE_STATUS);
         return mapEbXmlResponseToQueryStatus(queryResponse);
      }
      else if (Hl7v3Protocol.DEFAULT_APPLICATION_PROTOCOL_NAME.equals(applicationProtocolName))
      {
         queryResponse = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_QUERY_RESPONSE_CODE);
         return mapHl7v3ResponseToQueryStatus(queryResponse);
      }
      else
      {
         throw new IllegalStateException();
      }
   }

   private static SiQueryPersonReltnQueryStatusEnum mapEbXmlResponseToQueryStatus(String queryResponse)
   {
      SiQueryPersonReltnQueryStatusEnum status;

      if (RESPONSE_STATUS_TYPE_SUCCESS.equals(queryResponse))
      {
         status = SiQueryPersonReltnQueryStatusEnum.SUCCESS;
      }
      else if (RESPONSE_STATUS_TYPE_PARTIAL_SUCCESS.equals(queryResponse))
      {
         status = SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS;
      }
      else
      {
         status = SiQueryPersonReltnQueryStatusEnum.FAILURE;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[status = " + status + "]");
      }

      return status;
   }

   private static SiQueryPersonReltnQueryStatusEnum mapHl7v3ResponseToQueryStatus(String queryResponse)
   {
      SiQueryPersonReltnQueryStatusEnum status;

      if (QUERY_RESPONSE_CODE_OK.equals(queryResponse))
      {
         status = SiQueryPersonReltnQueryStatusEnum.SUCCESS;
      }
      else
      {
         status = SiQueryPersonReltnQueryStatusEnum.FAILURE;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[status = " + status + "]");
      }

      return status;
   }

   private static SiQueryPersonReltnQueryStatusEnum mapOpenEngineEventToQueryStatus(OpenEngineEvent event)
   {
      SiQueryPersonReltnQueryStatusEnum status;

      if (!(event instanceof OpenEngineException))
      {
         status = SiQueryPersonReltnQueryStatusEnum.SUCCESS;
      }
      // Some document entries may fail, others succeed.
      else if (event instanceof XdsMetadataException)
      {
         status = SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS;
      }
      else
      {
         status = SiQueryPersonReltnQueryStatusEnum.FAILURE;
      }

      if (log.isTraceEnabled())
      {
         log.trace("[status = " + status + "]");
      }

      return status;
   }

   private SiQueryPersonReltnQueryStatusEnum resolveParentQueryStatusWithChildQueryStatuses(OpenEngineEvent event,
         SiQueryPersonReltnQueryStatusEnum unresolvedParentStatus, Number parentSiQueryPersonReltnId)
   {
      SiQueryPersonReltnQueryStatusEnum resolvedParentStatus = unresolvedParentStatus;

      // An initial failure cannot be changed to any other status.
      if (SiQueryPersonReltnQueryStatusEnum.FAILURE.equals(resolvedParentStatus))
      {
         return resolvedParentStatus;
      }

      SiQueryPersonReltnAccessManager siQueryPersonReltnAccessManager = getSiQueryPersonReltnAccessManager(event);

      List<SiQueryPersonReltn> relatedQueries = siQueryPersonReltnAccessManager.loadAllRelatedSiQueryPersonReltns(
            parentSiQueryPersonReltnId.longValue(), null);

      boolean failedByChildQuery = false;

      for (SiQueryPersonReltn relatedQuery : relatedQueries)
      {
         Code relatedQueryCode = millenniumSupport.getCodeSystem(event.getOenContext()).getCode(
               relatedQuery.getQueryStatusCode().getValue());

         // Related query is a parent query.
         if (relatedQuery.getSiParentXDocQueryPersonReltnId() == 0)
         {
            if (SiQueryPersonReltnQueryStatusEnum.FAILURE.getCdfMeaning().equals(relatedQueryCode.getMeaning()))
            {
               resolvedParentStatus = SiQueryPersonReltnQueryStatusEnum.FAILURE;
               break; // Failed status on existing parent query cannot be changed.
            }
            else if (SiQueryPersonReltnQueryStatusEnum.SUCCESS.equals(resolvedParentStatus)
                  && SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS.getCdfMeaning().equals(relatedQueryCode.getMeaning()))
            {
               // Down-grade the status to partial success, but could be down-graded further to failed by a child query.
               resolvedParentStatus = SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS;
            }
         }
         // Related query is a child query.
         else
         {
            // Partial success status is the result of either down-grading from success status or upgrading when a success/partial
            // success status is found on a child query after finding a failure on a child query.
            if (SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS.getCdfMeaning().equals(relatedQueryCode.getMeaning())
                  || (failedByChildQuery && SiQueryPersonReltnQueryStatusEnum.SUCCESS.getCdfMeaning().equals(
                        relatedQueryCode.getMeaning())))
            {
               resolvedParentStatus = SiQueryPersonReltnQueryStatusEnum.PARTSUCCESS;
            }
            // Success status can be down-graded to failure by a child query once, but can be re-upgraded to partial success by
            // another child query.
            else if (!failedByChildQuery
                  && SiQueryPersonReltnQueryStatusEnum.FAILURE.getCdfMeaning().equals(relatedQueryCode.getMeaning()))
            {
               resolvedParentStatus = SiQueryPersonReltnQueryStatusEnum.FAILURE;
               failedByChildQuery = true;
            }
         }
      }

      return resolvedParentStatus;
   }

   private TimeZoneRetriever getTimeZoneRetriever(OpenEngineEvent event)
   {
      if (timeZoneRetriever == null)
      {
         timeZoneRetriever = event.getOenContext().getObject(TimeZoneRetriever.class, TimeZoneRetriever.TIME_ZONE_RETRIEVER_NAME);
      }
      return timeZoneRetriever;
   }
}
