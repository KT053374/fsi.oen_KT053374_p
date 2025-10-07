package com.cerner.fsi.oen.plugin.step.haad;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.step.StepManager;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;

/**
 * Unit test for {@link HaadSaveDownloadStep}
 * @author [System Integration]
 *
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadSaveDownloadStepTest implements HaadMessageHeaderConstants
{
   @Mock
   private StepManager mockedStepManager;
   
   @Captor
   private ArgumentCaptor<HaadDownloadSavedEvent> eventCapturingMatcher;
   
   @Spy
   private HaadSaveDownloadStep spyStep = new HaadSaveDownloadStep();
   
   private HaadDownloadReadyStatusEvent event;
   private FlowMessageContext messageContext;
   
   private static final String domain = "provide";
   

   @BeforeClass
   public static void initialize()
   {
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
   }

   @Before
   public void setUp() throws Exception
   {
      MockitoAnnotations.initMocks(this);
   }

   @After
   public void teadDown()
   {
      Mockito.reset(mockedStepManager);
   }
   
   private final HaadDownloadReadyStatusEvent buildEvent(String fileId, String fileName, byte[] fileContent, Double siHaadFilePollId)
   {
      FlowMessageContext parentFlowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().build();
      parentFlowMessageContext.getMessageHeaders().set(MESSAGE_HEADER_FILE_POLL_ID, siHaadFilePollId);
      messageContext = spy(parentFlowMessageContext.split("activateTransaction"));
      messageContext.getMessageHeaders().set(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_NAME, fileName);
      messageContext.getMessageHeaders().set(MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_CONTENT, fileContent);

      return new HaadDownloadReadyStatusEvent(messageContext, fileId);
   }

   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * Uses Uses request/reply  1202001.provide.priorAuthorizationSuccess.request/1202001.provide.priorAuthorizationSuccess.reply
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventWithSuccessDelagateCall() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", "existing_fileName_success", "file content".getBytes(), 10000.0);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);

      verify(spyStep.getStepManager(event), Mockito.times(1)).submitEvent(eventCapturingMatcher.capture());
      assertEquals(messageContext, eventCapturingMatcher.getValue().getMessageContext());
      assertEquals("123", eventCapturingMatcher.getValue().getFileId());
   }
   
   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * Uses Uses request/reply  1202001.provide.priorAuthorizationSuccessNullSiFilePollId.request/reply
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventWithSuccessDelagateCallAndNullSiHaadFilePollId() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", "existing_fileName_success", "file content".getBytes(), null);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);

      verify(spyStep.getStepManager(event), Mockito.times(1)).submitEvent(eventCapturingMatcher.capture());
      assertEquals(messageContext, eventCapturingMatcher.getValue().getMessageContext());
      assertEquals("123", eventCapturingMatcher.getValue().getFileId());
   }
   
   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * Uses request/reply  1202001.provide.priorAuthorizationFailure.request/1202001.provide.priorAuthorizationFailure.reply
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test(expected=HaadSaveDownloadException.class)
   public void testHandleEventWithFailedDelegateCall() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", "existing_fileName_failure", "file content".getBytes(), 10000.0);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);
   }
   
   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * Invokes exception condition by using non-existing request/reply
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test(expected = HaadSaveDownloadException.class)
   public void testHandleEventException() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", "none_existing_fileName", "file content".getBytes(), 10000.0);
      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);
   }
   
   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * with null file name and verifying EJS call was not made
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventNullFileName() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", null, "file content".getBytes(), 10000.0);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);

      verify(spyStep.getStepManager(event), Mockito.never()).submitEvent(eventCapturingMatcher.capture());
   }
   
   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * with null file content and verifying EJS call was not made
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventNullFileContent() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", "fileName", null, 10000.0);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);

      verify(spyStep.getStepManager(event), Mockito.never()).submitEvent(eventCapturingMatcher.capture());
   }
   
   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * with empty file name and verifying EJS call was not made
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventEmptyFileName() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", "", "file content".getBytes(), 10000.0);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);

      verify(spyStep.getStepManager(event), Mockito.never()).submitEvent(eventCapturingMatcher.capture());
   }
   
   /**
    * Tests {@link HaadSaveDownloadStep#handleEvent(com.cerner.fsi.oen.model.event.ProcessLevelEvent)}
    * with empty file content and verifying EJS call was not made
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventEmptyFileContent() throws OpenEngineException, InterruptedException
   {
      event = buildEvent("123", "fileName", new byte[0], 10000.0);

      Mockito.when(spyStep.getStepManager(event)).thenReturn(mockedStepManager);
      
      spyStep.handleEvent(event);

      verify(spyStep.getStepManager(event), Mockito.never()).submitEvent(eventCapturingMatcher.capture());
   }
}
