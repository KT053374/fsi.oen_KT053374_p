package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.oen.subscription.SubscribableEvent;

@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.ebxmlacknowledgmentreceived.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.ebxmlacknowledgmentreceived.description")
public class EbXmlAcknowledgmentReceivedEvent extends AcknowledgmentReceivedEvent
{
   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.status.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.status.description")
   protected String status;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.disposition.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.disposition.description")
   protected String disposition;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.soapaction.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.soapaction.description")
   protected String soapAction;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.queryname.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.queryname.description")
   protected String queryName;

   @Property
   @PropertyDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.returntype.display")
   @PropertyDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.event.properties.ebxmlacknowledgmentreceived.returntype.description")
   protected String returnType;

   public EbXmlAcknowledgmentReceivedEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public EbXmlAcknowledgmentReceivedEvent(AckMessageContext ackMessage, String status, String disposition)
   {
      super(ackMessage);
      this.status = status;
      this.disposition = disposition;
      this.soapAction = (String) ackMessage.getMessageHeaders().get("oen.soap.action");
      this.queryName = (String) ackMessage.getMessageHeaders().get(
            EbXmlMessageHeaderConstants.EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_NAME);
      this.returnType = (String) ackMessage.getMessageHeaders().get(
            EbXmlMessageHeaderConstants.EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_RETURN_TYPE);
   }

   public String getStatus()
   {
      return status;
   }

   public void setStatus(String status)
   {
      this.status = status;
   }

   public String getDisposition()
   {
      return disposition;
   }

   public void setDisposition(String disposition)
   {
      this.disposition = disposition;
   }

   public String getSoapAction()
   {
      return soapAction;
   }

   public void setSoapAction(String soapAction)
   {
      this.soapAction = soapAction;
   }

   public String getQueryName()
   {
      return queryName;
   }

   public void setQueryName(String queryName)
   {
      this.queryName = queryName;
   }

   public String getReturnType()
   {
      return returnType;
   }

   public void setReturnType(String returnType)
   {
      this.returnType = returnType;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof EbXmlAcknowledgmentReceivedEvent)
         {
            EbXmlAcknowledgmentReceivedEvent that = (EbXmlAcknowledgmentReceivedEvent) event;

            return (that.status == null || that.status.equals(this.status))
                  && (that.disposition == null || that.disposition.equals(this.disposition))
                  && (that.soapAction == null || that.soapAction.equals(this.soapAction))
                  && (that.queryName == null || that.queryName.equals(this.queryName))
                  && (that.returnType == null || that.returnType.equals(this.returnType));
         }
      }

      return false;
   }
}
