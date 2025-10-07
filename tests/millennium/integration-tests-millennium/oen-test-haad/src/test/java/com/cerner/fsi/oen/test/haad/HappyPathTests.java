
package com.cerner.fsi.oen.test.haad;

import static com.cerner.fsi.oen.test.haad.HaadComserverTestCase.seconds;

import org.junit.Assert;
import org.junit.Test;

import com.cerner.fsi.haad.dataaccess.objects.HAADTransactionType;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.DestinationMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageFlowEvent;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.MessageSentEvent;
import com.cerner.fsi.oen.plugin.connection.comchannel.ComChannelMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.audit.AuditMessageHeaderConstants;
import com.cerner.fsi.oen.plugin.step.core.message.MessageSplitEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadDownloadReadyStatusEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadDownloadSavedEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadFilterEvent;
import com.cerner.fsi.oen.plugin.step.haad.HaadTransactionActivatedEvent;
import com.cerner.fsi.oen.test.core.util.InjectableStep;
import com.cerner.fsi.oen.test.core.util.InjectableStep.BlockingInjectedStep;
import com.cerner.fsi.oen.test.core.util.InjectableStep.ErrorCollector;
import com.cerner.fsi.oen.test.core.util.InjectableStep.InjectedStep;
import com.cerner.fsi.oen.test.core.util.InjectableStep.BlockingInjectedStep.StepHandlerCallback;
import com.cerner.fsi.oen.test.haad.HaadComserverTestCase.MockedHaadComserverTestCase;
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

public class HappyPathTests
{
   
   /**
    * @cerner.test.id 81135
    */
   @Test
   public void testSingleUploadAndRetrieveSuccess()
   {
      new SingleUploadAndRetrieve(0).execute();
   }
   
   /**
    * @cerner.test.id 81150
    */
   @Test
   public void testSingleUploadAndRetrieveWarning()
   {
      new SingleUploadAndRetrieve(1).execute();
   }
   
