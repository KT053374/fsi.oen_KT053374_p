package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import static org.junit.Assert.assertEquals;
import https.www_shafafiya_org.v2.SetTransactionDownloaded;

import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBElement;

import org.junit.Before;
import org.junit.Test;

import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.haad.HaadMessageHeaderConstants;

/**
 * Unit test for {@link SetTransactionDownloadedRequestBuilder}
 * 
 * @author [System Integration]
 */
public class SetTransactionDownloadedRequestBuilderTest
{
   private final String TEST_LOGIN = "Test Login";
   private final String TEST_PWD = "Test Password";
   private final String TEST_FILE_ID = "Test File id";

   private final Map<String, Object> headers = new HashMap<String, Object>();

   private SetTransactionDownloadedRequestBuilder setTransactionDownloadedRequestBuilder;

   @Before
   public void setup()
   {
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_LOGIN, TEST_LOGIN);
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, TEST_PWD);
      headers.put(HaadMessageHeaderConstants.MESSAGE_HEADER_HAAD_DOWNLOAD_FILE_ID, TEST_FILE_ID);
   }

   /**
    * Testing returned value of {@link SetTransactionDownloadedRequestBuilder#build()}
    */
   @Test
   public void testBuild()
   {
      final FlowMessageContext flowMessage = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers).build();

      setTransactionDownloadedRequestBuilder = new SetTransactionDownloadedRequestBuilder(flowMessage);

      final JAXBElement<SetTransactionDownloaded> jaxbElement = setTransactionDownloadedRequestBuilder.build();

      assertEquals(TEST_LOGIN, jaxbElement.getValue().getLogin());
      assertEquals(TEST_PWD, jaxbElement.getValue().getPwd());
      assertEquals(TEST_FILE_ID, jaxbElement.getValue().getFileId());
   }
}
