package com.cerner.fsi.oen.plugin.step.xml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import javax.xml.transform.Source;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.model.message.MessageFlowEvent;
import com.cerner.fsi.oen.model.message.SourceMessageContext;
import com.cerner.fsi.oen.model.message.payload.BytesToStringTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.xml.message.payload.SourceToStringTypeConverter;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-xml-test.xml")
public class XmlPayloadWrapStepTest
{
   private XmlPayloadWrapStep step;
   private String element;
   private String namespace;

   @Before
   public void before()
   {
      element = "payload";
      namespace = "urn:com:cerner:hub";

      step = new XmlPayloadWrapStep();
      step.setElementName(element);
      step.setNamespace(namespace);
   }

   @After
   public void after()
   {
      step = null;
      element = null;
      namespace = null;
   }

   @Test
   public void testWrapSourceWithCDATA() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setUseCDATA(true);

      String payload = "Made Up Payload";

      byte[] bytePayload = new String(payload).getBytes();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new BytesToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(bytePayload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .typeConverters(new BytesToStringTypeConverter("UTF-8"))
            .payloadType(byte[].class)
            .payload(bytePayload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedPayload = "<" + element + " xmlns=\"" + namespace + "\" charset=\"UTF-8\"><![CDATA[" + payload + "]]>" + "</"
            + element + ">";

      String wrappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(expectedPayload, wrappedPayload);

      Source sourcePayload = flowMessageContext.getMessagePayload().getContent(Source.class);
      SourceToStringTypeConverter sourceToStringTypeConverter = new SourceToStringTypeConverter("UTF-8");
      wrappedPayload = sourceToStringTypeConverter.convert(sourcePayload);

      expectedPayload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + expectedPayload;

      assertEquals(element, step.getElementName());
      assertEquals(namespace, step.getNamespace());
      assertTrue(step.isUseCDATA());
      assertEquals(expectedPayload, wrappedPayload);
   }

   @Test
   public void testWrapSourceWithoutCDATA() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setUseCDATA(false);

      String payload = "Made Up Payload";

      byte[] bytePayload = new String(payload).getBytes();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new BytesToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(bytePayload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .typeConverters(new BytesToStringTypeConverter("UTF-8"))
            .payloadType(byte[].class)
            .payload(bytePayload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedPayload = "<" + element + " xmlns=\"" + namespace + "\" charset=\"UTF-8\">" + payload + "</" + element + ">";

      String wrappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(expectedPayload, wrappedPayload);

      Source sourcePayload = flowMessageContext.getMessagePayload().getContent(Source.class);
      SourceToStringTypeConverter sourceToStringTypeConverter = new SourceToStringTypeConverter("UTF-8");
      wrappedPayload = sourceToStringTypeConverter.convert(sourcePayload);

      expectedPayload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + expectedPayload;

      assertEquals(expectedPayload, wrappedPayload);
   }

   @Test
   public void testWrapStringSource() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setUseCDATA(true);

      String payload = "Made Up Payload";

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            payload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedPayload = "<" + element + " xmlns=\"" + namespace + "\" charset=\"UTF-8\"><![CDATA[" + payload + "]]>" + "</"
            + element + ">";

      String wrappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(expectedPayload, wrappedPayload);

      Source sourcePayload = flowMessageContext.getMessagePayload().getContent(Source.class);
      SourceToStringTypeConverter sourceToStringTypeConverter = new SourceToStringTypeConverter("UTF-8");
      wrappedPayload = sourceToStringTypeConverter.convert(sourcePayload);

      expectedPayload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" + expectedPayload;

      assertEquals(expectedPayload, wrappedPayload);
   }

   @Test
   public void testUnsupportedContentType() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      Object payload = new Object();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(Object.class).payload(
            payload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(Object.class)
            .payload(payload)
            .build();

      try
      {
         step.handle(new MessageFlowEvent(flowMessageContext));
         fail("Expected UnsupportedTypeConversionException");
      }
      catch (GeneralProcessLevelException e)
      {
         assertTrue(e.getCause() instanceof UnsupportedTypeConversionException);
      }
   }

}
