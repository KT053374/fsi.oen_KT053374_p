package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

public abstract class BaseXdsProcessLevelDocumentEvent extends BaseProcessLevelEvent implements XdsProcessLevelDocumentEvent
{
   protected XDSDocument document;

   @Property
   protected String contentType;

   @Property
   protected String state;

   public BaseXdsProcessLevelDocumentEvent(OenContext oenContext)
   {
      super(oenContext);
   }

   public BaseXdsProcessLevelDocumentEvent(FlowMessageContext messageContext, XDSDocument document)
   {
      super(messageContext);
      init(document);
   }

   private void init(XDSDocument document)
   {
      this.contentType = document.getContentTypeKey();
      this.document = document;
      this.state = document.getState().name();
   }

   public XDSDocument getDocument()
   {
      return document;
   }

   public String getContentType()
   {
      return contentType;
   }

   public void setContentType(String contentType)
   {
      this.contentType = contentType;
   }

   public String getState()
   {
      return state;
   }

   public void setState(String state)
   {
      this.state = state;
   }

   public boolean compareSubscriptionProperties(SubscribableEvent event)
   {
      if (super.compareSubscriptionProperties(event))
      {
         if (event instanceof BaseXdsProcessLevelDocumentEvent)
         {
            BaseXdsProcessLevelDocumentEvent that = (BaseXdsProcessLevelDocumentEvent) event;
            return (that.contentType == null || that.contentType.equals(this.contentType))
                  && (that.state == null || that.state.equals(this.state));
         }
      }

      return false;
   }
}