   /**
    * @cerner.test.id 81156
    */
   @Test
   public void testSingleUploadReEnqueuingAndRetrieve()
   {
      final int reEnqueueCount = 1;
      
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {
         BlockingInjectedStep UPLOAD_before;
         BlockingInjectedStep UPLOAD_afterUpload;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         BlockingInjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_afterProcessDownload;
         InjectedStep RETRIEVE_after;
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
            MessageSplitEvent uploadSplitEvent = new MessageSplitEvent(oenContext);
            uploadSplitEvent.setSplitLabel("upload");
            UPLOAD_afterUpload = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, uploadSplitEvent, null, awaitTimeout);
            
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
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                        null : ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());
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
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), 0, awaitTimeout);
            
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
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadSavedEvent(oenContext), 0);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null);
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
            
            RETRIEVE_before.awaitExecutions(reEnqueueCount+1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  if(RETRIEVE_before.getExecutionCount() == 0)
                  {
                     //verify the upload calls
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);

                     //simulate a file which is not ready to download (search returns no results)
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new SearchTransactionsMockTransaction(reEnqueueCount) //once each pass
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, "", null));
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                        .register(
                           new LogPollMockTransaction(1)
                              .input(default_facilityId, HAADTransactionType.valueOf(32), false));
                  
                     //therefore, the file will remain in a status of POLLING for each pass (until the final check on the final pass)
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(reEnqueueCount * 2 + 1) //two times for each re-enqueue pass, and once for the final pass
                              .input(siHaadTransactionIds[0])
                              .output("POLLING"));
                  }
                  else if(RETRIEVE_before.getExecutionCount() == reEnqueueCount)
                  {
                     //this time, set up for a successful search and download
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
                              .input(priorAuthFilenames[0], priorAuthBytes[0],responseFileIds[0], default_poll_id)
                              .output(1));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                            new SetTransactionDownloadedMockTransaction(1)
                               .input(default_login, default_pwd, responseFileIds[0])
                               .output(0,  null));
                  }
               }
            });
            
            RETRIEVE_after.awaitExecutions(reEnqueueCount+1, awaitTimeout);
            
            //Processing is now done...verify
            
            //make sure that the download branch was only executed once
            Assert.assertEquals(1, RETRIEVE_afterProcessDownload.getExecutionCount());
            
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }
   

   /**
    * @cerner.test.id 81157
    */
   @Test
   public void testMultipleUploadAndConcurrentRetrieve()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_beforeDownloadThreadCommit;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         
         @Override
         protected int getTransactionCount() 
         {
            return 3;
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
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                        null : ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());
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
                     //make sure that all requests have been uploaded before doing retrieve
                     //this is purely an artificial delay introduced so that for the purposes of this test, no
                     //re-enqueueing will occur
                     UPLOAD_after.awaitExecutions(getTransactionCount(), executeTimeout);
                     //verify calls to this point
                     HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     //only the first transaction will get a "POLLING" response - the other two will be "COMPLETED" by this point already
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[getTestRefIndex(event)])
                              .output("POLLING"));
                     
                     //and then set up for search/download for all transactions (only the first transaction will actually do a search)
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                        .register(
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
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), 0);
            
            //just to be used as a counter
            RETRIEVE_beforeDownloadThreadCommit = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadReadyStatusEvent(oenContext), -1);   //second-to-last, right before the transaction close
            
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
                  
                  //this should only be called once, but just in case...
                  if(index == 0)
                  {
                     //make sure that all download threads completed before joining
                     Assert.assertEquals(transactionCount, RETRIEVE_beforeDownloadThreadCommit.getExecutionCount());

                     //mark all transactions as completed - in the real world, this would be set by the EJS
                     for(int i=0; i<getTransactionCount(); i++)
                     {
                        if(i == getTestRefIndex(event))
                        {
                           //the thread calling the search will only have 1 check of the transaction status remaining
                           HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                              .register(new RetrieveSiHaadTransactionMockTransaction(1)
                                 .input(siHaadTransactionIds[i])
                                 .output("COMPLETED"));
                        }
                        else
                        {
                           //the other transactions will check at the beginning and end of processing
                           HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                              .register(new RetrieveSiHaadTransactionMockTransaction(2)
                                 .input(siHaadTransactionIds[i])
                                 .output("COMPLETED"));
                        }
                     }
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(getTransactionCount(), executeTimeout, null);
            
            //make sure that the search/download branch was only executed for one of the transactions
            Assert.assertEquals(1, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }
   
   /**
    * Tests that when there are multiple concurrent message for the same facility that only one
    * is allowed to go into the search branch
    * @cerner.test.id 81155
    */
   @Test
   public void testMultiThreaded_BlockedByBroker()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_before;
         InjectedStep RETRIEVE_beforeDownloadThreadCommit;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         
         @Override
         protected int getTransactionCount() 
         {
            return 2;
         }
         
         @Override
         protected String[] getTemplateInputFileNames()
         {
            return new String[] { TEMPLATE_INPUT_FILE_NAME_SUBMISSION, "mock-oen-test-haad-file-retrieval-template-input-multithreaded.xml" };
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
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                        null : ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());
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
               private volatile int count = 0;
               
               @Override
               public void handle(OpenEngineEvent event)
               {
                  synchronized(this)
                  {
                     count++;
                     if(count == 1)
                     {
                        //make sure that all requests have been uploaded before doing retrieve
                        //this is purely an artificial delay introduced so that for the purposes of this test, no
                        //re-enqueueing will occur
                        UPLOAD_after.awaitExecutions(getTransactionCount(), executeTimeout);
                        
                        //verify calls to this point
                        HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                        
                        
                        //The first transaction will go through the search/download flow
                        HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                           .register(
                              new RetrieveSiHaadTransactionMockTransaction(1)
                                 .input(siHaadTransactionIds[getTestRefIndex(event)])
                                 .output("POLLING"));
                        
                        HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                           .register(
                              new SearchTransactionsMockTransaction(1)
                                 .input(default_login, default_pwd, default_facilityId, SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                                 .output(0, buildFileHeaderXml(responseFileIds), null));  
                        
                        HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                           .register(
                              new LogPollMockTransaction(1)
                                 .input(default_facilityId, HAADTransactionType.valueOf(32), true)
                                 .output(default_poll_id));
                        
                        //both transactions will download/process/set downloaded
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
                     else if(count == 2)
                     {
                        //The second transaction will not search because there is already an active transaction, 
                        //so it will be in a POLLING status both times
                        HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                           .register(
                              new RetrieveSiHaadTransactionMockTransaction(2)
                                 .input(siHaadTransactionIds[getTestRefIndex(event)])
                                 .output("POLLING"));
                        
                        //introduce a slight artificial delay to make sure that the first transaction makes it
                        //to the broker first
                        try
                        {
                           Thread.sleep(200);
                        }
                        catch (InterruptedException e)
                        {
                           e.printStackTrace();
                           Assert.fail(e.getMessage());
                        }
                     }
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), 0);
            
            //just to be used as a counter
            RETRIEVE_beforeDownloadThreadCommit = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadReadyStatusEvent(oenContext), -1);   //second-to-last, right before the transaction close
            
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
                  
                  //this should only be called once (checked below), but just in case...
                  if(index == 0)
                  {
                     //make sure that all download threads completed before joining
                     Assert.assertEquals(transactionCount, RETRIEVE_beforeDownloadThreadCommit.getExecutionCount());
                     
                     //insert a slight artificial delay to make sure that the second transaction has already
                     //checked the status the second time before the files are downloaded/completed
                     try
                     {
                        Thread.sleep(300);
                     }
                     catch (InterruptedException e)
                     {
                        e.printStackTrace();
                        Assert.fail(e.getMessage());
                     }

                     //mark all transactions as completed - in the real world, this would be set by the EJS
                     for(int i=0; i<getTransactionCount(); i++)
                     {
                        if(i == getTestRefIndex(event))
                        {
                           //the thread calling the search will only have 1 check of the transaction status remaining
                           HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                              .register(new RetrieveSiHaadTransactionMockTransaction(1)
                                 .input(siHaadTransactionIds[i])
                                 .output("COMPLETED"));
                        }
                        else
                        {
                           //the other transactions will check at the beginning and end of processing
                           HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                              .register(new RetrieveSiHaadTransactionMockTransaction(2)
                                 .input(siHaadTransactionIds[i])
                                 .output("COMPLETED"));
                        }
                     }
                  }
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(getTransactionCount()+1, executeTimeout, null);
            
            //make sure that the search/download branch was only executed for one of the transactions
            Assert.assertEquals(1, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }
   
   /**
    * Tests that when there are multiple messages with different facilities, that both are allowed
    * to execute the search branch concurrently
    * @cerner.test.id 81145
    */
   @Test
   public void testMultiThreaded_ConcurrentSearch()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(90);
      
      new MockedHaadComserverTestCase()
      {         
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_after;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         InjectedStep RETRIEVE_before;
         @SuppressWarnings("unused")
         InjectedStep RETRIEVE_transactionActivated;
         BlockingInjectedStep RETRIEVE_afterAllDownloads;
         BlockingInjectedStep RETRIEVE_after;
         
         @Override
         protected int getTransactionCount() 
         {
            return 2;
         }
         
         @Override
         protected String[] getTemplateInputFileNames()
         {
            return new String[] { TEMPLATE_INPUT_FILE_NAME_SUBMISSION, "mock-oen-test-haad-file-retrieval-template-input-multithreaded.xml" };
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
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                        null : ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());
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
                  synchronized(this)
                  {
                     if(RETRIEVE_before.getExecutionCount() == 0)
                     {
                        //make sure that all requests have been uploaded before doing retrieve
                        //this is purely an artificial delay introduced so that for the purposes of this test, no
                        //re-enqueueing will occur
                        UPLOAD_after.awaitExecutions(getTransactionCount(), executeTimeout);
                        
                        //verify calls to this point
                        HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
                     }
                     
                     HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                        .register(
                           new RetrieveSiHaadTransactionMockTransaction(1)
                              .input(siHaadTransactionIds[getTestRefIndex(event)])
                              .output("POLLING"));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                        .register(
                           new SearchTransactionsMockTransaction(1)
                              .input(default_login, default_pwd, "FAC"+getTestRefIndex(event), SearchTransactionsMockTransaction.TRANSACTION_ID_PRIOR_AUTHORIZATION)
                              .output(0, buildFileHeaderXml(responseFileIds[getTestRefIndex(event)]), null));  
                     
                     HaadComserverServiceMocks.siHaadFilePollDBManager(TEST_DOMAIN)
                        .register(
                           new LogPollMockTransaction(1)
                              .input("FAC"+getTestRefIndex(event), HAADTransactionType.valueOf(32), true)
                              .output(default_poll_id));
                     
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new DownloadTransactionFileMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[getTestRefIndex(event)])
                              .output(0, priorAuthFilenames[getTestRefIndex(event)], priorAuthBytes[getTestRefIndex(event)], null));
                     
                     HaadComserverServiceMocks.processPriorAuth(TEST_DOMAIN).register(
                           new ProcessPriorAuthMockTransaction(1)
                              .input(priorAuthFilenames[getTestRefIndex(event)], priorAuthBytes[getTestRefIndex(event)], responseFileIds[getTestRefIndex(event)], default_poll_id)
                              .output(1));
   
                     HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN).register(
                           new SetTransactionDownloadedMockTransaction(1)
                              .input(default_login, default_pwd, responseFileIds[getTestRefIndex(event)])
                              .output(0,  null));
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), 0);
            
            RETRIEVE_transactionActivated = new InjectableStep(oenConfig, oenContext, errorCollector)
            {
               //can't use execution count because it doesn't get incremented 
               //until after the handle method returns
               private volatile int count = 0; 
               
               public void handle(OpenEngineEvent event) throws OpenEngineException, InterruptedException 
               {
                  //make sure that there are actually multiple transactions in the search branch concurrently
                  count++;
                  
                  if(count == 1)
                  {
                     //artificially pause the first transaction to make 
                     //sure that the second has time to start
                     Thread.sleep(500);
                     
                     //make sure the second search branch is active
                     Assert.assertEquals(2, count);
                  }
               }
            }.subscribe(TEST_CHANNEL_NAME_RETRIEVAL, HaadTransactionActivatedEvent.class, 0);
            
            RETRIEVE_afterAllDownloads = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadTransactionActivatedEvent(oenContext), null, awaitTimeout);
            
            RETRIEVE_after = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), null, awaitTimeout);
         }
         
         @Override
         public void runSteps()
         {
            for(int index=0; index<getTransactionCount(); index++)
            {
               enqueuePriorRequest(default_login, default_pwd, priorRequestFilenames[index], priorRequestBytes[index], authIds[index], "FAC"+index, true, transactionNbrs[index], siHaadTransactionIds[index], index);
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
            
            RETRIEVE_afterAllDownloads.awaitExecutions(1, executeTimeout, new StepHandlerCallback()
            {
               @Override
               public void handle(OpenEngineEvent event)
               {
                  //mark the transaction as completed - in the real world, this would be set by the EJS
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(new RetrieveSiHaadTransactionMockTransaction(1)
                        .input(siHaadTransactionIds[getTestRefIndex(event)])
                        .output("COMPLETED"));
               }
            });
            
            //pause the test thread until the comserver completes processing all transactions
            RETRIEVE_after.awaitExecutions(getTransactionCount(), executeTimeout, null);
            
            //make sure that the search/download branch was executed twice
            Assert.assertEquals(2, RETRIEVE_afterAllDownloads.getExecutionCount());
            
            //now that all messages have been processed, check all calls
            HaadComserverServiceMocks.assertCalls(TEST_DOMAIN);
         }
      }.execute();
   }
   
   
   /**
    * @cerner.test.id 81154
    */
   @Test
   public void testUploadCancelMessage()
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      new MockedHaadComserverTestCase()
      {
         BlockingInjectedStep UPLOAD_before;
         InjectedStep UPLOAD_beforeRoute;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent;
         @SuppressWarnings("unused")
         InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
         BlockingInjectedStep UPLOAD_after;
         @Override
         public void createInjectionPoints(ErrorCollector errorCollector)
         {
            UPLOAD_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, new MessageFlowEvent(oenContext), 0, awaitTimeout);

            MessageSplitEvent retrieveSplitEvent = new MessageSplitEvent(oenContext);
            retrieveSplitEvent.setSplitLabel("retrieve");
            UPLOAD_beforeRoute = new InjectableStep(oenConfig, oenContext, errorCollector)
                     .subscribe(TEST_CHANNEL_NAME_SUBMISSION, retrieveSplitEvent, 0);
            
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
                  Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                        null : ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());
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
         }
         
         @Override
         public void runSteps()
         {
            enqueuePriorRequest(default_login, default_pwd, priorRequestFilenames[0], priorRequestBytes[0], authIds[0], default_facilityId, false, transactionNbrs[0], siHaadTransactionIds[0], 0);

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
                              .input(authIds[0], String.valueOf(0), null, null, transactionNbrs[0]));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "UPLOADED", true, false));
                  
                  HaadComserverServiceMocks.siHaadTransactionDBManager(TEST_DOMAIN)
                     .register(
                           new UpdateTransactionStatusMockTransaction(1)
                              .input(siHaadTransactionIds[0], TEST_DOMAIN, "COMPLETED", false, true));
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
   
   protected static class SingleUploadAndRetrieve extends MockedHaadComserverTestCase
   {
      final int awaitTimeout = seconds(90);
      final int executeTimeout = seconds(60);
      
      BlockingInjectedStep UPLOAD_before;
      InjectedStep UPLOAD_afterMessageSent;
      InjectedStep UPLOAD_afterMessageSent_message_log_Ids;
      BlockingInjectedStep UPLOAD_afterUpload;
      BlockingInjectedStep RETRIEVE_before;
      BlockingInjectedStep RETRIEVE_afterProcessDownload;
      BlockingInjectedStep RETRIEVE_afterCompleted;
      int resultCode;
      
      public SingleUploadAndRetrieve(int resultCode)
      {
         this.resultCode = resultCode;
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
               Long responseSiMessageLogId = (ackMessageHeaders != null && ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID) == null ? 
                     null : ((Number) ackMessageHeaders.get(AuditMessageHeaderConstants.MESSAGE_HEADER_AUDIT_MESSAGE_LOG_ID)).longValue());
               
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
         
         RETRIEVE_before = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new MessageFlowEvent(oenContext), 0, awaitTimeout);
         
         RETRIEVE_afterProcessDownload = new InjectableStep(oenConfig, oenContext, errorCollector)
                  .subscribe(TEST_CHANNEL_NAME_RETRIEVAL, new HaadDownloadSavedEvent(oenContext), 0, awaitTimeout);
         
         HaadFilterEvent completedFilterEvent = new HaadFilterEvent(oenContext);
         completedFilterEvent.setFilterName("oen.haad.transaction.status");
         completedFilterEvent.setFilterValue("COMPLETED");
         RETRIEVE_afterCompleted = new InjectableStep(oenConfig, oenContext, errorCollector)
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
               HaadComserverServiceMocks.haadWebservices(TEST_DOMAIN)
                  .register(
                        new UploadTransactionMockTransaction(1)
                           .input(default_login, default_pwd, priorRequestBytes[0], priorRequestFilenames[0])
                           .output(resultCode, null, null));

               HaadComserverServiceMocks.notifyUploadResult(TEST_DOMAIN)
                  .register(
                        new NotifyUploadResultMockTransaction(1)
                           .input(authIds[0], String.valueOf(resultCode), "", null, transactionNbrs[0]));
               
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
            }
         });
      }
   }
   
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
