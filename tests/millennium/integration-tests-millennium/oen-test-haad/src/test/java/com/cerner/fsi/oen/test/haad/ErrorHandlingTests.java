
package com.cerner.fsi.oen.test.haad;

import static com.cerner.fsi.oen.test.haad.HaadComserverTestCase.seconds;

import https.www_shafafiya_org.v2.WebservicesSoap;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.xml.namespace.QName;

import org.apache.cxf.endpoint.Server;
import org.apache.cxf.feature.Feature;
import org.apache.cxf.feature.LoggingFeature;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.transport.http.HTTPException;
import org.apache.cxf.ws.addressing.WSAddressingFeature;
import org.junit.Assert;
import org.junit.Test;

import com.cerner.fsi.haad.dataaccess.objects.HAADTransactionType;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageFlowEvent;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.connection.webservice.SoapFaultReadException;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.message.MessageSplitEvent;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.core.receiveack.ReceiveAcknowledgmentException;
import com.cerner.fsi.oen.plugin.step.haad.HaadAcknowledgmentReceivedEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadDownloadReadyStatusEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadDownloadSavedEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadFilterEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadNonacknowledgmentReceivedException;
import com.cerner.fsi.oen.plugin.step.haad.HaadSaveDownloadException;
import com.cerner.fsi.oen.plugin.step.haad.HaadTransactionActivatedEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadUpdateTroubleshootingInfoException;
import com.cerner.fsi.oen.plugin.step.haad.delegate.HaadPriorAuthorizationDelegate;
import com.cerner.fsi.oen.test.core.util.InjectableStep;
import com.cerner.fsi.oen.test.core.util.InjectableStep.BlockingInjectedStep;
import com.cerner.fsi.oen.test.core.util.InjectableStep.ErrorCollector;
import com.cerner.fsi.oen.test.core.util.InjectableStep.InjectedStep;
import com.cerner.fsi.oen.test.core.util.InjectableStep.BlockingInjectedStep.StepHandlerCallback;
import com.cerner.fsi.oen.test.haad.HaadComserverTestCase.MockedHaadComserverTestCase;
import com.cerner.fsi.oen.test.haad.HappyPathTests.SingleUploadAndRetrieve;
import com.cerner.fsi.oen.test.haad.mock.services.HaadComserverServiceMocks;
import com.cerner.fsi.oen.test.haad.mock.services.db.LogPollMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.db.RetrieveSiHaadTransactionMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.db.UpdateTransactionStatusMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.enterprise.client.NotifyUploadResultMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.enterprise.client.ProcessPriorAuthMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.webservice.DownloadTransactionFileMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.webservice.SearchTransactionsMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.webservice.SetTransactionDownloadedMockTransaction;
import com.cerner.fsi.oen.test.haad.mock.services.webservice.UploadTransactionMockTransaction;
import com.cerner.system.jdbc.JDBCException;

