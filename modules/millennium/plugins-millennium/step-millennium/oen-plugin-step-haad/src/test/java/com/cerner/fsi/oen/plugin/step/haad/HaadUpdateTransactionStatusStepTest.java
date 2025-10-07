package com.cerner.fsi.oen.plugin.step.haad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.common.servicelocator.ServiceProviderRegistrar;
import com.cerner.fsi.haad.dataaccess.SiHaadTransactionDBManager;
import com.cerner.fsi.haad.dataaccess.objects.SiHaadTransaction;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.test.ProcessTestEvent;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.core.receiveack.AcknowledgmentReceivedEvent;
import com.cerner.junit.madhatter.code.CodeAttribute;
import com.cerner.junit.madhatter.code.MadhatterCodeRegistrar;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.junit.madhatter.enterprise.domain.mock.MockDomainDirectory;
import com.cerner.system.code.CodeSetUID;
import com.cerner.system.code.CodeUID;
import com.cerner.system.enterprise.domain.DomainDirectory;

/**
 * Unit test for HaadUpdateTransactionStatusStep using mocked SiHaadTransactionDBManager
 * 
 * @author [System Integration]
 */
@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-haad-test.xml")
public class HaadUpdateTransactionStatusStepTest
{
   @Mock
   private SiHaadTransactionDBManager MOCK_SI_HAAD_TRANSACTION_MANAGER;
   
   @Captor
   private ArgumentCaptor<SiHaadTransaction> siHaadTransactionCapturer;
   
   private final static String domain = "provide";
   private final Map<String, Object> headers = new HashMap<String, Object>();
   private HaadUpdateTransactionStatusStep haadUpdateTransactionStatusStep;
   private static String[] statusCodeCDFs;
   private static String[] codeDisplay;   
   
   private static final String QUALIFIED_DOMAIN = "provide";
   
   private static final CodeSetUID CS_4003346 = new CodeSetUID(QUALIFIED_DOMAIN, 4003346L);
   private static CodeUID    CS4003346_TESTCODE_UPLOADED = new CodeUID(QUALIFIED_DOMAIN, 2825041115L);
   private static CodeUID    CS4003346_TESTCODE_COMPLETED = new CodeUID(QUALIFIED_DOMAIN, 2825041116L);
   private static CodeUID    CS4003346_TESTCODE_UPLD_FAILED = new CodeUID(QUALIFIED_DOMAIN, 2825041175L);
   
   
   @BeforeClass
   public static void setup()
   {
      MockManager.addDomain(domain, "FSIAUTOTESTUSER");
      MockDomainDirectory mockddir = (MockDomainDirectory) DomainDirectory.getDirectory();
      mockddir.addDomain(domain, "FSIAUTOTESTUSER", TimeZone.getTimeZone("UTC"));
      
      statusCodeCDFs = new String[]{"UPLOADED", "COMPLETED", "UPLD_FAILED"};
      codeDisplay = new String[]{"testing uploaded", "testing completed", "testing upload failed"};

      MadhatterCodeRegistrar.registerCode(CS4003346_TESTCODE_UPLOADED.getId(), CodeAttribute.MEANING, statusCodeCDFs[0]);
      MadhatterCodeRegistrar.registerCode(CS4003346_TESTCODE_UPLOADED.getId(), CodeAttribute.DISPLAY, codeDisplay[0]);
      
      MadhatterCodeRegistrar.registerCode(CS4003346_TESTCODE_COMPLETED.getId(), CodeAttribute.MEANING, statusCodeCDFs[1]);
      MadhatterCodeRegistrar.registerCode(CS4003346_TESTCODE_COMPLETED.getId(), CodeAttribute.DISPLAY, codeDisplay[1]);
      
      MadhatterCodeRegistrar.registerCode(CS4003346_TESTCODE_UPLD_FAILED.getId(), CodeAttribute.MEANING, statusCodeCDFs[2]);
      MadhatterCodeRegistrar.registerCode(CS4003346_TESTCODE_UPLD_FAILED.getId(), CodeAttribute.DISPLAY, codeDisplay[2]);
      MadhatterCodeRegistrar.registerCodeSet(CS_4003346.getId(), CS4003346_TESTCODE_UPLOADED.getId(), CS4003346_TESTCODE_COMPLETED.getId(), CS4003346_TESTCODE_UPLD_FAILED.getId());
      
   }
   
