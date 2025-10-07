package com.cerner.fsi.oen.plugin.step.xml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import javax.xml.transform.Source;
import javax.xml.transform.sax.SAXSource;

import org.apache.commons.lang.StringUtils;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.GeneralMessageLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.AckMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageReceivedEvent;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.BytesToStringTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.xml.message.payload.SourceToStringTypeConverter;
import com.cerner.fsi.oen.xml.message.payload.StringToSAXSourceTypeConverter;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-xml-test.xml")
public class XmlUnescapeStepTest
{
   private static String authority = "surround.ip.devcerner.net";
   private XmlUnescapeStep step;

   @Before
   public void before()
   {
      step = new XmlUnescapeStep();
   }

   @After
   public void after()
   {
      step = null;
   }

   @Test
   public void testNoUnescaping() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      String payload = "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n" + "\"XML\" \r\n"
            + "|1111111111^^^MOIISMPI& \n" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r" + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r\n"
            + "1.2.3.4.3&ISO^MRN| \r\n" + "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r"
            + "'Validate' Escaped \n" + "\"XML\" \r\n";

      //Escape simple content
      String escappedPayload = StringUtils.replaceEach(payload, new String[] { "&", "<", ">", "'", "\"", "\r\n", "\n", "\r" },
            new String[] { "&amp;", "&lt;", "&gt;", "&apos;", "&quot;", "&#13;", "&#13;", "&#13;" });

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            escappedPayload).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source).payloadType(String.class).payload(
            escappedPayload).build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String rawConvertedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals(escappedPayload, rawConvertedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      rawConvertedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(escappedPayload, rawConvertedPayload);
   }

   @Test
   public void testSourceUnescapedNewlines() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setUnescapeNewlines(true);

      String element = "payload";
      String payload = "Made Up Payload &#13;" + "& Extra <> Characters &#13;&#10;" + "Just to &#13;" + "'Validate' Escaped \r\n"
            + "\"XML\" \n" + "|1111111111^^^MOIISMPI& &#13;" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& &#13;&#10;"
            + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& &#13;" + "1.2.3.4.3&ISO^MRN| &#13;" + "Made Up Payload &#13;&#10;"
            + "& Extra <> Characters &#13;" + "Just to \r\n" + "'Validate' Escaped &#13;&#10;" + "\"XML\" \n";

      //The test message has escaped simple content.
      String testMessage = new String("<" + element + " xmlns=\"" + "namespace" + "\" charset=\"UTF-8\"><![CDATA[" + payload
            + "]]></" + element + ">");
      StringToSAXSourceTypeConverter converter = new StringToSAXSourceTypeConverter();
      SAXSource saxSource = converter.convert(testMessage);

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new SourceToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(testMessage.getBytes()).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source).typeConverters(
            new SourceToStringTypeConverter("UTF-8")).payloadType(Source.class).payload(saxSource).build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      //The expected unescaped payload
      String expectedSimpleContent = "Made Up Payload \r" + "& Extra <> Characters \r" + "Just to \r" + "'Validate' Escaped \r"
            + "\"XML\" \r" + "|1111111111^^^MOIISMPI& \r" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r"
            + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r" + "1.2.3.4.3&ISO^MRN| \r" + "Made Up Payload \r"
            + "& Extra <> Characters \r" + "Just to \r" + "'Validate' Escaped \r" + "\"XML\" \r";

      String expectedPayload = new String("<?xml version=\"1.0\" encoding=\"UTF-8\"?><" + element + " xmlns=\"" + "namespace"
            + "\" charset=\"UTF-8\"><![CDATA[" + expectedSimpleContent + "]]></" + element + ">");

      String rawConvertedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      rawConvertedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);
   }

   @Test
   public void testStringUnescapedNewlines() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setUnescapeNewlines(true);

      String payload = "Made Up Payload &#13;" + "& Extra <> Characters &#13;&#10;" + "Just to &#13;" + "'Validate' Escaped \r\n"
            + "\"XML\" \n" + "|1111111111^^^MOIISMPI& &#13;" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& &#13;&#10;"
            + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& &#13;" + "1.2.3.4.3&ISO^MRN| &#13;" + "Made Up Payload &#13;&#10;"
            + "& Extra <> Characters &#13;" + "Just to \r\n" + "'Validate' Escaped &#13;&#10;" + "\"XML\" \n";

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            payload).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageReceivedEvent(source));

      String expectedSimpleContent = "Made Up Payload \r" + "& Extra <> Characters \r" + "Just to \r" + "'Validate' Escaped \r"
            + "\"XML\" \r" + "|1111111111^^^MOIISMPI& \r" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r"
            + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r" + "1.2.3.4.3&ISO^MRN| \r" + "Made Up Payload \r"
            + "& Extra <> Characters \r" + "Just to \r" + "'Validate' Escaped \r" + "\"XML\" \r";

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String unescappedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals(expectedSimpleContent, unescappedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      unescappedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(expectedSimpleContent, unescappedPayload);
   }

   @Test
   public void testSourceUnescapedXml() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setUnescapeXml(true);

      String element = "payload";
      String payload = "Made Up Payload & Extra <> Characters Just to 'Validate' Escaped \"XML\""
            + "|1111111111^^^MOIISMPI&1.2.3.4.1&ISO^MPI~2222222222^^^SSN&1.2.3.4.2&ISO^SSN~3333333333^^^MRN&1.2.3.4.3&ISO^MRN|"
            + "Made Up Payload & Extra <> Characters Just to 'Validate' Escaped \"XML\"";

      String escappedPayload = StringUtils.replaceEach(payload, new String[] { "&", "<", ">", "'", "\"" }, new String[] { "&amp;",
            "&lt;", "&gt;", "&apos;", "&quot;" });

      //The test message has escaped simple content.
      String testMessage = new String("<" + element + " xmlns=\"" + "namespace" + "\" charset=\"UTF-8\"><![CDATA["
            + escappedPayload + "]]></" + element + ">");
      StringToSAXSourceTypeConverter converter = new StringToSAXSourceTypeConverter();
      SAXSource saxSource = converter.convert(testMessage);

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new SourceToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(testMessage.getBytes()).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source).typeConverters(
            new SourceToStringTypeConverter("UTF-8")).payloadType(Source.class).payload(saxSource).build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      //The expected unescaped payload
      String expectedPayload = new String("<?xml version=\"1.0\" encoding=\"UTF-8\"?><" + element + " xmlns=\"" + "namespace"
            + "\" charset=\"UTF-8\"><![CDATA[" + payload + "]]></" + element + ">");

      String rawConvertedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      rawConvertedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);
   }

   @Test
   public void testStringUnescapedXml() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setUnescapeXml(true);

      String payload = "1. Made Up Payload & Extra <> Characters Just to 'Validate' Escaped \"XML\""
            + "2. Made Up Payload & Extra <> Characters Just to 'Validate' Escaped \"XML\""
            + "3. Made Up Payload & Extra <> Characters Just to 'Validate' Escaped \"XML\"";

      //Escape simple content
      String escappedPayload = StringUtils.replaceEach(payload, new String[] { "&", "<", ">", "'", "\"" }, new String[] { "&amp;",
            "&lt;", "&gt;", "&apos;", "&quot;" });

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            escappedPayload).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source).payloadType(String.class).payload(
            escappedPayload).build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String rawConvertedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      //Verify the original payload matches the converted payload.
      assertEquals(payload, rawConvertedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      rawConvertedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(payload, rawConvertedPayload);
   }

   @Test
   public void testStringUnescapedXmlAndNewline() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      step.setUnescapeXml(true);
      step.setUnescapeNewlines(true);

      String payload = "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n" + "\"XML\" \r\n"
            + "|1111111111^^^MOIISMPI& \n" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r" + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r\n"
            + "1.2.3.4.3&ISO^MRN| \r\n" + "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r"
            + "'Validate' Escaped \n" + "\"XML\" \r\n";

      //Escape payload
      String escappedPayload = StringUtils.replaceEach(payload, new String[] { "&", "<", ">", "'", "\"", "\r\n", "\n", "\r" },
            new String[] { "&amp;", "&lt;", "&gt;", "&apos;", "&quot;", "&#13;&#10;", "&#10;", "&#13;" });

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            escappedPayload).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source).payloadType(String.class).payload(
            escappedPayload).build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String rawConvertedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      String expectedPayload = StringUtils.replaceEach(payload, new String[] { "\r\n", "\n" }, new String[] { "\r", "\r" });

      //Verify the original payload matches the converted payload.
      assertTrue(step.isUnescapeXml());
      assertTrue(step.isUnescapeNewlines());
      assertEquals(expectedPayload, rawConvertedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      rawConvertedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);
   }

   @Test
   public void testStringUnescapedXmlAndNewline_IncorrectEscaping() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      step.setUnescapeXml(true);
      step.setUnescapeNewlines(true);

      String payload = "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n" + "\"XML\" \r\n"
            + "|1111111111^^^MOIISMPI& \n" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r" + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r\n"
            + "1.2.3.4.3&ISO^MRN| \r\n" + "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r"
            + "'Validate' Escaped \n" + "\"XML\" \r\n";

      //Escape payload incorrectly, so that &#13; is replaced with &amp;#13;
      String escappedPayload = StringUtils.replaceEach(payload, new String[] { "\r\n", "\n", "\r" }, new String[] { "&#13;&#10;",
            "&#10;", "&#13;" });

      escappedPayload = StringUtils.replaceEach(escappedPayload, new String[] { "&", "<", ">", "'", "\"" }, new String[] { "&amp;", "&lt;",
            "&gt;", "&apos;", "&quot;" });

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            escappedPayload).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source).payloadType(String.class).payload(
            escappedPayload).build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String rawConvertedPayload = ackMessageContext.getMessagePayload().getContent(String.class);

      String expectedPayload = StringUtils.replaceEach(payload, new String[] { "\r\n", "\n" }, new String[] { "\r", "\r" });

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      rawConvertedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);
   }

   @Test
   public void testUnsupportedContentType() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      Object payload = new Object();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(Object.class).payload(
            payload).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(Object.class)
            .payload(payload)
            .build();

      try
      {
         step.handle(new MessageReceivedEvent(source));
         fail("Expected UnsupportedTypeConversionException");
      }
      catch (GeneralMessageLevelException e)
      {
         assertTrue(e.getCause() instanceof UnsupportedTypeConversionException);
      }
   }

   @Test
   public void testNoAcknowledgementMessageContext() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      String payload = "Made Up Payload";

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            payload).build();

      try
      {
         step.handle(new MessageReceivedEvent(source));
      }
      catch (GeneralMessageLevelException e)
      {
         assertTrue(e.getCause() instanceof IllegalStateException);
         assertEquals("The step requires an acknowledgement message context.", e.getCause().getMessage());
      }
   }

}
