
package com.cerner.fsi.oen.plugin.step.core.mllp;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageFlowEvent;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-core-test.xml")
public class MllpProtocolWrapStepTest
{

   private static final char START_OF_BLOCK = '\u000b'; //(vt) 11 0x0b
   private static final char END_OF_BLOCK = '\u001c'; //(fs) 28 0x1c
   private static final char CARRIAGE_RETURN = 13; //(cr) 13  0x0d
   private MllpProtocolWrapStep step;

   @Before
   public void before()
   {
      step = new MllpProtocolWrapStep();
   }

   @After
   public void after()
   {
      step = null;
   }

   @Test
   public void testWrap_EmptyPayload() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      String payload = "";

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String wrappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals("", wrappedPayload);
   }

   @Test
   public void testWrap_SingleCharacter() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder payloadBuilder = new StringBuilder();
      payloadBuilder.append("M");

      //M
      String payload = payloadBuilder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String wrappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      StringBuilder expectedPayloadBuilder = new StringBuilder();
      expectedPayloadBuilder.append(START_OF_BLOCK);
      expectedPayloadBuilder.append("M");
      expectedPayloadBuilder.append(END_OF_BLOCK);
      expectedPayloadBuilder.append(CARRIAGE_RETURN);

      String expectedPayload = expectedPayloadBuilder.toString();

      //Verify the original payload matches the converted payload.
      assertEquals(payload.length() + 3, wrappedPayload.length());
      assertEquals(expectedPayload, wrappedPayload);
   }

   @Test
   public void testWrap() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder payloadBuilder = new StringBuilder();
      payloadBuilder.append("MSH|^~\\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|");
      payloadBuilder.append(CARRIAGE_RETURN);
      payloadBuilder.append("ZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|");
      payloadBuilder.append(CARRIAGE_RETURN);

      //MSH|^~\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|\rZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|\r
      String payload = payloadBuilder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String wrappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      StringBuilder expectedPayloadBuilder = new StringBuilder();
      expectedPayloadBuilder.append(START_OF_BLOCK);
      expectedPayloadBuilder.append("MSH|^~\\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|");
      expectedPayloadBuilder.append(CARRIAGE_RETURN);
      expectedPayloadBuilder.append("ZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|");
      expectedPayloadBuilder.append(CARRIAGE_RETURN);
      expectedPayloadBuilder.append(END_OF_BLOCK);
      expectedPayloadBuilder.append(CARRIAGE_RETURN);

      String expectedPayload = expectedPayloadBuilder.toString();

      //Verify the original payload matches the converted payload.
      assertEquals(payload.length() + 3, wrappedPayload.length());
      assertEquals(expectedPayload, wrappedPayload);
   }

}
