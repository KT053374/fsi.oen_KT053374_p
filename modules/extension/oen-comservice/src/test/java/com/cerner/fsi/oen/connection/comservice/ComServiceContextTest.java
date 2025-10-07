package com.cerner.fsi.oen.connection.comservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ComServiceMessageContext;

public class ComServiceContextTest
{
   @Test
   public void testAddMessageHeader()
   {
      ComServiceMessageContext context = new ComServiceMessageContext(null);

      //Add individual null, String, Integer, and Double name\value pairs
      context.addMessageHeader("NAME1", null);
      context.addMessageHeader("NAME2", "");
      context.addMessageHeader("NAME3", "NAME3VALUE1");
      context.addMessageHeader("NAME4", 9999);
      context.addMessageHeader("NAME5", 9999.0);

      Map<String, Object> messageHeaders = context.getMessageHeaders();

      //Assert individual values
      Object name1Value = messageHeaders.get("NAME1");
      assertNull(name1Value);

      String name2Value = (String) messageHeaders.get("NAME2");
      assertEquals(name2Value, "");

      String name3Value = (String) messageHeaders.get("NAME3");
      assertEquals(name3Value, "NAME3VALUE1");

      Integer name4Value = (Integer) messageHeaders.get("NAME4");
      assertTrue(name4Value == 9999);

      Double name5Value = (Double) messageHeaders.get("NAME5");
      assertTrue(name5Value == 9999.00);
   }

   @SuppressWarnings("unchecked")
   @Test
   public void testAddStringListMessageHeader()
   {
      ComServiceMessageContext context = new ComServiceMessageContext(null);

      //Add individual null, String, Integer, and Double name\value pairs
      context.addMessageHeader("NAME1", null);
      context.addMessageHeader("NAME1", null);
      context.addMessageHeader("NAME1", "");
      context.addMessageHeader("NAME1", "NAME1VALUE1");
      context.addMessageHeader("NAME1", "NAME1VALUE2");
      context.addMessageHeader("NAME1", "NAME1VALUE3");
      context.addMessageHeader("NAME1", null);
      //Verify only a string value can be set
      context.addMessageHeader("NAME1", 9999);
      context.addMessageHeader("NAME1", 9999.00);

      Map<String, Object> messageHeaders = context.getMessageHeaders();

      Object name1Values = messageHeaders.get("NAME1");
      assertTrue(name1Values instanceof List<?>);

      //Assert list values
      List<String> expectedName6values = (List<String>) name1Values;
      assertTrue(expectedName6values.size() == 7);

      assertNull(expectedName6values.get(0));
      assertNull(expectedName6values.get(1));

      String expectedName6value2 = expectedName6values.get(2);
      assertEquals(expectedName6value2, "");

      String expectedName6value3 = expectedName6values.get(3);
      assertEquals(expectedName6value3, "NAME1VALUE1");

      String expectedName6value4 = expectedName6values.get(4);
      assertEquals(expectedName6value4, "NAME1VALUE2");

      String expectedName6value5 = expectedName6values.get(5);
      assertEquals(expectedName6value5, "NAME1VALUE3");

      assertNull(expectedName6values.get(6));
   }

   @SuppressWarnings("unchecked")
   @Test
   public void testAddLongListMessageHeader()
   {
      ComServiceMessageContext context = new ComServiceMessageContext(null);

      //Add individual null, String, Integer, and Double name\value pairs
      context.addMessageHeader("NAME1", null);
      context.addMessageHeader("NAME1", null);
      context.addMessageHeader("NAME1", 0L);
      context.addMessageHeader("NAME1", 1L);
      context.addMessageHeader("NAME1", 2L);
      context.addMessageHeader("NAME1", 3L);
      context.addMessageHeader("NAME1", null);
      //Verify only a long value can be set
      context.addMessageHeader("NAME1", 9999.00);
      context.addMessageHeader("NAME1", "VALUE");

      Map<String, Object> messageHeaders = context.getMessageHeaders();

      Object name6Values = messageHeaders.get("NAME1");
      assertTrue(name6Values instanceof List<?>);

      //Assert list values
      List<Long> expectedName6values = (List<Long>) name6Values;
      assertTrue(expectedName6values.size() == 7);

      assertNull(expectedName6values.get(0));
      assertNull(expectedName6values.get(1));

      Long expectedName6value2 = expectedName6values.get(2);
      assertTrue(expectedName6value2 == 0);

      Long expectedName6value3 = expectedName6values.get(3);
      assertTrue(expectedName6value3 == 1);

      Long expectedName6value4 = expectedName6values.get(4);
      assertTrue(expectedName6value4 == 2);

      Long expectedName6value5 = expectedName6values.get(5);
      assertTrue(expectedName6value5 == 3);

      assertNull(expectedName6values.get(6));
   }

   @SuppressWarnings("unchecked")
   @Test
   public void testAddDoubleListMessageHeader()
   {
      ComServiceMessageContext context = new ComServiceMessageContext(null);

      //Add individual null, String, Integer, and Double name\value pairs
      context.addMessageHeader("NAME1", null);
      context.addMessageHeader("NAME1", null);
      context.addMessageHeader("NAME1", 0.0);
      context.addMessageHeader("NAME1", 1.0);
      context.addMessageHeader("NAME1", 2.0);
      context.addMessageHeader("NAME1", 3.0);
      context.addMessageHeader("NAME1", null);
      //Verify only a double value can be set
      context.addMessageHeader("NAME1", 9999);
      context.addMessageHeader("NAME1", "VALUE");

      Map<String, Object> messageHeaders = context.getMessageHeaders();

      Object name6Values = messageHeaders.get("NAME1");
      assertTrue(name6Values instanceof List<?>);

      //Assert list values
      List<Double> expectedName6values = (List<Double>) name6Values;
      assertTrue(expectedName6values.size() == 7);

      assertNull(expectedName6values.get(0));
      assertNull(expectedName6values.get(1));

      Double expectedName6value2 = expectedName6values.get(2);
      assertTrue(expectedName6value2 == 0.0);

      Double expectedName6value3 = expectedName6values.get(3);
      assertTrue(expectedName6value3 == 1.0);

      Double expectedName6value4 = expectedName6values.get(4);
      assertTrue(expectedName6value4 == 2.0);

      Double expectedName6value5 = expectedName6values.get(5);
      assertTrue(expectedName6value5 == 3.0);

      assertNull(expectedName6values.get(6));
   }

}