public class ErrorHandlingTests
{
   /**
    * @cerner.test.id 81143
    */
   @Test
   public void testUploadTransactionApplicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_beforeRoute;
         BlockingInjectedStep UPLOAD_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);

            MessageSplitEvent retrieveSplitEvent = new MessageSplitEvent(oenContext);
            retrieveSplitEvent.setSplitLabel("retrieve");
            UPLOAD_beforeRoute = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, retrieveSplitEvent, 0);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                           new UploadTransactionMockTransaction(1)
                              .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                              .output(-4, "unexpected error occurred", null));

                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
                     .register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], String.valueOf(-4), "unexpected error occurred", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLD_FAILED", false, true));
               }
            });
            
            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //make sure there were no unexpected calls
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  //and then make sure that the route branch wasn't executed
                  Assert.assertEquals(0, UPLOAD_beforeRoute.getExecutionCount());
               }
            });
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81144
    */
   @Test
   public void testUploadTransactionCommunicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_beforeRoute;
         BlockingInjectedStep UPLOAD_after;
         BlockingInjectedStep UPLOAD_ReceiveAcknowledgementException;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);

            MessageSplitEvent retrieveSplitEvent = new MessageSplitEvent(oenContext);
            retrieveSplitEvent.setSplitLabel("retrieve");
            UPLOAD_beforeRoute = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, retrieveSplitEvent, 0);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            UPLOAD_ReceiveAcknowledgementException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", ReceiveAcknowledgmentException.class, 0, awaitTimeout);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  //verify ack message context is null
                  Assert.assertNull(ackMessageContext);
                  
                  messageHeaders = context.getMessageHeaders();
                  ackMessageHeaders = null;
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  // make sure response message log id is null.
                  Assert.assertNull(responseSiMessageLogId);
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .inputRequestMsgLogId(siHaadTransactionIds[0], requestSiMessageLogId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  haadServer.stop();

                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
                     .register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], "COMMFAILURE", "Communication Failure", null, transactionNbrs[0]));
                 
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLD_FAILED", false, true));
               }
            });
            
            UPLOAD_ReceiveAcknowledgementException.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  ReceiveAcknowledgmentException exception = (ReceiveAcknowledgmentException)event;
                  Assert.assertTrue(getRootCause(exception) instanceof HTTPException);
               }
            });
            
            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //make sure there were no unexpected calls
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  Assert.assertEquals(1, UPLOAD_ReceiveAcknowledgementException.getExecutionCount());
                  //and then make sure that the route branch wasn't executed
                  Assert.assertEquals(0, UPLOAD_beforeRoute.getExecutionCount());
                  Assert.assertTrue(MessageContextUtils.getFlowMessage(((MessageFlowEvent) event).getMessageContext()).isSkipped());
               }
            });
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81149
    */
   @Test
   public void testUploadTransactionSoapFaultFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {
         BlockingInjectedStep UPLOAD_before;
         BlockingInjectedStep UPLOAD_after;
         InjectedStep UPLOAD_beforeRoute;
         
         BlockingInjectedStep UPLOAD_ReceiveAcknowledgementException;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
                  
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            MessageSplitEvent retrieveSplitEvent = new MessageSplitEvent(oenContext);
            retrieveSplitEvent.setSplitLabel("retrieve");
            UPLOAD_beforeRoute = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, retrieveSplitEvent, 0);
            
            
            UPLOAD_ReceiveAcknowledgementException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", ReceiveAcknowledgmentException.class, 0, awaitTimeout);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  //verify ack message context is null
                  Assert.assertNull(ackMessageContext);
                  
                  messageHeaders = context.getMessageHeaders();
                  ackMessageHeaders = null;
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  // make sure response message log id is null.
                  Assert.assertNull(responseSiMessageLogId);
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .inputRequestMsgLogId(siHaadTransactionIds[0], requestSiMessageLogId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                           new UploadTransactionMockTransaction(1)
                              .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                              .exception(new Exception("test exception")));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
                     .register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], "COMMFAILURE", "Communication Failure", null, transactionNbrs[0]));
                
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLD_FAILED", false, true));
               }
            });
            
            UPLOAD_ReceiveAcknowledgementException.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  ReceiveAcknowledgmentException exception = (ReceiveAcknowledgmentException)event;
                  Assert.assertTrue(getRootCause(exception) instanceof SoapFaultReadException);
               }
            });
            
            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //make sure there were no unexpected calls
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  Assert.assertEquals(1, UPLOAD_ReceiveAcknowledgementException.getExecutionCount());
                  //and then make sure that the route branch wasn't executed
                  Assert.assertEquals(0,  UPLOAD_beforeRoute.getExecutionCount());
                  Assert.assertTrue(MessageContextUtils.getFlowMessage(((MessageFlowEvent) event).getMessageContext()).isSkipped());
               }
            });
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81137
    */
   @Test
   public void testUploadTransactionTimeoutFailure()
   {
      //should be greater than comserver endpoint timeout setting
      final int SERVICE_TIMEOUT_PAUSE = 120 * 1000;
      
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(SERVICE_TIMEOUT_PAUSE + 60);
      
      new MockedHaadComserverTestCase()
      {
         BlockingInjectedStep UPLOAD_before;
         BlockingInjectedStep UPLOAD_after;
         InjectedStep UPLOAD_beforeRoute;
         
         BlockingInjectedStep UPLOAD_ReceiveAcknowledgementException;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            MessageSplitEvent retrieveSplitEvent = new MessageSplitEvent(oenContext);
            retrieveSplitEvent.setSplitLabel("retrieve");
            UPLOAD_beforeRoute = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, retrieveSplitEvent, 0);
            
            UPLOAD_ReceiveAcknowledgementException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", ReceiveAcknowledgmentException.class, 0, awaitTimeout);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  //verify ack message context is null
                  Assert.assertNull(ackMessageContext);
                  
                  messageHeaders = context.getMessageHeaders();
                  ackMessageHeaders = null;
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  // make sure response message log id is null.
                  Assert.assertNull(responseSiMessageLogId);
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .inputRequestMsgLogId(siHaadTransactionIds[0], requestSiMessageLogId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //Cause the service to delay long enough to cause a timeout exception
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                           new UploadTransactionMockTransaction(1)
                              .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                              .sleep(SERVICE_TIMEOUT_PAUSE)
                              .output(0, null, null));
                     
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
                     .register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], "COMMFAILURE", "Communication Failure", null, transactionNbrs[0]));
               
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLD_FAILED", false, true));
               }
            });
            
            UPLOAD_ReceiveAcknowledgementException.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  ReceiveAcknowledgmentException exception = (ReceiveAcknowledgmentException)event;
                  Assert.assertTrue(getRootCause(exception) instanceof SocketTimeoutException);
               }
            });
            
            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //make sure there were no unexpected calls
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  Assert.assertEquals(1, UPLOAD_ReceiveAcknowledgementException.getExecutionCount());
                  //and then make sure that the route branch wasn't executed
                  Assert.assertEquals(0, UPLOAD_beforeRoute.getExecutionCount());
                  Assert.assertTrue(MessageContextUtils.getFlowMessage(((MessageFlowEvent) event).getMessageContext()).isSkipped());
               }
            });
         }
      }.execute();
   }

   /**
    * @cerner.test.id 81138
    */
   @Test
   public void testSearchTransactionsApplicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         BlockingInjectedStep RETRIEVE_HAADTransactionActivated;
         BlockingInjectedStep RETRIEVE_HAADNackReceivedException;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_afterProcessDownload;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            RETRIEVE_HAADTransactionActivated = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadTransactionActivatedEvent.class, 0, awaitTimeout);
            
            RETRIEVE_HAADNackReceivedException = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", HaadNonacknowledgmentReceivedException.class, 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, null, awaitTimeout);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
         }
         
         @Override
         public void runSteps()
         {
            //set up mock calls for everything before the search
            //UPLOAD Channel
            HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
               .register(
                  new UploadTransactionMockTransaction(1)
                     .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                     .output(0, null, null));

            HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
               .register(
                  new NotifyUploadResultMockTransaction(1)
                     .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
            
            HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
               .register(
                  new UpdateTransactionStatusMockTransaction(1)
                     .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
            
            HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
               .register(
                  new UpdateTransactionStatusMockTransaction(1)
                     .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
            
            //RETRIEVE Channel
            HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
               .register(
                  new RetrieveSiHaadTransactionMockTransaction(1)
                     .input(siHaadTransactionIds[0])
                     .output("POLLING"));
            
            //run the test
            enqueuePriorRequest();

            startComserver();
            
            RETRIEVE_HAADTransactionActivated.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_HAADTransactionActivated.getExecutionCount() == 0)
                  {
                     //verify calls to this point
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //set the search to return an app failure
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(-4, "unexpected error occurred", null));
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                        .register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), false)
                              .output(default_poll_id));
                     
                     //and then set up the calls for the remainder of processing
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                  }
               }
            });
            
            RETRIEVE_HAADNackReceivedException.awaitExecutions(1, executeTimeout, null); //make sure the exception happens
            
            RETRIEVE_after.awaitExecutions(2, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_after.getExecutionCount() == 0)
                  {
                     //first time through - error/re-enqueue
                     //once for the route from the submit to the retrieve
                     Assert.assertEquals(1, UPLOAD_afterMessageSent.getExecutionCount());
                     System.out.println("after retrieve processed");
                     
                     //check all calls for the first (error/re-submit) time through, and set up all calls for the second (successful) time
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);

                     //RETRIEVE Channel
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds[0]), null));
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                       .register(
                          new LogPollMockTransaction(1)
                             .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                             .output(default_poll_id));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN)
                        .register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));
                     
                     //because there are two calls to this method with the same parameters during a successful retrieve,
                     //we need to set up for the second call (this one) in the RETRIEVE_afterProcessDownload above
                     //
                     //HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     //.register(
                     //   new RetrieveSiHaadTransactionMockTransaction(1)
                     //      .input(authIds[0])
                     //      .output("COMPLETED"));
                  
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                            new SetTransactionDownloadedMockTransaction(1)
                               .input(default_login, default_pwd, responseFileIds[0])
                               .output(0,  null));
                  }
                  else
                  {
                     // once for the route from submission, and second time after deferred
                     Assert.assertEquals(2,  RETRIEVE_HAADTransactionActivated.getExecutionCount());
                     //second time through - should be successful
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  }
               }
            });
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81151
    */
   @Test
   public void testSearchTransactionsCommunicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         BlockingInjectedStep RETRIEVE_HAADTransactionActivated;
         BlockingInjectedStep RETRIEVE_ReceiveAcknowledgementException;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_afterProcessDownload;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_HAADTransactionActivated = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadTransactionActivatedEvent.class, 0, awaitTimeout);
            
            RETRIEVE_ReceiveAcknowledgementException = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", ReceiveAcknowledgmentException.class, 0, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, null, awaitTimeout);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
         }
         
         @Override
         public void runSteps()
         {
            //set up mock calls for everything before the search
            //UPLOAD Channel
            HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
               .register(
                     new UploadTransactionMockTransaction(1)
                        .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                        .output(0, null, null));

            HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
               .register(
                     new NotifyUploadResultMockTransaction(1)
                        .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
            
            HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
               .register(
                     new UpdateTransactionStatusMockTransaction(1)
                        .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
            
            HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
               .register(
                  new UpdateTransactionStatusMockTransaction(1)
                     .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
            
            //RETRIEVE Channel
            HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
               .register(
                  new RetrieveSiHaadTransactionMockTransaction(1)
                     .input(siHaadTransactionIds[0])
                     .output("POLLING"));
            
            //run the test
            enqueuePriorRequest();

            startComserver();
            
            RETRIEVE_HAADTransactionActivated.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_HAADTransactionActivated.getExecutionCount() == 0)
                  {
                     //verify calls to this point
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //stop the haad post office so that the search will fail
                     haadServer.stop();
                     
                     //and then set up the calls for the remainder of processing
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                        .register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), false)
                              .output(default_poll_id));
                  }
               }
            });
            
            RETRIEVE_ReceiveAcknowledgementException.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  ReceiveAcknowledgmentException exception = (ReceiveAcknowledgmentException)event;
                  Assert.assertTrue(getRootCause(exception) instanceof HTTPException);
               }
            });
            
            RETRIEVE_after.awaitExecutions(2, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_after.getExecutionCount() == 0)
                  {
                     //first time through - error/re-enqueue
                     //once for the route from the submit to the retrieve
                     Assert.assertEquals(1, UPLOAD_afterMessageSent.getExecutionCount());
                     System.out.println("after retrieve processed");
                     
                     //now start the haad webservice up so that it will be successfully processed the next time through
                     haadServer.start();    
                     
                     //check all calls for the first (error/re-submit) time through, and set up all calls for the second (successful) time
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);

                     //RETRIEVE Channel
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds[0]), null));
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                       .register(
                          new LogPollMockTransaction(1)
                             .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                             .output(default_poll_id));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN)
                        .register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));
                     
                     //because there are two calls to this method with the same parameters during a successful retrieve,
                     //we need to set up for the second call (this one) in the RETRIEVE_afterProcessDownload above
                     //
                     //HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     //.register(
                     //   new RetrieveSiHaadTransactionMockTransaction(1)
                     //      .input(authIds[0])
                     //      .output("COMPLETED"));
                  
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                            new SetTransactionDownloadedMockTransaction(1)
                               .input(default_login, default_pwd, responseFileIds[0])
                               .output(0,  null));
                  }
                  else
                  {
                     // once for the route from submission, and second time after deferred
                     Assert.assertEquals(2,  RETRIEVE_HAADTransactionActivated.getExecutionCount());
                     //second time through - should be successful
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  }
               }
            });
         }
      }.execute();
   }

   /**
    * Tests the scenario where HaadPriorAuthorizationDelegate throws DomainCallException and it's recovery.
    * @cerner.test.id 92610
    */
   @Test
   public void testDownloadTransactionApplicationFailureDelegateThrowsException()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_HaadSaveDownloadException;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           //this works because these tests use the same file_id index as auth id index
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() == 0)
                  {
                     //verify submission calls
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction will be in a POLLING state
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2) //and will stay in a polling state
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //search will be successful
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //the download call will fail (so the process download and set downloaded will not be called)
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .exception(new RuntimeException()));
                  }
                  else
                  {
                     //assert the calls from the first retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction is still polling because if failed to download the first time
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //the search will return successfully again
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null)); 
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //this time the download will be successfull
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));

                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SetTransactionDownloadedMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0,  null)); 
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            
            HaadSaveDownloadException haadSaveDownloadException = new HaadSaveDownloadException(oenContext);
            haadSaveDownloadException.setSeverityLevel(3);
            haadSaveDownloadException.setTryCount(1);
           
            RETRIEVE_HaadSaveDownloadException = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, haadSaveDownloadException, null);

            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  int index = RETRIEVE_afterAllDownloads.getExecutionCount();
                  
                  if(index == 0)
                  {
                     //make sure that the exception occurred once, and the ejs was not called
                     Assert.assertEquals(1, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(0, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else if(index == 1)
                  {
                     //make sure that the ejs has now been called
                     Assert.assertEquals(1, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else
                  {
                     System.out.println("Should not have been called a third time - will fail below");
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(2, executeTimeout, null);
            
            //make sure that the search/download branch was only executed twice (first time, plus second time for failed transaction)
            Assert.assertEquals(2, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   } 

   /**
    * Tests the scenario where HaadPriorAuthorizationDelegate call returns false and it's recovery.
    * @cerner.test.id 92579
    */
   @Test
   public void testDownloadTransactionApplicationFailureDelegateReturnFalse()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_HaadSaveDownloadException;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           //this works because these tests use the same file_id index as auth id index
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() == 0)
                  {
                     //verify submission calls
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction will be in a POLLING state
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2) //and will stay in a polling state
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //search will be successful
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     // false returned from delegate call
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(0));
                  }
                  else
                  {
                     //assert the calls from the first retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction is still polling because if failed to download the first time
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //the search will return successfully again
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null)); 
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //this time the download will be successfull
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));

                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SetTransactionDownloadedMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0,  null)); 
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            HaadSaveDownloadException haadSaveDownloadException = new HaadSaveDownloadException(oenContext);
            haadSaveDownloadException.setSeverityLevel(3);
            haadSaveDownloadException.setTryCount(1);
           
            RETRIEVE_HaadSaveDownloadException = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, haadSaveDownloadException, null);
            
            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  int index = RETRIEVE_afterAllDownloads.getExecutionCount();
                  
                  if(index == 0)
                  {
                     //make sure that the exception occurred once, and the ejs was not called
                     Assert.assertEquals(1, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(0, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else if(index == 1)
                  {
                     //make sure that the ejs has now been called
                     Assert.assertEquals(1, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else
                  {
                     System.out.println("Should not have been called a third time - will fail below");
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(2, executeTimeout, null);
            
            //make sure that the search/download branch was only executed twice (first time, plus second time for failed transaction)
            Assert.assertEquals(2, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   } 

   /**
    * Tests the scenario where DownloadTransaction returns error.   
    * @cerner.test.id 92578
    */
   @Test
   public void testDownloadTransactionApplicationFailureNoFileDownloaded()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_HaadNackReceivedException;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           //this works because these tests use the same file_id index as auth id index
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() == 0)
                  {
                     //verify submission calls
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction will be in a POLLING state
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2) //and will stay in a polling state
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //search will be successful
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //the download call will not be made as there are no files to download yet
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(-4, null, null, "system error"));
                  }
                  else
                  {
                     //assert the calls from the first retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction is still polling because if failed to download the first time
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //the search will return successfully again
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null)); 
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //this time the download will be successfull
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));

                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SetTransactionDownloadedMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0,  null)); 
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_HaadNackReceivedException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", HaadNonacknowledgmentReceivedException.class, 0);

            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  int index = RETRIEVE_afterAllDownloads.getExecutionCount();
                  
                  if(index == 0)
                  {
                     //make sure that the exception occurred once, and the ejs was not called
                     Assert.assertEquals(1, RETRIEVE_HaadNackReceivedException.getExecutionCount());
                     Assert.assertEquals(0, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else if(index == 1)
                  {
                     //make sure that the ejs has now been called
                     Assert.assertEquals(1, RETRIEVE_HaadNackReceivedException.getExecutionCount());
                     Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else
                  {
                     System.out.println("Should not have been called a third time - will fail below");
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(2, executeTimeout, null);
            
            //make sure that the search/download branch was only executed twice (first time, plus second time for failed transaction)
            Assert.assertEquals(2, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   } 
   
   /**
    * @cerner.test.id 81152
    */
   @Test
   public void testDownloadTransactionCommunicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep RETRIEVE_before;
         BlockingInjectedStep RETRIEVE_HaadDownloadReadyStatusEvent_begin;
         BlockingInjectedStep RETRIEVE_HaadDownloadReadyStatusEvent_end;
         InjectedStep RETRIEVE_ReceiveAcknowledgementException;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() == 0)
                  {
                     //verify submission calls
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction will be in a POLLING state
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2) //and will stay in a polling state
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //search will be successful
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                          new LogPollMockTransaction(1)
                             .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                             .output(default_poll_id));
                     
                     //the haad server will be down on the download call
                  }
                  else
                  {
                     //assert the calls from the first retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction is still polling because if failed to download the first time
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //the search will return successfully again
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null)); 
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //this time the download will be successfull
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));

                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SetTransactionDownloadedMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0,  null)); 
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_HaadDownloadReadyStatusEvent_begin = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadReadyStatusEvent.class, 0, awaitTimeout);
            
            RETRIEVE_HaadDownloadReadyStatusEvent_end = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadReadyStatusEvent.class, null, awaitTimeout);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           //this works because these tests use the same file_id index as auth id index
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_ReceiveAcknowledgementException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", ReceiveAcknowledgmentException.class, 0);
            
            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            RETRIEVE_HaadDownloadReadyStatusEvent_begin.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_HaadDownloadReadyStatusEvent_begin.getExecutionCount() == 0)
                  {
                     //stop so that the download will fail the first time
                     haadServer.stop();
                  }
               }
            });
            
            RETRIEVE_HaadDownloadReadyStatusEvent_end.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_HaadDownloadReadyStatusEvent_end.getExecutionCount() == 0)
                  {
                     //start back up again
                     haadServer.start();
                  }
               }
            });
            
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  int index = RETRIEVE_afterAllDownloads.getExecutionCount();
                  
                  if(index == 0)
                  {
                     //make sure that the exception occurred once, and the ejs was not called
                     Assert.assertEquals(1, RETRIEVE_ReceiveAcknowledgementException.getExecutionCount());
                     Assert.assertEquals(0, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else if(index == 1)
                  {
                     //make sure that the ejs has now been called
                     Assert.assertEquals(1, RETRIEVE_ReceiveAcknowledgementException.getExecutionCount());
                     Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else
                  {
                     System.out.println("Should not have been called a third time - will fail below");
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(2, executeTimeout, null);
            
            //make sure that the search/download branch was only executed twice (first time, plus second time for failed transaction)
            Assert.assertEquals(2, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }   
   
   /**
    * @cerner.test.id 81132
    */
   @Test
   public void testSetTransactionDownloadedApplicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_HaadNackReceivedException;
         InjectedStep RETRIEVE_HaadAckReceivedEvent;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("POLLING"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new SearchTransactionsMockTransaction(1)
                           .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                           .output(0, buildFileHeaderXml(responseFileIds), null)); 
                  
                  HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                        new LogPollMockTransaction(1)
                           .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                           .output(default_poll_id));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new DownloadTransactionFileMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                  HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                        new ProcessPriorAuthMockTransaction(1)
                           .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                           .output(1));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new SetTransactionDownloadedMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(-4,  "system error"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           //this works because these tests use the same file_id index as auth id index
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_HaadNackReceivedException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", HaadNonacknowledgmentReceivedException.class, 0);
            
            RETRIEVE_HaadAckReceivedEvent = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", HaadAcknowledgmentReceivedEvent.class, 0);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            //make sure that the search/download branch was only executed once
            RETRIEVE_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  Assert.assertEquals(1, RETRIEVE_HaadNackReceivedException.getExecutionCount());
                  // AckReceivedEvent called 2 times(SearchTransaction, DownloadTransactionFile)
                  Assert.assertEquals(2, RETRIEVE_HaadAckReceivedEvent.getExecutionCount());
                  Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
               }
            });
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   } 
   
   /**
    * @cerner.test.id 81133
    */
   @Test
   public void testSetTransactionDownloadedCommunicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_ReceiveAcknowledgementException;
         InjectedStep RETRIEVE_HaadAckReceivedEvent;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("POLLING"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new SearchTransactionsMockTransaction(1)
                           .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                           .output(0, buildFileHeaderXml(responseFileIds), null)); 
                  
                  HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                        new LogPollMockTransaction(1)
                           .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                           .output(default_poll_id));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new DownloadTransactionFileMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                  HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                        new ProcessPriorAuthMockTransaction(1)
                           .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                           .output(1));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
                  
                  haadServer.stop();
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_ReceiveAcknowledgementException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", ReceiveAcknowledgmentException.class, 0);
            
            RETRIEVE_HaadAckReceivedEvent = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", HaadAcknowledgmentReceivedEvent.class, 0);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            //make sure that the search/download branch was only executed once
            RETRIEVE_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  Assert.assertEquals(1, RETRIEVE_ReceiveAcknowledgementException.getExecutionCount());
                  // AckReceivedEvent called 2 times(SearchTransaction, DownloadTransactionFile)
                  Assert.assertEquals(2, RETRIEVE_HaadAckReceivedEvent.getExecutionCount());
                  Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
               }
            });
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }   
   
   /**
    * @cerner.test.id 81153
    */
   @Test
   public void testMultipleDownloadTransactionApplicationFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_after;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_HaadNackReceivedException;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         InjectedStep RETRIEVE_beforeDownloadThreadCommit;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         int failedIndex;
         
         @Override
         protected int getTransactionCount() 
         {
            return 2;
         }
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[getTestRefIndex(event)], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_afterProcessDownload.getExecutionCount() == 0)
                  {
                     //the download will fail the first time, so don't update the transaction status
                  }
                  else
                  {
                     //set the file to completed (this is what the EJS would do in a production scenario)                  
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              //this works because these tests use the same file_id index as auth id index
                              .input(siHaadTransactionIds[failedIndex])
                              .output("COMPLETED"));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() == 0)
                  {
                     //make sure that all requests have been uploaded before doing retrieve
                     //this is purely an artificial delay introduced so that for the purposes of this test, 
                     //all files will be ready for download
                     UPLOAD_after.awaitExecutions(getTransactionCount(), executeTimeout);
                     
                     //verify submission calls to this point
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     failedIndex = getTestRefIndex(event);
                     
                     //the first transaction will be in a POLLING state
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2) //and will stay in a polling state
                              .input(siHaadTransactionIds[failedIndex])
                              .output("POLLING"));
                     
                     //both will be returned by search
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //the "failed" will fail to download, the others will be successful
                     for(int i=0; i<getTransactionCount(); i++)
                     {
                        if(i != failedIndex)
                        {
                           HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                                 new DownloadTransactionFileMockTransaction(1)
                                    .input(default_login, default_pwd, responseFileIds[i])
                                    .output(0, priorAuthFilenames[i], priorAuthBytes[i], null));
                           
                           HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                                 new ProcessPriorAuthMockTransaction(1)
                                    .input(priorAuthFilenames[i], priorAuthBytes[i], responseFileIds[i], default_poll_id)
                                    .output(1));
      
                           HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                                 new SetTransactionDownloadedMockTransaction(1)
                                    .input(default_login, default_pwd, responseFileIds[i])
                                    .output(0,  null));
                        }
                        else
                        {
                           HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                                 new DownloadTransactionFileMockTransaction(1)
                                    .input(default_login, default_pwd, responseFileIds[i])
                                    .output(-4, null, null, "system error"));
                        }
                     }
                  }
                  else if(RETRIEVE_before.getExecutionCount() == 1)
                  {
                     Assert.assertFalse(failedIndex == getTestRefIndex(event));
                     
                     //assert the calls from the first retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the second transaction is completed from the first time through
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2)
                              .input(siHaadTransactionIds[getTestRefIndex(event)])
                              .output("COMPLETED"));
                  }
                  else
                  {
                     //this time, the "failed" transaction will be successfully downloaded
                     Assert.assertEquals(failedIndex, getTestRefIndex(event));

                     //assert the calls from the second retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the first transaction is still polling because if failed to download the first time, and no search occurred the second time
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[getTestRefIndex(event)])
                              .output("POLLING"));
                     
                     //and the search will only return the "failed" first transaction
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds[failedIndex]), null)); 
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //which will be successfult this time
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[failedIndex])
                              .output(0, priorAuthFilenames[failedIndex], priorAuthBytes[failedIndex], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[failedIndex], priorAuthBytes[failedIndex], responseFileIds[failedIndex], default_poll_id)
                              .output(1));

                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SetTransactionDownloadedMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[failedIndex])
                              .output(0,  null)); 
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            //just to be used as a counter
            RETRIEVE_beforeDownloadThreadCommit = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadReadyStatusEvent(oenContext), -1);   //second-to-last, right before the transaction close
            
            RETRIEVE_HaadNackReceivedException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, "webservice:HaadWebservices/HaadWebservicesSoap12", HaadNonacknowledgmentReceivedException.class, 0);
            
            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            for(int i=0; i<getTransactionCount(); i++)
            {
               enqueuePriorRequest(i);
            }

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //as we receive each transaction on the submit comserver, set up for the submission calls for that transaction
                  int index = getTestRefIndex(event);
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[index], priorRequestFilenames[index])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[index], String.valueOf(0), "", null, transactionNbrs[index]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[index], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[index], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            final int transactionCount = getTransactionCount();
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  int index = RETRIEVE_afterAllDownloads.getExecutionCount();
                  
                  if(index == 0)
                  {
                     //make sure that all download threads completed before joining
                     Assert.assertEquals(transactionCount, RETRIEVE_beforeDownloadThreadCommit.getExecutionCount());
                     
                     //make sure that the exception occurred once, and the ejs call occurred for the other transaction
                     Assert.assertEquals(1, RETRIEVE_HaadNackReceivedException.getExecutionCount());
                     Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else if(index == 1)
                  {
                     //for the third transaction processed, the download step will be called a second time to 
                     //re-download the failed transaction
                     Assert.assertEquals(1, RETRIEVE_HaadNackReceivedException.getExecutionCount());
                     Assert.assertEquals(2, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else
                  {
                     System.out.println("Should not have been called a third time - will fail below");
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(3, executeTimeout, null);
            
            //make sure that the search/download branch was only executed twice (first time, plus second time for failed transaction)
            Assert.assertEquals(2, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }

   /**
    * @cerner.test.id 81146
    */
   @Test
   public void testSaveDownloadFailure()
   {
      final int awaitTimeout = seconds(240);
      final int executeTimeout = seconds(240);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_HaadSaveDownloadException;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() <= 3)
                  {
                     //verify submission calls
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction will be in a POLLING state
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2) //and will stay in a polling state
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //search will be successful
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     //the download call will be successful
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     //but the save download ejs call will fail (so the set downloaded will not be called)
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .exception(new RuntimeException("some exception in the EJS")));
                  }
                  else
                  {
                     //assert the calls from the first retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction is still polling because if failed to download the first time
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //the search will return successfully again
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null)); 
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                             .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                             .output(default_poll_id));
                     
                     //as will the download
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     //but this time the process call will be successful
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));

                     //and thus set downloaded will get called
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SetTransactionDownloadedMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0,  null)); 
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            HaadSaveDownloadException haadSaveDownloadException = new HaadSaveDownloadException(oenContext);
            haadSaveDownloadException.setSeverityLevel(3);
            haadSaveDownloadException.setTryCount(1);
            
            RETRIEVE_HaadSaveDownloadException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, haadSaveDownloadException, null);
            
            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  int index = RETRIEVE_afterAllDownloads.getExecutionCount();
                  
                  if(index <= 3)
                  {
                     //make sure that the exception occurred once, and the ejs was not called
                     Assert.assertEquals(index + 1, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(0, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else if(index == 4)
                  {
                     //make sure that the ejs has now been called
                     Assert.assertEquals(4, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else
                  {
                     System.out.println("Should not have been called a third time - will fail below");
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(4, executeTimeout, null);
            
            //make sure that the search/download branch was executed twice (first time, plus second time for failed transaction)
            Assert.assertEquals(4, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }
   
   /**
    * Tests continuous polling status of transactions queued in retrieval comchannel when
    * {@link HaadSaveDownloadException} is thrown due to {@link HaadPriorAuthorizationDelegate} call returns false.  
    */
   @Test
   public void testSaveDownloadDelegateCallFailureMultipleDownloads()
   {
      final int awaitTimeout = seconds(24000);
      final int executeTimeout = seconds(24000);
      // number of times the each transaction will fail to save downloaded file.
      final int deferCount = 100;
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_after;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_HaadSaveDownloadException;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         protected int getTransactionCount() 
         {
            return 5;
         }
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
            .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set the file to completed (this is what the EJS would do in a production scenario)                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() <= deferCount)
                  {
                     //verify submission calls
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction will be in a POLLING state
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(2) //and will stay in a polling state
                              .input(siHaadTransactionIds[getTestRefIndex(event)])
                              .output("POLLING"));
                     
                     //search will be successful
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     
                     for(int i=0; i<getTransactionCount(); i++)
                     {
                        HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                              new DownloadTransactionFileMockTransaction(1)
                                 .input(default_login, default_pwd, responseFileIds[i])
                                 .output(0, priorAuthFilenames[i], priorAuthBytes[i], null));
                        
                        // PriorAuthorizationDelegate call returns false, which will trigger HaadSaveDownloadException
                        HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                              new ProcessPriorAuthMockTransaction(1)
                                 .input(priorAuthFilenames[i], priorAuthBytes[i], responseFileIds[i], default_poll_id)
                                 .output(0));
                     }
                  }
                  else
                  {
                     //assert the calls from the first retrieve run
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     
                     //the transaction is still polling because if failed to download the first time
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                     
                     //the search will return successfully again
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null)); 
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN).register(
                           new LogPollMockTransaction(1)
                             .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                             .output(default_poll_id));
                     
                     //all three transactions will download/process/set downloaded
                     for(int i=0; i<getTransactionCount(); i++)
                     {
                        HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                              new DownloadTransactionFileMockTransaction(1)
                                 .input(default_login, default_pwd, responseFileIds[i])
                                 .output(0, priorAuthFilenames[i], priorAuthBytes[i], null));
                        
                        HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                              new ProcessPriorAuthMockTransaction(1)
                                 .input(priorAuthFilenames[i], priorAuthBytes[i], responseFileIds[i], default_poll_id)
                                 .output(1));
   
                        HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                              new SetTransactionDownloadedMockTransaction(1)
                                 .input(default_login, default_pwd, responseFileIds[i])
                                 .output(0,  null));
                     }
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            HaadSaveDownloadException haadSaveDownloadException = new HaadSaveDownloadException(oenContext);
            haadSaveDownloadException.setSeverityLevel(3);
            haadSaveDownloadException.setTryCount(1);
            
            RETRIEVE_HaadSaveDownloadException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, haadSaveDownloadException, null);
            
            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            for(int i=0; i<getTransactionCount(); i++)
            {
               enqueuePriorRequest(i);
            }
            
            startComserver();
            
            UPLOAD_before.awaitExecutions(getTransactionCount(), executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //as we receive each transaction on the submit comserver, set up for the submission calls for that transaction
                  int index = getTestRefIndex(event);
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[index], priorRequestFilenames[index])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[index], String.valueOf(0), "", null, transactionNbrs[index]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[index], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[index], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            UPLOAD_after.awaitExecutions(getTransactionCount(), executeTimeout);
            
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  int index = RETRIEVE_afterAllDownloads.getExecutionCount();
                  
                  if(index <= deferCount)
                  {
                     //make sure that the exception occurred once, and the ejs was not called
                     Assert.assertEquals((index + 1) * 5, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(0, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else if(index == deferCount + 1)
                  {
                     //make sure that the ejs has now been called
                     Assert.assertEquals(deferCount + 1 * 5, RETRIEVE_HaadSaveDownloadException.getExecutionCount());
                     Assert.assertEquals(5, RETRIEVE_afterProcessDownload.getExecutionCount());
                  }
                  else
                  {
                     System.out.println("Should not have been called a third time - will fail below");
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(deferCount + 1, executeTimeout, null);
            
            //make sure that the search/download branch was executed twice (first time, plus second time for failed transaction)
            Assert.assertEquals(deferCount + 1, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81134
    */
   @Test
   public void testJDBCExceptionRetrievingCurrentStatus()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() == 0)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(2)
                              .input(siHaadTransactionIds[0])
                              .exception(new JDBCException("JDBCException")));
                  }
                  else
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                  
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds[0]), null));
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                        .register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[0])
                              .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN)
                        .register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                              .output(1));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
               
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new SetTransactionDownloadedMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(0,  null));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadDownloadSavedEvent.class, 0);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
               
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  // make sure that message was skipped and HaadSaveDownloadEvent was not called
                  Assert.assertEquals(0, RETRIEVE_afterProcessDownload.getExecutionCount());
                  
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
               }
            });

            reopenComchannel(TEST_CHANNEL_NAME_RETRIEVAL, oenConfig, oenContext);
            
            RETRIEVE_after.awaitExecutions(2, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
               }
            });
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81147
    */
   @Test
   public void testJDBCExceptionUpdatingTransactionStatusToUPLOADED()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {         
         InjectedStep UPLOAD_before;
         BlockingInjectedStep UPLOAD_after;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_before;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  if(UPLOAD_before.getExecutionCount() == 0)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false)
                              .exception(new JDBCException("Test JDBCException updating status to UPLOADED")));
                  }
                  else
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
                     
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("POLLING"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new SearchTransactionsMockTransaction(1)
                           .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                           .output(0, buildFileHeaderXml(responseFileIds[0]), null));
                  
                  HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                     .register(
                        new LogPollMockTransaction(1)
                           .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                           .output(default_poll_id));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new DownloadTransactionFileMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                  HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN)
                     .register(
                        new ProcessPriorAuthMockTransaction(1)
                           .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                           .output(1));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //and set up for next round of calls                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                         new SetTransactionDownloadedMockTransaction(1)
                            .input(default_login, default_pwd, responseFileIds[0])
                            .output(0,  null));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadSavedEvent(oenContext), 0);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();

            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //verify calls to this point
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
               }
            });
            
            reopenComchannel(TEST_CHANNEL_NAME_SUBMISSION, oenConfig, oenContext);
            
            UPLOAD_after.awaitExecutions(2, executeTimeout, null);
            
            RETRIEVE_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  // verify and check message was processed.
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
               }
            });
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81139
    */
   @Test
   public void testJDBCExceptionUpdatingTransactionStatusToPOLLING()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {         
         InjectedStep UPLOAD_before;
         BlockingInjectedStep UPLOAD_after;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_before;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null));
                  
                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
                  
                  if(UPLOAD_before.getExecutionCount() == 0)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false)
                              .exception(new JDBCException("test JDBCException updating status to POLLING")));
                  }
                  else
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  if (ackMessageContext != null)
                  {
                     messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                     ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  }
                  else
                  {
                     messageHeaders = context.getMessageHeaders();
                     ackMessageHeaders = null;
                  }
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("POLLING"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new SearchTransactionsMockTransaction(1)
                           .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                           .output(0, buildFileHeaderXml(responseFileIds[0]), null));
                  
                  HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                     .register(
                        new LogPollMockTransaction(1)
                           .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                           .output(default_poll_id));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new DownloadTransactionFileMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                  HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN)
                     .register(
                        new ProcessPriorAuthMockTransaction(1)
                           .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                           .output(1));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //and set up for next round of calls                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                         new SetTransactionDownloadedMockTransaction(1)
                            .input(default_login, default_pwd, responseFileIds[0])
                            .output(0,  null));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadSavedEvent(oenContext), 0);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();

            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //verify calls to this point
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
               }
            });
            
            reopenComchannel(TEST_CHANNEL_NAME_SUBMISSION, oenConfig, oenContext);
            
            UPLOAD_after.awaitExecutions(2, executeTimeout, null);
            
            RETRIEVE_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  // verify and check message was processed.
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
               }
            });

         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81141
    */
   @Test
   public void testJDBCExceptionLoggingPoll()
   {
      new SingleUploadAndRetrieve(0)
      {
         InjectedStep RETRIEVE_HaadUpdateTroubleshootingInfoException;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector) 
         {
            super.createInjectionPoints(errorCollector);
            
            HaadUpdateTroubleshootingInfoException haadUpdateTroubleshootingInfoException = new HaadUpdateTroubleshootingInfoException(oenContext);
            haadUpdateTroubleshootingInfoException.setSeverityLevel(3);
            haadUpdateTroubleshootingInfoException.setTryCount(1);
           
            RETRIEVE_HaadUpdateTroubleshootingInfoException = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, haadUpdateTroubleshootingInfoException, null);
            
         };
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();
            
            startComserver();

            UPLOAD_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                           new UploadTransactionMockTransaction(1)
                              .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                              .output(0, null, null));

                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
                     .register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
               }
            });
            
            UPLOAD_afterUpload.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //verify calls to this point
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  //and set up for next round of calls
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
               }
            });
            
            RETRIEVE_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //verify calls to this point
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  //and set up for next round of calls
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("POLLING"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new SearchTransactionsMockTransaction(1)
                           .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                           .output(0, buildFileHeaderXml(responseFileIds[0]), null));

                  // throws exception when logging poll
                  HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                     .register(
                        new LogPollMockTransaction(1)
                           .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                           .exception(new JDBCException("Test JDBCException while logging poll")));
                  
                  // continues process(JDBCException while logging poll does not hault)
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new DownloadTransactionFileMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                  HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN)
                     .register(
                        new ProcessPriorAuthMockTransaction(1)
                           .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], 0)
                           .output(1));
               }
            });
            
            RETRIEVE_afterProcessDownload.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //verify calls to this point
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  //and set up for next round of calls                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                         new SetTransactionDownloadedMockTransaction(1)
                            .input(default_login, default_pwd, responseFileIds[0])
                            .output(0,  null));
               }
            });
            
            RETRIEVE_afterCompleted.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  Assert.assertEquals(1,  RETRIEVE_HaadUpdateTroubleshootingInfoException.getExecutionCount());
               }
            });
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81136
    */
   @Test
   public void testJDBCExceptionStoreRetrieveQueueId()
   {
      new SingleUploadAndRetrieve(0)
      {
         InjectedStep UPLOAD_HaadUpdateTroubleshootingInfoException;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                   .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
          
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
             @Override
                public void handle(OpenEngineEvent event)
                {
                   MessageContext context = ((MessageSentEvent) event).getMessageContext();
                   long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                   
                   // throws exception when storing retrieved queue id
                   HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                      .register(
                         new UpdateTransactionStatusMockTransaction(1)
                            .input(siHaadTransactionIds[0], comChannelQueueId)
                            .exception(new JDBCException("Test Exception while storing retrieved queue id")));
                }
             }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
             
             UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
                @Override
                public void handle(OpenEngineEvent event)
                {
                   MessageContext context = ((MessageSentEvent) event).getMessageContext();
                   final MessageHeaders messageHeaders;
                   final MessageHeaders ackMessageHeaders;

                   final AckMessageContext ackMessageContext = getAck(context);
                   if (ackMessageContext != null)
                   {
                      messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                      ackMessageHeaders = ackMessageContext.getMessageHeaders();
                   }
                   else
                   {
                      messageHeaders = context.getMessageHeaders();
                      ackMessageHeaders = null;
                   }
                   
                   // retrieve request si_message_log id if exists
                   Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                            null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                   // retrieve response si_message_log id if exists      
                   Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                         ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                   if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                   {
                      HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                         .register(
                            new UpdateTransactionStatusMockTransaction(1)
                               .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                   }
                }
             }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
             
             MessageSplitEvent uploadSplitEvent = new MessageSplitEvent(oenContext);
             uploadSplitEvent.setSplitLabel("upload");
             UPLOAD_afterUpload = new InjectableStep(oenConfig, oenContext, errorCollector)
                      .subscribe(TEST_CHANNEL_NAME_SUBMISSION, uploadSplitEvent, null, awaitTimeout);
             HaadUpdateTroubleshootingInfoException haadUpdateTroubleshootingInfoException = new HaadUpdateTroubleshootingInfoException(oenContext);
             haadUpdateTroubleshootingInfoException.setSeverityLevel(3);
             haadUpdateTroubleshootingInfoException.setTryCount(1);
             
             UPLOAD_HaadUpdateTroubleshootingInfoException = new InjectableStep(oenConfig, oenContext, errorCollector)
                   .subscribe(TEST_CHANNEL_NAME_SUBMISSION, haadUpdateTroubleshootingInfoException, null);
             
             RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                   .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), 0, awaitTimeout);
             
             RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
                   .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadSavedEvent(oenContext), 0, awaitTimeout);
             
             HaadFilterEvent completedFilterEvent = new HaadFilterEvent(oenContext);
             completedFilterEvent.setFilterName("oen.haad.transaction.status");
             completedFilterEvent.setFilterValue("COMPLETED");
             RETRIEVE_afterCompleted = new InjectableStep(oenConfig, oenContext, errorCollector)
                   .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         };
         
         @Override
         public void runSteps()
         {
            super.runSteps();
            
            //exception is emitted
            Assert.assertEquals(1, UPLOAD_HaadUpdateTroubleshootingInfoException.getExecutionCount());
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81142
    */
   @Test
   public void testJDBCExceptionStoreUploadMessageLogIds()
   {
      new SingleUploadAndRetrieve(0)
      {
         InjectedStep UPLOAD_HaadUpdateTroubleshootingInfoException;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_messageSentEventAfterAudit;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_ackReceivedEventAfterAudit;
         long auditMessageLogId = 111222;
         long ackAuditMessageLogId = 333444;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector) 
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
   
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            HaadUpdateTroubleshootingInfoException haadUpdateTroubleshootingInfoException = new HaadUpdateTroubleshootingInfoException(oenContext);
            haadUpdateTroubleshootingInfoException.setSeverityLevel(3);
            haadUpdateTroubleshootingInfoException.setTryCount(1);

            UPLOAD_HaadUpdateTroubleshootingInfoException = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, haadUpdateTroubleshootingInfoException, null);
            
            UPLOAD_messageSentEventAfterAudit = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  context.getMessageHeaders().set(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, auditMessageLogId);
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 1);
            
            AcknowledgmentReceivedEvent ackReceivedEvent = new AcknowledgmentReceivedEvent(oenContext);
            ackReceivedEvent.setApplicationProtocolName("Haad");
            UPLOAD_ackReceivedEventAfterAudit = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  AckMessageContext context = ((AcknowledgmentReceivedEvent) event).getMessageContext();
                  context.getMessageHeaders().set(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID, ackAuditMessageLogId);
               }
            }.subscribe(ackReceivedEvent, 1);
           
            MessageSplitEvent uploadSplitEvent = new MessageSplitEvent(oenContext);
            uploadSplitEvent.setSplitLabel("upload");
            UPLOAD_afterUpload = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, uploadSplitEvent, null, awaitTimeout);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadSavedEvent(oenContext), 0, awaitTimeout);
            
            HaadFilterEvent completedFilterEvent = new HaadFilterEvent(oenContext);
            completedFilterEvent.setFilterName("oen.haad.transaction.status");
            completedFilterEvent.setFilterValue("COMPLETED");
            RETRIEVE_afterCompleted = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         };
         
         @Override
         public void runSteps()
         {
            // throws JDBCException when storing upload message log ids
            HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
               .register(
                     new UpdateTransactionStatusMockTransaction(1)
                        .input(siHaadTransactionIds[0], auditMessageLogId, ackAuditMessageLogId)
                        .exception(new JDBCException("Test JDBCException while storing upload message log ids")));
            
            super.runSteps();
            
            //exception is emitted
            Assert.assertEquals(1, UPLOAD_HaadUpdateTroubleshootingInfoException.getExecutionCount());
         }
      }.execute();
   }
   
   /**
    * @cerner.test.id 81148
    */
   @Test
   public void testNotifyUploadResultEJSCallFailure()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {         
         InjectedStep UPLOAD_before;
         BlockingInjectedStep UPLOAD_after;
         InjectedStep RETRIEVE_before;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_afterProcessDownload;
         BlockingInjectedStep RETRIEVE_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //set up for the submission calls
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(0, null, null)); 
                  
                  if(UPLOAD_before.getExecutionCount() == 0)
                  {
                     //throw an exception on first call
                     HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0])
                              .exception(new RuntimeException()));
                  }
                  else if (UPLOAD_before.getExecutionCount() == 1)
                  {
                     //process in happy path
                     HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN).register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], String.valueOf(0), "", null, transactionNbrs[0]));
                     
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
                     
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN).register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "POLLING", false, false));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0);
            
            UPLOAD_afterMessageSent = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  long comChannelQueueId = ((Number[])context.getMessageHeaders().get(ComChannelMessageHeaderConstants.MESSAGE_HEADER_COMCHANNEL_QUEUE_IDS))[0].longValue();
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .input(siHaadTransactionIds[0], comChannelQueueId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION,  "comchannel://TestFileRetrievalOutbound{out}", MessageSentEvent.class, 0);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  messageHeaders = ackMessageContext.getAckSubjectMessage().getMessageHeaders();
                  ackMessageHeaders = ackMessageContext.getMessageHeaders();
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  if(requestSiMessageLogId != null && responseSiMessageLogId != null)
                  {
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], requestSiMessageLogId, responseSiMessageLogId));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  //and set up for next round of calls
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("POLLING"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new SearchTransactionsMockTransaction(1)
                           .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                           .output(0, buildFileHeaderXml(responseFileIds[0]), null));
                  
                  HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                     .register(
                        new LogPollMockTransaction(1)
                           .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                           .output(default_poll_id));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                        new DownloadTransactionFileMockTransaction(1)
                           .input(default_login, default_pwd, responseFileIds[0])
                           .output(0, priorAuthFilenames[0], priorAuthBytes[0], null));
                  
                  HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN)
                     .register(
                        new ProcessPriorAuthMockTransaction(1)
                           .input(priorAuthFilenames[0], priorAuthBytes[0], responseFileIds[0], default_poll_id)
                           .output(1));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, MessageFlowEvent.class, 0);
            
            RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //and set up for next round of calls                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new RetrieveSiHaadTransactionMockTransaction(1)
                           .input(siHaadTransactionIds[0])
                           .output("COMPLETED"));
                  
                  HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                     .register(
                         new SetTransactionDownloadedMockTransaction(1)
                            .input(default_login, default_pwd, responseFileIds[0])
                            .output(0,  null));
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadSavedEvent(oenContext), 0);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();

            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  // verify that retrieval comchannel was not called
                  Assert.assertEquals(0,RETRIEVE_before.getExecutionCount());
                  
                  // verify and check message was processed.
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
               }
            });
            
            reopenComchannel(TEST_CHANNEL_NAME_SUBMISSION, oenConfig, oenContext);
            
            // make sure transaction status was updated
            UPLOAD_after.awaitExecutions(2, executeTimeout, null);
            
            RETRIEVE_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  // verify and check message was processed.
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  // verify that retrieval comchannel was called only once
                  Assert.assertEquals(1,RETRIEVE_before.getExecutionCount());
               }
            });
         }
      }.execute();
   }
   
   @Test
   public void testBadEndpoint()
   {
      final int awaitTimeout = seconds(9000);
      final int executeTimeout = seconds(6000);
      
      new MockedHaadComserverTestCase()
      {
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_beforeRoute;
         BlockingInjectedStep UPLOAD_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         
         
         @Override
         protected Server createMockHaadServer()
         {
            com.cerner.fsi.oen.test.haad.mock.services.webservice.HaadWebservices implementor = 
                  new com.cerner.fsi.oen.test.haad.mock.services.webservice.HaadWebservices();
            JaxWsServerFactoryBean svrFactory = new JaxWsServerFactoryBean();
            svrFactory.setServiceClass(WebservicesSoap.class);
            svrFactory.setAddress("http://testing.wrong.domain");
            svrFactory.setServiceBean(implementor);
            svrFactory.setAddress("http://localhost:9090/HaadWebservices");
            svrFactory.setServiceName(new QName("https://www.shafafiya.org/v2/", "HaadWebservices", "tns"));
            // insert wrong endpoint name to trigger null ack message context
            svrFactory.setEndpointName(new QName("https://wrong.endping", "HaadWebservicesSoap12", "tns"));
            List<Feature> features = new ArrayList<Feature>();
            features.add(new WSAddressingFeature());
            features.add(new LoggingFeature());
            svrFactory.setFeatures(features);
            //svrFactory.getInInterceptors().add(new LoggingInInterceptor());
            //svrFactory.getOutInterceptors().add(new LoggingOutInterceptor());
            return svrFactory.create();
         }
         
         
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);

            MessageSplitEvent retrieveSplitEvent = new MessageSplitEvent(oenContext);
            retrieveSplitEvent.setSplitLabel("retrieve");
            UPLOAD_beforeRoute = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, retrieveSplitEvent, 0);
            
            UPLOAD_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), null, awaitTimeout);
            
            UPLOAD_afterMessageSent_message_log_Ids = new InjectableStep(oenConfig, oenContext, errorCollector){
               @Override
               public void handle(OpenEngineEvent event)
               {
                  MessageContext context = ((MessageSentEvent) event).getMessageContext();
                  final MessageHeaders messageHeaders;
                  final MessageHeaders ackMessageHeaders;

                  final AckMessageContext ackMessageContext = getAck(context);
                  
                  //verify ack message context is null
                  Assert.assertNull(ackMessageContext);
                  
                  messageHeaders = context.getMessageHeaders();
                  ackMessageHeaders = null;
                  
                  // retrieve request si_message_log id if exists
                  Long requestSiMessageLogId = (messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                           null : ((Number) messageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());

                  // retrieve response si_message_log id if exists      
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) != null ? 
                        ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue() : null);
                  
                  // make sure response message log id is null.
                  Assert.assertNull(responseSiMessageLogId);
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                        new UpdateTransactionStatusMockTransaction(1)
                           .inputRequestMsgLogId(siHaadTransactionIds[0], requestSiMessageLogId));
               }
            }.subscribe(TEST_CHANNEL_NAME_SUBMISSION, "webservice:HaadWebservices/HaadWebservicesSoap12", MessageSentEvent.class, 2);
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest();

            startComserver();
            
            UPLOAD_before.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {

                  HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
                     .register(
                           new NotifyUploadResultMockTransaction(1)
                              .input(authIds[0], "COMMFAILURE", "Communication Failure", null, transactionNbrs[0]));

                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLD_FAILED", false, true));
               }
            });
            
            UPLOAD_after.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //make sure there were no unexpected calls
                  HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                  
                  //and then make sure that the route branch wasn't executed
                  Assert.assertEquals(0, UPLOAD_beforeRoute.getExecutionCount());
               }
            });
         }
      }.execute();
   }
   
   private static Throwable getRootCause(Throwable t)
   {
      Throwable cause = t;
      while(cause.getCause() != null)
      {
         cause = cause.getCause();
      }
      
      return cause;
   }
   
   /**
    * Checks if the passed ComChannel is closed, and re-opens it.
    */
   private void reopenComchannel(String channelName, OenConfig oenConfig, OenContext oenContext)
   {
      int counter = 0;
      //  retrieve comchannel
      ComChannel comchannel = null;
      Collection<ComChannel> channels = oenConfig.getComChannelConfig().get(oenContext.getName()).getAllRegistered();
      for(ComChannel channel : channels)
      {
         if(channel.getName().equals(channelName))
         {
            comchannel = channel;
         }
      }

      //make sure comchannel is closed
      while(!comchannel.isClosed() && counter < 60)
      {
         try
         {
            counter++;
            Thread.sleep(1000);
         }
         catch (InterruptedException e)
         {
            Assert.fail(e.getMessage());
         }
      }
      
      Assert.assertTrue(comchannel.isClosed());
      
      // re-open comchannel
      try
      {
         comchannel.open();
      }
      catch (InterruptedException e)
      {
         System.out.println(e.getMessage());
      }
      
      //make sure comchannel is open
      while(!comchannel.isOpen() && counter < 60)
      {
         try
         {
            counter++;
            Thread.sleep(1000);
         }
         catch (InterruptedException e)
         {
            Assert.fail(e.getMessage());
         }
      }
      Assert.assertTrue(comchannel.isOpen() && comchannel.isActive());
   }
   
   /**
    * Used to retrieve AckMessageContext for retrieving Request/Response Message Log Ids
    * @param messageContext
    * @return AckMessagecontext
    */
   public static AckMessageContext getAck(MessageContext messageContext)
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
}
