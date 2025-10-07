package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.Assert;

import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.common.servicelocator.ServiceProviderRegistrar;
import com.cerner.fsi.haad.dataaccess.SiHaadFilePollDBManager;
import com.cerner.fsi.haad.dataaccess.objects.HAADTransactionType;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.test.ProcessTestEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.system.jdbc.JDBCException;

/**
 * Unit test for {@link HaadCheckDownloadsReadyStep}
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadCheckDownloadsReadyStepTest implements HaadMessageHeaderConstants
{
   @Mock
   private StepManager mockedStepManager;
   
   @Mock
   private SiHaadFilePollDBManager mockedSiHaadFilePollDBManager;
   
   @Spy
   private FlowMessageContext spyContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
   
   @Spy
   private HaadCheckDownloadsReadyStep spyStep = new HaadCheckDownloadsReadyStep();
   
   @Captor
   private ArgumentCaptor<HaadDownloadReadyStatusEvent> eventCapturingMatcher;
   
   @Captor
   private ArgumentCaptor<HaadUpdateTroubleshootingInfoException> exceptionCapturingMatcher;
   
   private HaadCheckDownloadsReadyStep haadCheckDownloadsReadyStep = new HaadCheckDownloadsReadyStep();
   
   private ProcessTestEvent event;
   private FlowMessageContext splitContext;
   

   @Before
   public void setup()
   {
      MockitoAnnotations.initMocks(this);
      
      ServiceProviderRegistrar.getRegistrar()
         .bind(SiHaadFilePollDBManager.class)
         .toMockInstance(mockedSiHaadFilePollDBManager);
   }

   @After
   public void tearDown()
   {
      if(spyContext != null)
      {
         Mockito.reset(spyContext);
      }
      Mockito.reset(mockedStepManager);
      ServiceProviderRegistrar.getRegistrar().clearRuntimeBinding(SiHaadFilePollDBManager.class);
   }

   private final ProcessTestEvent buildEvent(String[] fileIds, String facilityIdent, int transactionType)
   {
      spyContext.getMessageExchange().getMessageHeaders().set(MESSAGE_HEADER_HAAD_RESPONSE_FILE_IDS, fileIds);
      spyContext.getMessageHeaders().set(MESSAGE_HEADER_POLL_CALLER_LICENSE, facilityIdent);
      spyContext.getMessageHeaders().set(MESSAGE_HEADER_POLL_TRANSACTION_TYPE, transactionType);
      splitContext = spyContext.split("downloadContext");
      when(spyContext.split("downloadContext")).thenReturn(splitContext);

      return new ProcessTestEvent(spyContext);
   }

   /**
    * Testing
    * {@link HaadCheckDownloadsReadyStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * with 3 testing fileIds and verifying number of split and event emit made.
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventWithFileIDs() throws OpenEngineException, InterruptedException
   {
      String[] fileIds = new String[] { "123", "456", "789" };
      event = buildEvent(fileIds, "testing facility id", 32);
      
      setUpMockSiHaadFilePollDBManager(spyContext, true);
      
      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      // Verifying that the split method was called 2 times while setting up the conditions.
      verify(spyContext, Mockito.times(2)).split("downloadContext");
      spyStep.handleEvent(event);

      // Verifying that the split method was called 3 times. (2 times for setting up the condition and 3 times while handling the event)
      verify(spyContext, Mockito.times(5)).split("downloadContext");
      verify(spyStep.getStepManager(event), Mockito.times(3)).submitEvent(eventCapturingMatcher.capture());

      List<HaadDownloadReadyStatusEvent> capturedEvent = eventCapturingMatcher.getAllValues();

      for (int i = 0; i < fileIds.length; ++i)
      {
         assertEquals(splitContext, capturedEvent.get(i).getMessageContext());
         assertEquals(fileIds[i], capturedEvent.get(i).getFileId());
      }
      
      verifyDataAccessCallAndHeaderUpdate(spyContext, true);
   }

   /**
    * Testing
    * {@link HaadCheckDownloadsReadyStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * with no fileIds stored, and verifying no split or event emit was made.
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventWithNoFileIDs() throws OpenEngineException, InterruptedException
   {
      String[] fileIds = new String[] {};
      event = buildEvent(fileIds, "testing facility id", 32);
      
      setUpMockSiHaadFilePollDBManager(spyContext, false);
      
      Mockito.reset(spyContext);
      spyStep.handleEvent(event);
      verify(spyContext, Mockito.times(0)).split("downloadContext");
      verify(spyStep.getStepManager(event), Mockito.times(0)).submitEvent(eventCapturingMatcher.capture());
      
      verifyDataAccessCallAndHeaderUpdate(spyContext, false);
   }
   
   /**
    * Testing 
    * {@link HaadCheckDownloadsReadyStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * with 3 testing fileIds and condition set to throw {@link HaadUpdateTroubleshootingInfoException} while logging poll  
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHaadUpdateTroubleshootingInfoException() throws OpenEngineException, InterruptedException
   {
      String[] fileIds = new String[] { "123", "456", "789" };
      event = buildEvent(fileIds, "testing facility id", 32);
      
      setUpMockSiHaadFilePollDBManager(spyContext, true);
      
      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      JDBCException testException = new JDBCException("test exception while logging poll"); 
      Mockito.when(mockedSiHaadFilePollDBManager
            .logPoll((String) spyContext.getMessageHeaders().get(MESSAGE_HEADER_POLL_CALLER_LICENSE),
                  HAADTransactionType.valueOf(((Number)spyContext.getMessageHeaders().get(MESSAGE_HEADER_POLL_TRANSACTION_TYPE)).intValue()),
                  true)).thenThrow(testException);
      
      // Verifying that the split method was called 2 times while setting up the conditions.
      verify(spyContext, Mockito.times(2)).split("downloadContext");
      spyStep.handleEvent(event);
      
      // 3 times for the files being processed, and 1 time for emitting an exception
      verify(spyStep.getStepManager(event), Mockito.times(4)).submitEvent(exceptionCapturingMatcher.capture());
      
      // there should be 4 things captured which are 3 events and 1 exception
      List<HaadUpdateTroubleshootingInfoException> capturedObjects = exceptionCapturingMatcher.getAllValues();
      HaadUpdateTroubleshootingInfoException capturedException = null;
      for( Object o : capturedObjects)
      {
         if(o instanceof HaadUpdateTroubleshootingInfoException)
         {
            capturedException = ((HaadUpdateTroubleshootingInfoException) o);
         }
      }
      Assert.assertEquals(MessageContextUtils.getFlowMessage(event.getMessageContext()), capturedException.getMessageContext());
      Assert.assertEquals(testException, capturedException.getCause());
   }
   
   /**
    * Testing {@link HaadCheckDownloadsReadyStep#getMaxDownloadsPerPoll()}
    * and {@link HaadCheckDownloadsReadyStep#setMaxDownloadsPerPoll(int)}
    * first with default value, then with system property value.
    */
   @Test
   public void testGetMaxDownloadsPerPollAndSetMaxDownloadsPerPoll()
   {
      // max downloads per poll is default to 32
      Assert.assertEquals(32, haadCheckDownloadsReadyStep.getMaxDownloadsPerPoll());
      
      // set max downloads per poll to 64 and check
      haadCheckDownloadsReadyStep.setMaxDownloadsPerPoll(64);
      Assert.assertEquals(64, haadCheckDownloadsReadyStep.getMaxDownloadsPerPoll());
      
      // set system property to 16
      System.setProperty("oen.step.haad.HaadCheckDownloadsReadyStep.maxDownloadsPerPoll", "16");
      
      // try setting max downloads per poll to 32, but this will set value to 16 from property
      haadCheckDownloadsReadyStep.setMaxDownloadsPerPoll(32);
      Assert.assertEquals(16, haadCheckDownloadsReadyStep.getMaxDownloadsPerPoll());
   }
   
   // Setting up mock behavior for SiHaadTransactionDBManager and verifying precondition of header.
   private void setUpMockSiHaadFilePollDBManager(MessageContext context, boolean successful)
   {
      Mockito.when(mockedSiHaadFilePollDBManager
            .logPoll((String) context.getMessageHeaders().get(MESSAGE_HEADER_POLL_CALLER_LICENSE),
                  HAADTransactionType.valueOf(((Number)context.getMessageHeaders().get(MESSAGE_HEADER_POLL_TRANSACTION_TYPE)).intValue()),
                  successful)).thenReturn((long) 10000);
   }

   // Verifying updateHaadTransaction call, and header update.
   private void verifyDataAccessCallAndHeaderUpdate(MessageContext context, boolean successful)
   {
      // verify call to dataaccess was made
      Mockito.verify(mockedSiHaadFilePollDBManager)
            .logPoll((String) context.getMessageHeaders().get(MESSAGE_HEADER_POLL_CALLER_LICENSE),
                  HAADTransactionType.valueOf(((Number)context.getMessageHeaders().get(MESSAGE_HEADER_POLL_TRANSACTION_TYPE)).intValue()),
                  successful);
      
      Assert.assertEquals((long)10000, ((Number)context.getMessageHeaders().get(MESSAGE_HEADER_FILE_POLL_ID)).longValue());
   }
}
