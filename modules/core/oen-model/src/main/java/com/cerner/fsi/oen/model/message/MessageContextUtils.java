package com.cerner.fsi.oen.model.message;

public class MessageContextUtils
{
   public static FlowMessageContext getFlowMessage(MessageContext messageContext)
   {
      FlowMessageContext flowMessage = null;

      if (messageContext instanceof AckMessageContext)
      {
         messageContext = ((AckMessageContext) messageContext).getAckSubjectMessage();
      }

      if (messageContext instanceof FlowMessageContext)
      {
         flowMessage = ((FlowMessageContext) messageContext);
      }
      else if (messageContext instanceof DestinationMessageContext)
      {
         flowMessage = ((DestinationMessageContext) messageContext).getFlowMessage();
      }

      return flowMessage;
   }
   
   public static SourceMessageContext getSourceMessage(MessageContext messageContext)
   {
      SourceMessageContext sourceMessage;

      if (messageContext instanceof AckMessageContext)
      {
         messageContext = ((AckMessageContext) messageContext).getAckSubjectMessage();
      }

      if (messageContext instanceof DestinationMessageContext)
      {
         messageContext = ((DestinationMessageContext) messageContext).getFlowMessage();
      }

      if (messageContext instanceof SourceMessageContext)
      {
         sourceMessage = ((SourceMessageContext) messageContext);
      }
      else if (messageContext instanceof FlowMessageContext)
      {
         sourceMessage = ((FlowMessageContext) messageContext).getSourceMessage();
      }
      else
      {
         throw new IllegalStateException();
      }

      return sourceMessage;
   }

   public static AckMessageContext getAckMessage(MessageContext messageContext)
   {
      AckMessageContext ackMessageContext = null;
      
      if (messageContext instanceof AckMessageContext)
      {
         ackMessageContext = (AckMessageContext) messageContext;
      }
      else if (messageContext instanceof AcknowledgableMessageContext)
      {
         ackMessageContext = ((AcknowledgableMessageContext) messageContext).getAckMessageContext();
      }
      
      return ackMessageContext;
   }

   public static FlowMessageContext getSplitMessage(MessageContext messageContext, String label)
   {
      FlowMessageContext flowContext = MessageContextUtils.getFlowMessage(messageContext);
      while (flowContext != null && !label.equals(flowContext.getSplitLabel()))
      {
         flowContext = flowContext.getSplitParentMessage();
      }

      return flowContext;
   }
}
