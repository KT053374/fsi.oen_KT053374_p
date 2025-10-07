package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.common.error.ErrorMnemonic;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.subscription.SubscribableEvent;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

public abstract class XdsProcessLevelDocumentException extends BaseProcessLevelException implements XdsProcessLevelDocumentEvent,
      XdsDocumentException
{
   private static final long serialVersionUID = 3271927264018195840L;

   protected transient XDSDocument document;

   @Property
   protected String contentType;

   @Property
   protected String state;

   private String rootCauseErrorMnemonic;

   public XdsProcessLevelDocumentException(OenContext oenContext)
   {
      super(oenContext);
   }

   public XdsProcessLevelDocumentException(String rootCauseErrorMnemonic, Exception parentException,
         FlowMessageContext messageContext, XDSDocument document)
   {
      super(parentException, messageContext);
      init(document);

      if (parentException instanceof ErrorMnemonic)
      {
         String parentRootCauseErrorMnemonic = ((ErrorMnemonic) parentException).getRootCauseErrorMnemonic();
         rootCauseErrorMnemonic = parentRootCauseErrorMnemonic != null ? parentRootCauseErrorMnemonic : rootCauseErrorMnemonic;
      }
      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public XdsProcessLevelDocumentException(String rootCauseErrorMnemonic, FlowMessageContext messageContext, XDSDocument document)
   {
      super(messageContext);
      init(document);

      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
   }

   public XdsProcessLevelDocumentException(String rootCauseErrorMnemonic, String message, FlowMessageContext messageContext,
         XDSDocument document)
   {
      super(message, messageContext);
      init(document);

      this.rootCauseErrorMnemonic = rootCauseErrorMnemonic;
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

   public String getRootCauseErrorMnemonic()
   {
      return rootCauseErrorMnemonic;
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
         if (event instanceof XdsProcessLevelDocumentException)
         {
            XdsProcessLevelDocumentException that = (XdsProcessLevelDocumentException) event;
            return (that.contentType == null || that.contentType.equals(this.contentType))
                  && (that.state == null || that.state.equals(this.state));
         }
      }

      return false;
   }
}