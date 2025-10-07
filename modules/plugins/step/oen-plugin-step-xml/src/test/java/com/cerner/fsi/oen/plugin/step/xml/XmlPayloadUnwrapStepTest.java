package com.cerner.fsi.oen.plugin.step.xml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import javax.xml.transform.Source;
import javax.xml.transform.sax.SAXSource;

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
public class XmlPayloadUnwrapStepTest
{
   private XmlPayloadUnwrapStep step;
   private String element;

   @Before
   public void before()
   {
      element = "payload";

      step = new XmlPayloadUnwrapStep();
      step.setElementName(element);
   }

   @After
   public void after()
   {
      step = null;
      element = null;
   }

   @Test
   public void testUnwrapSource() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      String payload = "Made Up Payload";

      String message = new String("<" + element + " xmlns=\"" + "namespace" + "\" charset=\"UTF-8\">" + payload + "</" + element
            + ">");
      StringToSAXSourceTypeConverter converter = new StringToSAXSourceTypeConverter();
      SAXSource saxSource = converter.convert(message);

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new SourceToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(
            message.getBytes()).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source).typeConverters(
            new SourceToStringTypeConverter("UTF-8")).payloadType(Source.class).payload(
            saxSource).build();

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
   public void testUnwrapStringSourceCDATA() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      String wrappedPayload = "<![CDATA[Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\"]]>"
         + "<![CDATA[|1111111111^^^MOIISMPI&1.2.3.4.1&ISO^MPI~2222222222^^^SSN&1.2.3.4.2&ISO^SSN~3333333333^^^MRN&1.2.3.4.3&ISO^MRN|]]>"
         + "<![CDATA[Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\"]]>";
      
      String message = new String("<" + element + " xmlns=\"" + "namespace" + "\" charset=\"UTF-8\">" + wrappedPayload + "</"
            + element + ">");

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            message).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(message)
            .build();

      step.handle(new MessageReceivedEvent(source));

      AckMessageContext ackMessageContext = MessageContextUtils.getAckMessage(source);

      String rawConvertedPayload = ackMessageContext.getMessagePayload().getContent(String.class);
      
      String expectedPayload = "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\""
         + "|1111111111^^^MOIISMPI&1.2.3.4.1&ISO^MPI~2222222222^^^SSN&1.2.3.4.2&ISO^SSN~3333333333^^^MRN&1.2.3.4.3&ISO^MRN|"
         + "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\"";

      //Verify the original payload matches the converted payload.
      assertEquals(element, step.getElementName());
      assertEquals(expectedPayload, rawConvertedPayload);

      BytesToStringTypeConverter typeConverters = new BytesToStringTypeConverter("UTF-8");
      rawConvertedPayload = typeConverters.convert(ackMessageContext.getMessagePayload().getContent(byte[].class));

      //Verify the original payload matches the converted payload.
      assertEquals(expectedPayload, rawConvertedPayload);
   }

   @Test
   public void testUnwrapDifferentElementName() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      element = "madeup";

      String payload = "Made Up Payload";

      String message = new String("<" + element + " xmlns=\"" + "namespace" + "\" charset=\"UTF-8\"><![CDATA[" + payload + "]]></"
            + element + ">");

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            message).build();

      new MessageContextTestHelper.SourceAckMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(message)
            .build();

      try
      {
         step.handle(new MessageReceivedEvent(source));
      }
      catch (GeneralMessageLevelException e)
      {
         assertTrue(e.getCause() instanceof IllegalStateException);
         assertEquals("The simple content is not wrapped in the element name payload.", e.getCause().getMessage());
      }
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

      String message = new String("<" + element + " xmlns=\"" + "namespace" + "\" charset=\"UTF-8\"><![CDATA[" + payload + "]]></"
            + element + ">");

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            message).build();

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
