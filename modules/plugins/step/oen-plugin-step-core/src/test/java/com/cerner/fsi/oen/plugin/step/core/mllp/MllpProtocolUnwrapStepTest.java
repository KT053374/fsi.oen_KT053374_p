
package com.cerner.fsi.oen.plugin.step.core.mllp;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageReceivedEvent;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-core-test.xml")
public class MllpProtocolUnwrapStepTest
{
   private static final char START_OF_BLOCK = '\u000b'; //(vt) 11 0x0b
   private static final char END_OF_BLOCK = '\u001c'; //(fs) 28 0x1c
   private static final char CARRIAGE_RETURN = 13; //(cr) 13  0x0d
   private MllpProtocolUnwrapStep step;

   @Before
   public void before()
   {
      step = new MllpProtocolUnwrapStep();
   }

   @After
   public void after()
   {
      step = null;
   }

   @Test
   public void testUnwrap_EmptyPayload() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      String payload = "";

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unwrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals("", unwrappedPayload);
   }

   @Test
   public void testUnwrap_NoCharacter() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder builder = new StringBuilder();
      builder.append(START_OF_BLOCK);
      builder.append(END_OF_BLOCK);
      builder.append(CARRIAGE_RETURN);

      //vtfscr
      String payload = builder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unwrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals(payload, unwrappedPayload);
   }

   @Test
   public void testUnwrap() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder builder = new StringBuilder();
      builder.append(START_OF_BLOCK);
      builder.append("MSH|^~\\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|");
      builder.append(CARRIAGE_RETURN);
      builder.append("ZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|");
      builder.append(CARRIAGE_RETURN);
      builder.append(END_OF_BLOCK);
      builder.append(CARRIAGE_RETURN);

      //vtMSH|^~\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|crZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|crfscr
      String payload = builder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unwrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      StringBuilder expectedPayloadBuilder = new StringBuilder();
      expectedPayloadBuilder.append("MSH|^~\\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|");
      expectedPayloadBuilder.append(CARRIAGE_RETURN);
      expectedPayloadBuilder.append("ZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|");
      expectedPayloadBuilder.append(CARRIAGE_RETURN);

      String expectedPayload = expectedPayloadBuilder.toString();

      //Verify the original payload matches the converted payload.
      assertEquals(payload.length() - 3, unwrappedPayload.length());
      assertEquals(expectedPayload, unwrappedPayload);
   }

   @Test
   public void testUnwrap_SingleCharacter() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder builder = new StringBuilder();
      builder.append(START_OF_BLOCK);
      builder.append("M");
      builder.append(END_OF_BLOCK);
      builder.append(CARRIAGE_RETURN);

      //vtMfscr
      String payload = builder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unwrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      String expectedPayload = "M";

      //Verify the original payload matches the converted payload.
      assertEquals(payload.length() - 3, unwrappedPayload.length());
      assertEquals(expectedPayload, unwrappedPayload);
   }

   @Test
   public void testUnwrap_MissingStartChar() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder builder = new StringBuilder();
      builder.append("MSH|^~\\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|");
      builder.append(CARRIAGE_RETURN);
      builder.append("ZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|");
      builder.append(CARRIAGE_RETURN);
      builder.append(END_OF_BLOCK);
      builder.append(CARRIAGE_RETURN);

      //MSH|^~\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|crZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|crfscr
      String payload = builder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unwrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the unconverted payload.
      assertEquals(payload.length(), unwrappedPayload.length());
      assertEquals(payload, unwrappedPayload);
   }

   @Test
   public void testUnwrap_MissingEndChar() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder builder = new StringBuilder();
      builder.append(START_OF_BLOCK);
      builder.append("MSH|^~\\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|");
      builder.append(CARRIAGE_RETURN);
      builder.append("ZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|");
      builder.append(CARRIAGE_RETURN);
      builder.append(CARRIAGE_RETURN);

      //vtMSH|^~\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|crZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|crcr
      String payload = builder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unwrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the unconverted payload.
      assertEquals(payload.length(), unwrappedPayload.length());
      assertEquals(payload, unwrappedPayload);
   }

   @Test
   public void testUnwrap_MissingEndCarriageReturn()
         throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      StringBuilder builder = new StringBuilder();
      builder.append(START_OF_BLOCK);
      builder.append("MSH|^~\\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|");
      builder.append(CARRIAGE_RETURN);
      builder.append("ZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|");
      builder.append(CARRIAGE_RETURN);
      builder.append(END_OF_BLOCK);

      //vtMSH|^~\&|CERNER||CMOP-CDB||20200109155626+0000||ORM^Q01|663-206|P|2.5.1|crZRQ|663-206|663-206|QRO01|^1^1|20200109155626+0000|crfs
      String payload = builder.toString();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class)
            .payload(payload)
            .build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unwrappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the unconverted payload.
      assertEquals(payload.length(), unwrappedPayload.length());
      assertEquals(payload, unwrappedPayload);
   }

}
