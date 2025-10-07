package com.cerner.fsi.oen.plugin.step.hl7v3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.UUID;

import org.hl7.v3.CS;
import org.hl7.v3.CommunicationFunctionType;
import org.hl7.v3.ControlActProcess;
import org.hl7.v3.EntityClassDevice;
import org.hl7.v3.II;
import org.hl7.v3.MCCIMT000100UV01Agent;
import org.hl7.v3.MCCIMT000100UV01Device;
import org.hl7.v3.MCCIMT000100UV01Organization;
import org.hl7.v3.MCCIMT000100UV01Receiver;
import org.hl7.v3.MCCIMT000100UV01Sender;
import org.hl7.v3.Message;
import org.hl7.v3.MessageRequest;
import org.hl7.v3.ObjectFactory;
import org.hl7.v3.TEL;
import org.hl7.v3.TS;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.connection.webservice.client.WebserviceClientConnectionAdapter;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@HandledEventTypes({ ProcessLevelEvent.class })
public class Hl7v3DefineInteractionStep extends BaseStep implements Hl7v3MessageHeaderConstants, Hl7v3Constants
{
   private static final ObjectFactory hl7v3ObjectFactory = new ObjectFactory();

   private static final DateTimeFormatter DATE_TM_FORMATTER = DateTimeFormat.forPattern("yyyyMMddHHmmss");

   private volatile TimeZoneRetriever timeZoneRetriever;

   @Property
   private volatile String interaction;

   @Property
   private volatile String processingCode = "P";

   @Property
   private volatile String processingModeCode = "T";

   @Property
   private volatile String acceptAckCode = "AL";

   @Property
   private volatile List<String> receiverDeviceRoots;

   @Property
   private volatile List<String> receiverDeviceAgentRoots;

   @Property
   private volatile List<String> receiverDeviceTelecoms;

   @Property
   private volatile boolean dynamicReceiverDeviceTelecoms = true;

   @Property
   private volatile String senderDeviceRoot;

   @Property
   private volatile String senderDeviceAgentRoot;

