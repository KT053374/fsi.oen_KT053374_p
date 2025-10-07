package com.cerner.fsi.oen.plugin.connection.comservice;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.Assert.assertEquals;

public class ComServiceListenerConnectionURIAssemblerTest
{

   @Rule
   public ExpectedException expectedException = ExpectedException.none();

   @Test
   public void testAssembleConnectionURI() throws URISyntaxException
   {
      ComServiceListenerConnectionAdapterDescriptor adapterDescriptor = new ComServiceListenerConnectionProperties("HL7v2",
            "Immunization", "Missouri", 1, 1);
      ComServiceListenerConnectionURIAssembler assembler = new ComServiceListenerConnectionURIAssembler(adapterDescriptor);

      String expected = "comservice://HL7v2/Immunization/Missouri";
      assertExpectedResults(expected, assembler);

      adapterDescriptor = new ComServiceListenerConnectionProperties(null, "", "  ", 1, 1);
      assembler = new ComServiceListenerConnectionURIAssembler(adapterDescriptor);

      expected = "comservice://*/*/*";
      assertExpectedResults(expected, assembler);
   }

   private void assertExpectedResults(String expected, ComServiceListenerConnectionURIAssembler assembler) throws URISyntaxException
   {
      assertEquals("Expected the URI [" + expected + "], but [" + assembler.assembleConnectionURI() + "] was returned instead.",
            new URI(expected), assembler.assembleConnectionURI());
   }

   @Test
   public void testWithProperName() throws URISyntaxException
   {
      ComServiceListenerConnectionAdapterDescriptor adapterDescriptor = new ComServiceListenerConnectionProperties("HL7v2",
            "Immunization", "Missouri", 1, 1);
      ComServiceListenerConnectionURIAssembler assembler = new ComServiceListenerConnectionURIAssembler(adapterDescriptor);
      String expected = "comservice://HL7v2/Immunization/Missouri";

      assertExpectedResults(expected, assembler);

   }

   @Test
   public void testWithIllegalServiceClass() throws URISyntaxException
   {
      ComServiceListenerConnectionAdapterDescriptor adapterDescriptor = new ComServiceListenerConnectionProperties("$%#",
            "Immunization", "Missouri", 1, 1);
      ComServiceListenerConnectionURIAssembler assembler = new ComServiceListenerConnectionURIAssembler(adapterDescriptor);

      expectedException.expect(IllegalArgumentException.class);
      expectedException.expectMessage("Contains illegal URI character that violates RFC 2396 specification");

      assembler.assembleConnectionURI();

   }

   @Test
   public void testWithIllegalServiceType() throws URISyntaxException
   {
      ComServiceListenerConnectionAdapterDescriptor adapterDescriptor = new ComServiceListenerConnectionProperties("HL7v2",
            "With space", "Missouri", 1, 1);
      ComServiceListenerConnectionURIAssembler assembler = new ComServiceListenerConnectionURIAssembler(adapterDescriptor);

      expectedException.expect(IllegalArgumentException.class);
      expectedException.expectMessage("Contains illegal URI character that violates RFC 2396 specification");

      assembler.assembleConnectionURI();

   }

   @Test
   public void testWithIllegalServiceSubType() throws URISyntaxException
   {
      ComServiceListenerConnectionAdapterDescriptor adapterDescriptor = new ComServiceListenerConnectionProperties("HL7v2",
            "Immunization", "$#@", 1, 1);
      ComServiceListenerConnectionURIAssembler assembler = new ComServiceListenerConnectionURIAssembler(adapterDescriptor);

      expectedException.expect(IllegalArgumentException.class);
      expectedException.expectMessage("Contains illegal URI character that violates RFC 2396 specification.");

      assembler.assembleConnectionURI();
   }
}