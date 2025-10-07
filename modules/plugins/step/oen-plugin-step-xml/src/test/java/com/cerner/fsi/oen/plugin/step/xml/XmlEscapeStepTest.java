package com.cerner.fsi.oen.plugin.step.xml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.apache.commons.lang.StringUtils;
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

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-plugin-step-xml-test.xml")
public class XmlEscapeStepTest
{
   private XmlEscapeStep step;

   @Before
   public void before()
   {
      step = new XmlEscapeStep();
   }

   @After
   public void after()
   {
      step = null;
   }
   
   @Test
   public void testNoEscape_StringPayload() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setEscapeXml(false);
      
      String payload = "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\""
            + "|1111111111^^^MOIISMPI&1.2.3.4.1&ISO^MPI~2222222222^^^SSN&1.2.3.4.2&ISO^SSN~3333333333^^^MRN&1.2.3.4.3&ISO^MRN|"
            + "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\"";
      
      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            payload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String escappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(payload, escappedPayload);
   }
   
   @Test
   public void testEscapeXml_StringPayload() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setEscapeXml(true);
      
      String payload = "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\""
            + "|1111111111^^^MOIISMPI&1.2.3.4.1&ISO^MPI~2222222222^^^SSN&1.2.3.4.2&ISO^SSN~3333333333^^^MRN&1.2.3.4.3&ISO^MRN|"
            + "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\"";
      
      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            payload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedPayload = StringUtils.replaceEach(payload, new String[] { "&", "<", ">", "'", "\"" }, new String[] { "&amp;",
            "&lt;", "&gt;", "&apos;", "&quot;" });

      String escappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(expectedPayload, escappedPayload);
   }

   @Test
   public void testEscapeXml_BytePayload() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      step.setEscapeXml(true);
      
      String payload = "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\""
            + "|1111111111^^^MOIISMPI&1.2.3.4.1&ISO^MPI~2222222222^^^SSN&1.2.3.4.2&ISO^SSN~3333333333^^^MRN&1.2.3.4.3&ISO^MRN|"
            + "Made Up Payload\r & Extra <> Characters\n Just to\r 'Validate' Escaped\n \"XML\"";
      byte[] bytePayload = new String(payload).getBytes();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new BytesToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(
            bytePayload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .typeConverters(new BytesToStringTypeConverter("UTF-8"))
            .payloadType(byte[].class)
            .payload(bytePayload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedPayload = StringUtils.replaceEach(payload, new String[] { "&", "<", ">", "'", "\"" }, new String[] { "&amp;",
            "&lt;", "&gt;", "&apos;", "&quot;" });

      String escappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(expectedPayload, escappedPayload);
   }
   
   @Test
   public void testEscapeNewlines_StringPayload() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      step.setEscapeNewlines(true);
      
      String simpleContent = "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n"
            + "\"XML\" \r\n" + "|1111111111^^^MOIISMPI& \n" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r"
            + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r\n" + "1.2.3.4.3&ISO^MRN| \r\n" + "Made Up Payload \r"
            + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n" + "\"XML\" \r\n";

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            simpleContent).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(simpleContent)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedSimpleContent = "Made Up Payload &#13;" + "& Extra <> Characters &#13;" + "Just to &#13;"
            + "'Validate' Escaped &#13;" + "\"XML\" &#13;" + "|1111111111^^^MOIISMPI& &#13;"
            + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& &#13;" + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& &#13;"
            + "1.2.3.4.3&ISO^MRN| &#13;" + "Made Up Payload &#13;" + "& Extra <> Characters &#13;" + "Just to &#13;"
            + "'Validate' Escaped &#13;" + "\"XML\" &#13;";

      String escappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(expectedSimpleContent, escappedPayload);
   }

   @Test
   public void testEscapeNewlines_BytePayload() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      step.setEscapeNewlines(true);
      
      String simpleContent = "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n"
            + "\"XML\" \r\n" + "|1111111111^^^MOIISMPI& \n" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r"
            + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r\n" + "1.2.3.4.3&ISO^MRN| \r\n" + "Made Up Payload \r"
            + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n" + "\"XML\" \r\n";

      byte[] bytePayload = new String(simpleContent).getBytes();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new BytesToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(
            bytePayload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .typeConverters(new BytesToStringTypeConverter("UTF-8"))
            .payloadType(byte[].class)
            .payload(bytePayload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedSimpleContent = "Made Up Payload &#13;" + "& Extra <> Characters &#13;" + "Just to &#13;"
            + "'Validate' Escaped &#13;" + "\"XML\" &#13;" + "|1111111111^^^MOIISMPI& &#13;"
            + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& &#13;" + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& &#13;"
            + "1.2.3.4.3&ISO^MRN| &#13;" + "Made Up Payload &#13;" + "& Extra <> Characters &#13;" + "Just to &#13;"
            + "'Validate' Escaped &#13;" + "\"XML\" &#13;";

      String escappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(expectedSimpleContent, escappedPayload);
   }
   
   @Test
   public void testEscapeXmlAndNewlines_StringPayload() throws OpenEngineException, InterruptedException,
         UnsupportedTypeConversionException
   {
      step.setEscapeXml(true);
      step.setEscapeNewlines(true);
      
      String payload = "Made Up Payload \r" + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n"
            + "\"XML\" \r\n" + "|1111111111^^^MOIISMPI& \n" + "1.2.3.4.1&ISO^MPI~2222222222^^^SSN& \r"
            + "1.2.3.4.2&ISO^SSN~3333333333^^^MRN& \r\n" + "1.2.3.4.3&ISO^MRN| \r\n" + "Made Up Payload \r"
            + "& Extra <> Characters \n" + "Just to \r" + "'Validate' Escaped \n" + "\"XML\" \r\n";

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().payloadType(String.class).payload(
            payload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .payloadType(String.class)
            .payload(payload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String expectedPayload = StringUtils.replaceEach(payload, new String[] { "&", "<", ">", "'", "\"", "\r\n", "\n", "\r" }, new String[] { "&amp;",
            "&lt;", "&gt;", "&apos;", "&quot;", "&#13;", "&#13;", "&#13;" });

      String escappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertTrue(step.isEscapeXml());
      assertTrue(step.isEscapeNewlines());
      assertEquals(expectedPayload, escappedPayload);
   }

   @Test
   public void testNoEscapeCharacters() throws OpenEngineException, InterruptedException, UnsupportedTypeConversionException
   {
      String payload = "Made Up Payload";
      byte[] bytePayload = new String(payload).getBytes();

      SourceMessageContext source = new MessageContextTestHelper.SourceMessageContextBuilder().typeConverters(
            new BytesToStringTypeConverter("UTF-8")).payloadType(byte[].class).payload(
            bytePayload).build();

      FlowMessageContext flowMessageContext = new MessageContextTestHelper.FlowMessageContextBuilder().sourceMessage(source)
            .typeConverters(new BytesToStringTypeConverter("UTF-8"))
            .payloadType(byte[].class)
            .payload(bytePayload)
            .build();

      step.handle(new MessageFlowEvent(flowMessageContext));

      String escappedPayload = flowMessageContext.getMessagePayload().getContent(String.class);

      assertEquals(payload, escappedPayload);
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