   @Before
   public void setUp()
   {
      MockitoAnnotations.initMocks(this);
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID, 10000.0);
      ServiceProviderRegistrar.getRegistrar()
            .bind(SiHaadTransactionDBManager.class)
            .toMockInstance(MOCK_SI_HAAD_TRANSACTION_MANAGER);
   }

   @After
   public void tearDown()
   {
      ServiceProviderRegistrar.getRegistrar().clearRuntimeBinding(SiHaadTransactionDBManager.class);
      headers.clear();
   }

   /**
    * Tests/verifies call to dataaccess and header update with MessageLevelEvent
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventMessageLevelEvent() throws OpenEngineException, InterruptedException
   {
      for(int i = 0; i < statusCodeCDFs.length; ++i)
      {
         haadUpdateTransactionStatusStep = new HaadUpdateTransactionStatusStep();
         
         testAccessorAndMutator(i);
   
         final AckMessageContext ackMessageContext = new MessageContextTestHelper.DestinationAckMessageContextBuilder().headers(
               headers).build();
   
         AcknowledgmentReceivedEvent event = new AcknowledgmentReceivedEvent(ackMessageContext);
   
         setUpMockAndVerifyEmptyTransactionInHeader(event.getMessageContext());
   
         Date beforeStepCall = new Date();
         haadUpdateTransactionStatusStep.handleEvent(event);
         Date afterStepCall = new Date();
         verifyDataAccessCallAndHeaderUpdate(event.getMessageContext(), i, beforeStepCall, afterStepCall);
      }
   }

   /**
    * Tests/verifies call to dataaccess and header update with ProcessLevelEvent
    * 
    * @throws OpenEngineException
    * @throws InterruptedException
    */
   @Test
   public void testHandleEventProcessLevelEvent() throws OpenEngineException, InterruptedException
   {
      for(int i = 0; i < statusCodeCDFs.length; ++i)
      {
         haadUpdateTransactionStatusStep = new HaadUpdateTransactionStatusStep();
         
         testAccessorAndMutator(i);
   
         final FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
               .build();
   
         ProcessTestEvent event = new ProcessTestEvent(flowMessageContext);
   
         setUpMockAndVerifyEmptyTransactionInHeader(event.getMessageContext());
         
         Date beforeStepCall = new Date();
         haadUpdateTransactionStatusStep.handleEvent(event);
         Date afterStepCall = new Date();
         verifyDataAccessCallAndHeaderUpdate(event.getMessageContext(), i, beforeStepCall, afterStepCall);
      }
   }

   /**
    * Testing short circuiting when message context is marked as skipped.
    */
   @Test
   public void testMessageContextSkipped() throws OpenEngineException, InterruptedException
   {
      haadUpdateTransactionStatusStep = new HaadUpdateTransactionStatusStep();
      
      final FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .build();

      flowMessageContext.skip();

      ProcessTestEvent event = new ProcessTestEvent(flowMessageContext);

      haadUpdateTransactionStatusStep.handleEvent(event);

      // verify short circuited
      Mockito.verify(MOCK_SI_HAAD_TRANSACTION_MANAGER, Mockito.never()).updateSiHaadTransaction(
            Mockito.any(SiHaadTransaction.class));
   }

   // Precondition for the test.
   private void testAccessorAndMutator(int index)
   {
      // accessor and mutator
      assertNull(haadUpdateTransactionStatusStep.getStatusCodeCDF());
      haadUpdateTransactionStatusStep.setStatusCodeCDF(statusCodeCDFs[index]);
      assertEquals(statusCodeCDFs[index], haadUpdateTransactionStatusStep.getStatusCodeCDF());
   }

   // Setting up mock behavior for SiHaadTransactionDBManager and verifying precondition of header.
   private void setUpMockAndVerifyEmptyTransactionInHeader(MessageContext context)
   {
      Mockito.doNothing()
            .when(MOCK_SI_HAAD_TRANSACTION_MANAGER)
            .updateSiHaadTransaction(siHaadTransactionCapturer.capture());
      // verify header does not have transaction status yet
      assertEquals(null, (String) context.getMessageHeaders()
            .get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_STATUS));
   }

   // Verifying updateHaadTransaction call, and header update.
   private void verifyDataAccessCallAndHeaderUpdate(MessageContext context, int index, Date beforeStepCall, Date afterStepCall)
   {
      // verify call to dataaccess was made
      Mockito.verify(MOCK_SI_HAAD_TRANSACTION_MANAGER).updateSiHaadTransaction(siHaadTransactionCapturer.getValue());

      long expectedSiHaadTransactionId = ((Double)context.getMessageHeaders().get(
            HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_SI_HAAD_TRANSACTION_ID)).longValue();
      
      assertEquals(expectedSiHaadTransactionId, siHaadTransactionCapturer.getValue().getSiHaadTransactionId());
      assertEquals(codeDisplay[index], siHaadTransactionCapturer.getValue().getStatusCode().getDisplay());
      Date capturedDate; 
      
      if(index > 0 )
      {
         capturedDate = siHaadTransactionCapturer.getValue().getCompletedDtTm();
      }
      else
      {
         capturedDate = siHaadTransactionCapturer.getValue().getUploadDtTm();
      }
      
      Assert.assertTrue(capturedDate.after(beforeStepCall) || capturedDate.equals(beforeStepCall));
      Assert.assertTrue(capturedDate.before(afterStepCall) || capturedDate.equals(afterStepCall));
      
      // verify that header was updated
      assertEquals(
            statusCodeCDFs[index],
            (String) context.getMessageExchange()
                  .getMessageHeaders()
                  .get(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_TRANSACTION_STATUS));
   }
}