   public Hl7v3DefineInteractionStep()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.step.BaseStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)
    */
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      defineHl7v3Interaction(event, event.getMessageContext());
   }

   private void defineHl7v3Interaction(final OpenEngineEvent event, final FlowMessageContext messageContext)
         throws GeneralProcessLevelException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();
      final String interaction = getInteraction();

      Message<? extends ControlActProcess> hl7Message = createHl7Message(event, messageContext, interaction);

      messageHeaders.set(MESSAGE_HEADER_HL7V3_MESSAGE, hl7Message);
      messageHeaders.set(MESSAGE_HEADER_HL7V3_INTERACTION, interaction);
   }

   @SuppressWarnings("unchecked")
   private Message<? extends ControlActProcess> createHl7Message(final OpenEngineEvent event,
         final FlowMessageContext messageContext, final String interaction) throws GeneralProcessLevelException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final MessageRequest<? extends ControlActProcess> hl7Message;
      try
      {
         hl7Message = (MessageRequest<? extends ControlActProcess>) hl7v3ObjectFactory.getClass()
               .getMethod("create" + Hl7v3StringUtils.convertArtifactIdentiferToSchemaName(interaction))
               .invoke(hl7v3ObjectFactory);
      }
      catch (Exception e)
      {
         throw new GeneralProcessLevelException(e, messageContext);
      }

      // <id>

      final II id = hl7v3ObjectFactory.createII();
      id.setRoot(UUID.randomUUID().toString());

      hl7Message.setId(id);

      // </id>

      // <creationTime>

      final Calendar currentTimeCalendar = Calendar.getInstance(getTimeZoneRetriever(event).getTimeZone());
      final TS creationTime = hl7v3ObjectFactory.createTS();
      creationTime.setValue(convertDateToDtmUtc(currentTimeCalendar.getTime(), currentTimeCalendar.getTimeZone()));
      hl7Message.setCreationTime(creationTime);

      // </creationTime>

      // <interactionId>

      final II interactionId = hl7v3ObjectFactory.createII();
      interactionId.setRoot(HL7V3_CODE_SYSTEM_OID);
      interactionId.setExtension(interaction);

      hl7Message.setInteractionId(interactionId);

      // </interactionId>

      // <processingCode>

      final String processingCode = getProcessingCode(messageHeaders);
      if (processingCode != null)
      {
         final CS processingCodeCs = hl7v3ObjectFactory.createCS();
         processingCodeCs.setCode(processingCode);

         hl7Message.setProcessingCode(processingCodeCs);
      }

      // </processingCode>

      // <processingModeCode>

      final String processingModeCode = getProcessingModeCode(messageHeaders);
      if (processingModeCode != null)
      {
         final CS processingModeCodeCs = hl7v3ObjectFactory.createCS();
         processingModeCodeCs.setCode(processingModeCode);

         hl7Message.setProcessingModeCode(processingModeCodeCs);
      }

      // </processingModeCode>

      // <acceptAckCode>

      final String acceptAckCode = getAcceptAckCode();
      final CS acceptAckCodeCs = hl7v3ObjectFactory.createCS();
      acceptAckCodeCs.setCode(acceptAckCode);

      hl7Message.setAcceptAckCode(acceptAckCodeCs);

      // </acceptAckCode>

      // <receiver>

      final List<ReceiverInfo> receiverInfoList = determineReceiverInfo(messageContext);
      if (receiverInfoList.size() > 0)
      {
         final List<MCCIMT000100UV01Receiver> receivers = new ArrayList<MCCIMT000100UV01Receiver>(receiverInfoList.size());
         for (ReceiverInfo receiverInfo : receiverInfoList)
         {
            final MCCIMT000100UV01Receiver receiver = hl7v3ObjectFactory.createMCCIMT000100UV01Receiver();
            receiver.setTypeCode(CommunicationFunctionType.RCV);

            receivers.add(receiver);

            // <device>

            if (receiverInfo.deviceRoot != null || receiverInfo.deviceTelecom != null || receiverInfo.deviceAgentRoot != null)
            {
               final MCCIMT000100UV01Device device = createDevice(receiverInfo.deviceRoot, receiverInfo.deviceTelecom,
                     receiverInfo.deviceAgentRoot);
               receiver.setDevice(device);
            }

            // </device>
         }

         hl7Message.setReceiver(receivers);
      }

      // </receiver>

      // <sender>

      String senderDeviceRoot = getSenderDeviceRoot(messageHeaders);
      String senderDeviceAgentRoot = getSenderDeviceAgentRoot(messageHeaders);

      final MCCIMT000100UV01Sender sender = hl7v3ObjectFactory.createMCCIMT000100UV01Sender();
      sender.setTypeCode(CommunicationFunctionType.SND);

      hl7Message.setSender(sender);

      // <device>

      if (senderDeviceRoot != null || senderDeviceAgentRoot != null)
      {
         // Sender device telecom could be ephemeral/anonymous. Assume unknown.
         final MCCIMT000100UV01Device device = createDevice(senderDeviceRoot, null, senderDeviceAgentRoot);
         sender.setDevice(device);
      }

      // </device>

      // </sender>

      return hl7Message;
   }

   private List<ReceiverInfo> determineReceiverInfo(FlowMessageContext messageContext)
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final List<String> receiverDeviceRoots = getReceiverDeviceRoots(messageHeaders);
      final List<String> receiverDeviceAgentRoots = getReceiverDeviceAgentRoots(messageHeaders);
      final List<String> receiverDeviceTelecoms = getReceiverDeviceTelecoms(messageHeaders);

      if (receiverDeviceRoots.size() == 0 || receiverDeviceAgentRoots.size() == 0 || receiverDeviceTelecoms.size() == 0)
      {
         final List<DestinationEndpoint> routeListEndpoints = getRouteListEndpoints(messageContext);

         if (receiverDeviceRoots.size() == 0)
         {
            receiverDeviceRoots.addAll(getProtocolReceiverDeviceRoots(routeListEndpoints));
         }
         if (receiverDeviceAgentRoots.size() == 0)
         {
            receiverDeviceAgentRoots.addAll(getProtocolReceiverDeviceAgentRoots(routeListEndpoints));
         }
         if (receiverDeviceTelecoms.size() == 0)
         {
            receiverDeviceTelecoms.addAll(getProtocolReceiverDeviceTelecoms(routeListEndpoints));
            if (receiverDeviceTelecoms.size() == 0 && isDynamicReceiverDeviceTelecoms())
            {
               receiverDeviceTelecoms.addAll(getDynamicReceiverDeviceTelecoms(routeListEndpoints));
            }
         }
      }

      final int receiverInfoListSize = Math.max(receiverDeviceAgentRoots.size(),
            Math.max(receiverDeviceAgentRoots.size(), receiverDeviceTelecoms.size()));

      final List<ReceiverInfo> receiverInfoList = new ArrayList<ReceiverInfo>(receiverInfoListSize);
      for (int i = 0; i < receiverInfoListSize; i++)
      {
         ReceiverInfo receiverInfo = new ReceiverInfo();

         if (receiverDeviceRoots.size() > i)
         {
            receiverInfo.deviceRoot = receiverDeviceRoots.get(i);
         }
         if (receiverDeviceAgentRoots.size() > i)
         {
            receiverInfo.deviceAgentRoot = receiverDeviceAgentRoots.get(i);
         }
         if (receiverDeviceTelecoms.size() > i)
         {
            receiverInfo.deviceTelecom = receiverDeviceTelecoms.get(i);
         }

         receiverInfoList.add(receiverInfo);
      }

      return receiverInfoList;
   }

   private static MCCIMT000100UV01Device createDevice(String deviceRootValue, String deviceTelecomValue, String deviceAgentRootValue)
   {
      final MCCIMT000100UV01Device device = hl7v3ObjectFactory.createMCCIMT000100UV01Device();
      device.setClassCode(EntityClassDevice.DEV);
      device.setDeterminerCode("INSTANCE");

      // <id>

      if (deviceRootValue != null)
      {
         II deviceId = hl7v3ObjectFactory.createII();
         deviceId.setRoot(deviceRootValue);

         device.setId(new ArrayList<II>(Collections.singletonList(deviceId)));
      }

      // </id>

      // <telecom>

      if (deviceTelecomValue != null)
      {
         TEL deviceTelecom = hl7v3ObjectFactory.createTEL();
         deviceTelecom.setValue(deviceTelecomValue);

         device.setTelecom(new ArrayList<TEL>(Collections.singletonList(deviceTelecom)));
      }

      // </telecom>

      // <agent>
      // <id>

      if (deviceAgentRootValue != null)
      {
         MCCIMT000100UV01Agent deviceAgent = hl7v3ObjectFactory.createMCCIMT000100UV01Agent();
         device.setAsAgent(hl7v3ObjectFactory.createMCCIMT000100UV01DeviceAsAgent(deviceAgent));

         deviceAgent.setClassCode(new ArrayList<String>(Collections.singletonList("AGNT")));

         MCCIMT000100UV01Organization deviceAgentOrganization = hl7v3ObjectFactory.createMCCIMT000100UV01Organization();
         deviceAgent.setRepresentedOrganization(hl7v3ObjectFactory.createMCCIMT000100UV01AgentRepresentedOrganization(deviceAgentOrganization));

         deviceAgentOrganization.setClassCode("ORG");
         deviceAgentOrganization.setDeterminerCode("INSTANCE");

         II deviceAgentOrganizationId = hl7v3ObjectFactory.createII();
         deviceAgentOrganization.setId(new ArrayList<II>(Collections.singletonList(deviceAgentOrganizationId)));

         deviceAgentOrganizationId.setRoot(deviceAgentRootValue);
      }

      // </id>
      // </agent>

      return device;
   }

   private synchronized TimeZoneRetriever getTimeZoneRetriever(OpenEngineEvent event)
   {
      if (timeZoneRetriever == null)
      {
         timeZoneRetriever = event.getOenContext().getObject(TimeZoneRetriever.class, TimeZoneRetriever.TIME_ZONE_RETRIEVER_NAME);
         if (timeZoneRetriever == null)
         {
            throw new IllegalStateException();
         }
      }
      return timeZoneRetriever;
   }

   private List<DestinationEndpoint> getRouteListEndpoints(FlowMessageContext messageContext)
   {
      List<DestinationEndpoint> destinationEndpoints = new ArrayList<DestinationEndpoint>(messageContext.getRouteList()
            .getRoutes()
            .size());

      // Map<String, DestinationEndpoint> endpointMap =
      // EndpointUtils.endpointMap(messageContext.getComChannel()
      // .getDestinationEndpoints());
      // FIXME for (Route route : messageContext.getRouteList().getRoutes())
      for (DestinationEndpoint endpoint : messageContext.getComChannel().getDestinationEndpoints())
      {
         // DestinationEndpoint endpoint = endpointMap.get(route.getDestinationName());
         if (endpoint != null && endpoint.getProtocol() instanceof Hl7v3Protocol
               && endpoint.getConnectionAdapter() instanceof WebserviceClientConnectionAdapter)
         {
            destinationEndpoints.add(endpoint);
         }
      }

      return destinationEndpoints;
   }

   /**
    * @return the interaction
    */
   public String getInteraction()
   {
      return interaction;
   }

   /**
    * @param interaction
    *           the interaction to set
    */
   public synchronized void setInteraction(String interaction)
   {
      this.interaction = interaction;
   }

   /**
    * @return the processingCode
    */
   public String getProcessingCode()
   {
      return processingCode;
   }

   private String getProcessingCode(MessageHeaders messageHeaders)
   {
      String processingCode = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_TRANSMISSION_PROCESSING_CODE);
      return processingCode != null ? processingCode : getProcessingCode();
   }

   /**
    * @param processingCode
    *           the processingCode to set
    */
   public synchronized void setProcessingCode(String processingCode)
   {
      this.processingCode = processingCode;
   }

   /**
    * @return the processingModeCode
    */
   public String getProcessingModeCode()
   {
      return processingModeCode;
   }

   private String getProcessingModeCode(MessageHeaders messageHeaders)
   {
      String processingModeCode = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_TRANSMISSION_PROCESSING_MODE_CODE);
      return processingModeCode != null ? processingModeCode : getProcessingModeCode();
   }

   /**
    * @param processingModeCode
    *           the processingModeCode to set
    */
   public synchronized void setProcessingModeCode(String processingModeCode)
   {
      this.processingModeCode = processingModeCode;
   }

   /**
    * @return the acceptAckCode
    */
   public String getAcceptAckCode()
   {
      return acceptAckCode;
   }

   /**
    * @param acceptAckCode
    *           the acceptAckCode to set
    */
   public synchronized void setAcceptAckCode(String acceptAckCode)
   {
      this.acceptAckCode = acceptAckCode;
   }

   /**
    * @return the receiverDeviceRoots
    */
   public List<String> getReceiverDeviceRoots()
   {
      return receiverDeviceRoots;
   }

   private List<String> getReceiverDeviceRoots(MessageHeaders messageHeaders)
   {
      String[] receiverDeviceRoots = (String[]) messageHeaders.get(MESSAGE_HEADER_HL7V3_TRANSMISSION_RECEIVER_DEVICE_ROOTS);
      List<String> receiverDeviceRootsList = receiverDeviceRoots != null ? Arrays.asList(receiverDeviceRoots)
            : getReceiverDeviceRoots();
      return receiverDeviceRootsList != null ? receiverDeviceRootsList : new ArrayList<String>(0);
   }

   /**
    * @param receiverDeviceRoots
    *           the receiverDeviceRoots to set
    */
   public synchronized void setReceiverDeviceRoots(List<String> receiverDeviceRoots)
   {
      this.receiverDeviceRoots = receiverDeviceRoots;
   }

   private List<String> getProtocolReceiverDeviceRoots(List<DestinationEndpoint> routeListEndpoints)
   {
      List<String> receiverDeviceRoots = new ArrayList<String>(routeListEndpoints.size());
      for (DestinationEndpoint endpoint : routeListEndpoints)
      {
         Protocol protocol = endpoint.getProtocol();
         if (protocol instanceof Hl7v3Protocol)
         {
            receiverDeviceRoots.add(((Hl7v3Protocol) protocol).getReceiverDeviceRoot());
         }
      }
      return receiverDeviceRoots;
   }

   /**
    * @return the receiverDeviceAgentRoots
    */
   public List<String> getReceiverDeviceAgentRoots()
   {
      return receiverDeviceAgentRoots;
   }

   private List<String> getReceiverDeviceAgentRoots(MessageHeaders messageHeaders)
   {
      String[] receiverDeviceAgentRoots = (String[]) messageHeaders.get(MESSAGE_HEADER_HL7V3_TRANSMISSION_RECEIVER_DEVICE_AGENT_ROOTS);
      List<String> receiverDeviceAgentRootsList = receiverDeviceAgentRoots != null ? Arrays.asList(receiverDeviceAgentRoots)
            : getReceiverDeviceAgentRoots();
      return receiverDeviceAgentRootsList != null ? receiverDeviceAgentRootsList : new ArrayList<String>(0);
   }

   /**
    * @param receiverDeviceAgentRoots
    *           the receiverDeviceAgentRoots to set
    */
   public synchronized void setReceiverDeviceAgentRoots(List<String> receiverDeviceAgentRoots)
   {
      this.receiverDeviceAgentRoots = receiverDeviceAgentRoots;
   }

   private List<String> getProtocolReceiverDeviceAgentRoots(List<DestinationEndpoint> routeListEndpoints)
   {
      List<String> receiverDeviceAgentRoots = new ArrayList<String>(routeListEndpoints.size());
      for (DestinationEndpoint endpoint : routeListEndpoints)
      {
         Protocol protocol = endpoint.getProtocol();
         if (protocol instanceof Hl7v3Protocol)
         {
            receiverDeviceAgentRoots.add(((Hl7v3Protocol) protocol).getReceiverDeviceAgentRoot());
         }
      }
      return receiverDeviceAgentRoots;
   }

   /**
    * @return the receiverDeviceTelecoms
    */
   public List<String> getReceiverDeviceTelecoms()
   {
      return receiverDeviceTelecoms;
   }

   private List<String> getReceiverDeviceTelecoms(MessageHeaders messageHeaders)
   {
      String[] receiverDeviceTelecoms = (String[]) messageHeaders.get(MESSAGE_HEADER_HL7V3_TRANSMISSION_RECEIVER_DEVICE_TELECOMS);
      List<String> receiverDeviceTelecomsList = receiverDeviceTelecoms != null ? Arrays.asList(receiverDeviceTelecoms)
            : getReceiverDeviceTelecoms();
      return receiverDeviceTelecomsList != null ? receiverDeviceTelecomsList : new ArrayList<String>(0);
   }

   /**
    * @param receiverDeviceTelecoms
    *           the receiverDeviceTelecoms to set
    */
   public synchronized void setReceiverDeviceTelecoms(List<String> receiverDeviceTelecoms)
   {
      this.receiverDeviceTelecoms = receiverDeviceTelecoms;
   }

   private List<String> getProtocolReceiverDeviceTelecoms(List<DestinationEndpoint> routeListEndpoints)
   {
      List<String> receiverDeviceTelecoms = new ArrayList<String>(routeListEndpoints.size());
      for (DestinationEndpoint endpoint : routeListEndpoints)
      {
         Protocol protocol = endpoint.getProtocol();
         if (protocol instanceof Hl7v3Protocol)
         {
            receiverDeviceTelecoms.add(((Hl7v3Protocol) protocol).getReceiverDeviceTelecom());
         }
      }
      return receiverDeviceTelecoms;
   }

   private List<String> getDynamicReceiverDeviceTelecoms(List<DestinationEndpoint> routeListEndpoints)
   {
      List<String> receiverDeviceTelecoms = new ArrayList<String>(routeListEndpoints.size());
      for (DestinationEndpoint endpoint : routeListEndpoints)
      {
         if (endpoint.getProtocol() instanceof Hl7v3Protocol
               && endpoint.getConnectionAdapter() instanceof WebserviceClientConnectionAdapter)
         {
            receiverDeviceTelecoms.add(((WebserviceClientConnectionAdapter) endpoint.getConnectionAdapter()).getEndpointAddress());
         }
      }
      return receiverDeviceTelecoms;
   }

   /**
    * @return the dynamicReceiverDeviceTelecoms
    */
   public boolean isDynamicReceiverDeviceTelecoms()
   {
      return dynamicReceiverDeviceTelecoms;
   }

   /**
    * @param dynamicReceiverDeviceTelecoms
    *           the dynamicReceiverDeviceTelecoms to set
    */
   public void setDynamicReceiverDeviceTelecoms(boolean dynamicReceiverDeviceTelecoms)
   {
      this.dynamicReceiverDeviceTelecoms = dynamicReceiverDeviceTelecoms;
   }

   /**
    * @return the senderDeviceRoot
    */
   public String getSenderDeviceRoot()
   {
      return senderDeviceRoot;
   }

   private String getSenderDeviceRoot(MessageHeaders messageHeaders)
   {
      String senderDeviceRoot = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_TRANSMISSION_SENDER_DEVICE_ROOT);
      return senderDeviceRoot != null ? senderDeviceRoot : getSenderDeviceRoot();
   }

   /**
    * @param senderDeviceRoot
    *           the senderDeviceRoot to set
    */
   public synchronized void setSenderDeviceRoot(String senderDeviceRoot)
   {
      this.senderDeviceRoot = senderDeviceRoot;
   }

   /**
    * @return the senderDeviceAgentRoot
    */
   public String getSenderDeviceAgentRoot()
   {
      return senderDeviceAgentRoot;
   }

   private String getSenderDeviceAgentRoot(MessageHeaders messageHeaders)
   {
      String senderDeviceAgentRoot = (String) messageHeaders.get(MESSAGE_HEADER_HL7V3_TRANSMISSION_SENDER_DEVICE_AGENT_ROOT);
      return senderDeviceAgentRoot != null ? senderDeviceAgentRoot : getSenderDeviceAgentRoot();
   }

   /**
    * @param senderDeviceAgentRoot
    *           the senderDeviceAgentRoot to set
    */
   public synchronized void setSenderDeviceAgentRoot(String senderDeviceAgentRoot)
   {
      this.senderDeviceAgentRoot = senderDeviceAgentRoot;
   }

   private static class ReceiverInfo
   {
      String deviceRoot;
      String deviceAgentRoot;
      String deviceTelecom;
   }

   private static String convertDateToDtmUtc(Date date, TimeZone timeZone)
   {
      DateTime dateTimeLocalTimeZone = new DateTime(date.getTime(), DateTimeZone.forTimeZone(timeZone));
      DateTime dateTimeUtcTimeZone = dateTimeLocalTimeZone.toDateTime(DateTimeZone.UTC);

      return DATE_TM_FORMATTER.print(dateTimeUtcTimeZone);
   }
}
