//package com.cerner.fsi.oen.facade.flowbuilder;
//
//import com.cerner.fsi.oen.model.message.AckMessageContext;
//import com.cerner.fsi.oen.model.message.FlowMessageContext;
//import com.cerner.fsi.oen.model.message.MessageFlowEvent;
//import com.cerner.fsi.oen.model.message.payload.MessagePayload;
//import com.cerner.fsi.oen.model.step.Step;
//import com.cerner.fsi.oen.model.template.definition.EndpointTemplateDefinition;
//import com.cerner.fsi.oen.model.template.definition.RootTemplateDefinition;
//
///**
// * <pre>
// * 
// * 
// * public void flow()
// * {
// *    dispatch(
// *       from("comservice://")
// *          .onAckSent()
// *             .step(MyStep4.class)
// *    )
// *       .step(MyStep1.class)
// *       .step(MyStep2.class)
// *       .split()                      <- creates SplitEvent and subsequent steps subscribed to SplitEvent
// *       .step(MyStep3.class)          <- working with current split event
// *    .route(                          <- begins route transaction
// *       to("webservice://")
// *          .onAckReceived()
// *             .step(MyStep4.class)
// *    )
// *       .step(MyStep1.class)
// *       .split()
// *    .route(
// *       to("webservice://")
// *          .onAckReceived()
// *             .step(MyStep4.class)
// *          .onError(ReadException.class)
// *    )     
// *       
// * }
// * 
// * </pre>
// */
//public abstract class FlowBuilder
//{
//   private RootTemplateDefinition rootDef = new RootTemplateDefinition();
//
//   public abstract void flow();
//
//   protected OenSourceFlow from(String endpointUri)
//   {
//      return new OenSourceFlow(rootDef, endpointUri);
//   }
//
//   public static class OenSourceFlow
//   {
//      private final RootTemplateDefinition rootDef;
//
//      private final EndpointTemplateDefinition def;
//
//      OenSourceFlow(RootTemplateDefinition rootDef, String endpointUri)
//      {
//         this.rootDef = rootDef;
//         def = new EndpointTemplateDefinition();
//
//         rootDef.getComChannelTemplate().getSourceEndpointTemplates().add(def);
//      }
//
//      protected OenSourceFlow from(String endpointUri)
//      {
//         return new OenSourceFlow(rootDef, endpointUri);
//      }
//
//      public OenProcessFlow dispatch()
//      {
//      }
//   }
//
//   public static class OenProcessFlow
//   {
//      public OenProcessFlow process(Process process)
//      {
//
//      }
//
//      public OenProcessFlow step(Step step)
//      {
//      }
//
//      public OenProcessFlow onEvent(MessageFlowEvent event)
//      {
//      }
//
//      public OenProcessFlow split(MessagePayload<?> payload)
//      {
//      }
//
//      public OenDestinationFlow route()
//      {
//      }
//
//      public static class Process
//      {
//         public void handle(FlowMessageContext message)
//         {
//
//         }
//      }
//   }
//
//   public static class OenDestinationFlow extends OenProcessFlow
//   {
//      public OenDestinationFlow to(String endpointUri)
//      {
//      }
//
//      public OenDestinationFlow withAck(AckCriteria ackCriteria)
//      {
//
//      }
//
//      public OenDestinationFlow ack(AckProcess process)
//      {
//      }
//
//      public static class AckProcess
//      {
//         public void handle(AckMessageContext message)
//         {
//         }
//      }
//   }
//}
