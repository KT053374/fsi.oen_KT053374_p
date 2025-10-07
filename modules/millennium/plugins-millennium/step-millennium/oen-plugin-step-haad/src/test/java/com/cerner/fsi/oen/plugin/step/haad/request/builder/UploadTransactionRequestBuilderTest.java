package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import static org.junit.Assert.assertEquals;
import https.www_shafafiya_org.v2.UploadTransaction;

import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBElement;

import org.junit.Before;
import org.junit.Test;

import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.haad.HaadMessageHeaderConstants;

/**
 * Unit test for {@link UploadTransactionRequestBuilder}
 * 
 * @author [System Integration]
 */
public class UploadTransactionRequestBuilderTest
{
   private final byte[] TEST_FILE_CONTENT = "Test File Content".getBytes();
   private final String TEST_LOGIN = "Test Login";
   private final String TEST_PWD = "Test Password";
   private final String TEST_FILENAME = "Test Filename";

   private final Map<String, Object> headers = new HashMap<String, Object>();

   private UploadTransactionRequestBuilder uploadTransactionRequestBuilder;

   @Before
   public void setup()
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_LOGIN, TEST_LOGIN);
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, TEST_PWD);
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_FILE_NAME, TEST_FILENAME);
   }

   /**
    * Testing returned value of {@link UploadTransactionRequestBuilder#build()}
    */
   @Test
   public void testBuild()
   {
      final FlowMessageContext flowMessage = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers)
            .payload(TEST_FILE_CONTENT)
            .payloadType(TEST_FILE_CONTENT.getClass())
            .build();

      uploadTransactionRequestBuilder = new UploadTransactionRequestBuilder(flowMessage);
      
      final JAXBElement<UploadTransaction> jaxbElement = uploadTransactionRequestBuilder.build();

      assertEquals(TEST_FILENAME, jaxbElement.getValue().getFileName());
      assertEquals(TEST_PWD, jaxbElement.getValue().getPwd());
      assertEquals(TEST_LOGIN, jaxbElement.getValue().getLogin());
      assertEquals(TEST_FILE_CONTENT, jaxbElement.getValue().getFileContent());
   }
}
