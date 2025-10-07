
package com.cerner.fsi.oen.plugin.step.haad.request.builder;

import static org.junit.Assert.assertEquals;
import https.www_shafafiya_org.v2.SearchTransactions;

import java.util.HashMap;
import java.util.Map;

import javax.xml.bind.JAXBElement;

import org.junit.Before;
import org.junit.Test;

import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTestHelper;
import com.cerner.fsi.oen.plugin.step.haad.HaadMessageHeaderConstants;

/**
 * Unit test for {@link SearchTransactionsRequestBuilder}
 * 
 * @author [System Integration]
 */
public class SearchTransactionsRequestBuilderTest implements HaadMessageHeaderConstants
{
   private final String TEST_LOGIN = "Test Login";
   private final String TEST_PWD = "Test Password";
   private final int TEST_DIRECTION = 2;
   private final String TEST_CALLER_LICENSE = "Test Facility ID";
   private final int TEST_TRANSACTION_STATUS = 1;
   private final int TEST_TRANSACTION_ID = 32;
   private final int RECORD_COUNT_ANY = -1;

   private final Map<String, Object> headers = new HashMap<String, Object>();

   private SearchTransactionsRequestBuilder searchTransactionsRequestBuilder;

   @Before
   public void setup()
   {
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_LOGIN, TEST_LOGIN);
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_PASSWORD, TEST_PWD);
      headers.put(MESSAGE_HEADER_HAAD_REQUEST_FACILITY_ID, TEST_CALLER_LICENSE);
   }

   /**
    * Testing returned value of {@link SearchTransactionsRequestBuilder#build()}
    */
   @Test
   public void testBuild()
   {
      final FlowMessageContext flowMessage = new MessageContextTestHelper.FlowMessageContextBuilder().headers(headers).build();

      searchTransactionsRequestBuilder = new SearchTransactionsRequestBuilder(flowMessage);

      final JAXBElement<SearchTransactions> jaxbElement = searchTransactionsRequestBuilder.build();

      assertEquals(TEST_LOGIN, jaxbElement.getValue().getLogin());
      assertEquals(TEST_PWD, jaxbElement.getValue().getPwd());
      assertEquals(TEST_DIRECTION, jaxbElement.getValue().getDirection());
      assertEquals(TEST_CALLER_LICENSE, jaxbElement.getValue().getCallerLicense());
      assertEquals(TEST_CALLER_LICENSE, flowMessage.getMessageHeaders().get(MESSAGE_HEADER_POLL_CALLER_LICENSE));
      assertEquals(TEST_TRANSACTION_STATUS, jaxbElement.getValue().getTransactionStatus());
      assertEquals(TEST_TRANSACTION_ID, jaxbElement.getValue().getTransactionID());
      assertEquals(TEST_TRANSACTION_ID, flowMessage.getMessageHeaders().get(MESSAGE_HEADER_POLL_TRANSACTION_TYPE));
      assertEquals(RECORD_COUNT_ANY, jaxbElement.getValue().getMinRecordCount());
      assertEquals(RECORD_COUNT_ANY, jaxbElement.getValue().getMaxRecordCount());
   }
}
