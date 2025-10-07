package com.cerner.fsi.oen.plugin.step.hl7v3;

import java.util.Arrays;
import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.plugin.connection.webservice.SoapProtocol;
import com.cerner.fsi.oen.plugin.step.hl7v3.i18n.OenHl7v3StepI18n;

@TypeDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.hl7v3.display")
@TypeDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.hl7v3.description")
public class Hl7v3Protocol extends SoapProtocol
{
   public static final String DEFAULT_APPLICATION_PROTOCOL_NAME = "HL7v3";

   public static final String[] DEFAULT_APPLICATION_PROTOCOL_VERSION = { "0" };

   public static final List<String> DEFAULT_ELEMENT_PACKAGES = Arrays.asList(new String[] { Hl7v3Constants.JAXB_CONTEXT_PATH });

   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.hl7v3.receiverdeviceroot.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.soap.receiverdeviceroot.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private String receiverDeviceRoot;

   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.hl7v3.receiverdeviceagentroot.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.soap.receiverdeviceagentroot.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private String receiverDeviceAgentRoot;

   @PropertyDisplay(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.hl7v3.receiverdevicetelecom.display")
   @PropertyDescription(i18nClass = OenHl7v3StepI18n.class, i18nKey = "oen.protocol.properties.soap.receiverdevicetelecom.description")
   @PropertyRequired(false)
   @PropertyRecommended(false)
   private String receiverDeviceTelecom;

   public Hl7v3Protocol()
   {
      super(DEFAULT_ELEMENT_PACKAGES, DEFAULT_APPLICATION_PROTOCOL_NAME, DEFAULT_APPLICATION_PROTOCOL_VERSION, DEFAULT_CHARSET);
   }

   /**
    * @return the receiverDeviceRoot
    */
   public String getReceiverDeviceRoot()
   {
      return receiverDeviceRoot;
   }

   /**
    * @param receiverDeviceRoot
    *           the receiverDeviceRoot to set
    */
   public void setReceiverDeviceRoot(String receiverDeviceRoot)
   {
      this.receiverDeviceRoot = receiverDeviceRoot;
   }

   /**
    * @return the receiverDeviceAgentRoot
    */
   public String getReceiverDeviceAgentRoot()
   {
      return receiverDeviceAgentRoot;
   }

   /**
    * @param receiverDeviceAgentRoot
    *           the ReceiverDeviceAgentRoot to set
    */
   public void setReceiverDeviceAgentRoot(String receiverDeviceAgentRoot)
   {
      this.receiverDeviceAgentRoot = receiverDeviceAgentRoot;
   }

   /**
    * @return the receiverDeviceTelecom
    */
   public String getReceiverDeviceTelecom()
   {
      return receiverDeviceTelecom;
   }

   /**
    * @param receiverDeviceTelecom
    *           the receiverDeviceTelecom to set
    */
   public void setReceiverDeviceTelecom(String receiverDeviceTelecom)
   {
      this.receiverDeviceTelecom = receiverDeviceTelecom;
   }

}