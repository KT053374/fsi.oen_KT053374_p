
package com.cerner.fsi.oen.http.server.util;

import static org.junit.Assert.assertEquals;

import javax.servlet.http.HttpServletRequest;

import org.junit.Test;
import org.mockito.Mockito;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletParameters;

public class HttpUtilsTest
{

   @Test
   public void testSanitizeWithStringInput()
   {
      String input = "[httpServletParameters = this is correct logging output.]";
      String forgedLog = "\r\n[currentHttpServletParameters = this is forged log.]";
      String output = "[httpServletParameters = this is correct logging output.][\\r][\\n][currentHttpServletParameters = this is forged log.]";

      assertEquals(output, HttpUtils.sanitize(input+forgedLog));
   }
   
   @Test
   public void testSanitizeWithServletParameters()
   {
      String input = "[httpServletParameters = this is correct logging output.]";
      String forgedLog = "\\\n\r\n[currentHttpServletParameters = this is forged log.]";
      String output = "[httpServletParameters = this is correct logging output.]\\\\[\\n][\\r][\\n][currentHttpServletParameters = this is forged log.]";
      
      HttpServletRequest mockedRequest = Mockito.mock(HttpServletRequest.class);
      
      Mockito.when(mockedRequest.toString()).thenReturn(input + forgedLog);
      
      HttpServletParameters testParams = new HttpServletParameters(mockedRequest, null);

      assertEquals(output, HttpUtils.sanitize(testParams));
   }
}
