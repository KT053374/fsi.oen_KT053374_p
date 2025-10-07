package com.cerner.fsi.oen.millennium.ejs.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.cerner.fsi.oen.connection.comservice.SubStatus;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ComServiceStatus;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ReplyContext;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.RequestContext;
import com.cerner.fsi.oen.connection.comservice.SubStatus.ComServiceSubStatus;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.junit.madhatter.enterprise.data.InstanceAsserter;
import com.cerner.junit.madhatter.enterprise.server.EnterpriseServerJunitHost;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;

public class OenComServiceMapperTest
{
   private static final String DOMAIN_NAME = "surround.ip.devcerner.net";
   private EnterpriseServerJunitHost host;
   private String messageId;

   @BeforeClass
   public static void beforeClass()
   {
      MockManager.addDomain(DOMAIN_NAME, "FSIAUTOTESTUSER");
      MockManager.setPrimaryDomain(DOMAIN_NAME);
   }

   @AfterClass
   public static void afterClass()
   {
      MockManager.clearDomains();
   }

   @Before
   public void setUp()
   {
      messageId = "1215271";
      host = new EnterpriseServerJunitHost("OenComServiceTest");
   }

   @After
   public void tearDown()
   {
      messageId = null;
      host = null;
   }

   @Test
   public void testMapDefaultRequest()
   {
      Instance request = host.createRequestInstance(messageId);

      OenComServiceMapper mapper = new OenComServiceMapper();

      RequestContext requestContext = mapper.mapRequest(request);

      assertEquals("messageId", "", requestContext.getMessageId());
      assertNull("serviceClass", requestContext.getComServiceIdentifier().getServiceClass());
      assertNull("serviceType", requestContext.getComServiceIdentifier().getServiceType());
      assertNull("serviceSubType", requestContext.getComServiceIdentifier().getServiceSubType());
      assertEquals("subTypeDetail", "", requestContext.getSubTypeDetail());
      assertEquals("messageHeader", Collections.emptyMap(), requestContext.getMessageHeaders());
      assertEquals("payloadEncoding", "", requestContext.getPayloadEncoding());
      assertTrue("payload", Arrays.equals(new byte[] {}, requestContext.getPayload()));
   }

   @Test
   public void testMapFullRequest()
   {
      Instance request = host.createRequestInstance(messageId);

      OenComServiceMapper mapper = new OenComServiceMapper();

      request.setString(I_OenComService.Request.MESSAGE_ID, "MessageId");
      request.setString(I_OenComService.Request.CLASS, "ServiceClass");
      request.setString(I_OenComService.Request.TYPE, "ServiceType");
      request.setString(I_OenComService.Request.SUBTYPE, "ServiceSubType");
      request.setString(I_OenComService.Request.SUBTYPE_DETAIL, "SubTypeDetail");

      Sequence stringListSeq = request.getList(I_OenComService.Request.STRING_LIST);
      Instance stringListInst = stringListSeq.add();      
      stringListInst.setString(I_OenComService.Request.STRING_LIST_.NAME, "STRING_NAME_0");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Request.STRING_LIST_.NAME, "STRING_NAME_1");
      stringListInst.setString(I_OenComService.Request.STRING_LIST_.VALUE, "value1");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Request.STRING_LIST_.NAME, "STRING_NAME_2");
      stringListInst.setString(I_OenComService.Request.STRING_LIST_.VALUE, "value2");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Request.STRING_LIST_.NAME, "STRING_NAME_3");
      stringListInst.setString(I_OenComService.Request.STRING_LIST_.VALUE, "value3");
      

      Sequence longListSeq = request.getList(I_OenComService.Request.LONG_LIST);
      Instance longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Request.LONG_LIST_.NAME, "LONG_NAME_0");
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Request.LONG_LIST_.NAME, "LONG_NAME_1");
      longListInst.setLong(I_OenComService.Request.LONG_LIST_.VALUE, 1);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Request.LONG_LIST_.NAME, "LONG_NAME_2");
      longListInst.setLong(I_OenComService.Request.LONG_LIST_.VALUE, 2);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Request.LONG_LIST_.NAME, "LONG_NAME_3");
      longListInst.setLong(I_OenComService.Request.LONG_LIST_.VALUE, 3);

      Sequence doubleListSeq = request.getList(I_OenComService.Request.DOUBLE_LIST);
      Instance doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Request.DOUBLE_LIST_.NAME, "DOUBLE_NAME_0");
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Request.DOUBLE_LIST_.NAME, "DOUBLE_NAME_1");
      doubleListInst.setDouble(I_OenComService.Request.DOUBLE_LIST_.VALUE, 1.0);
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Request.DOUBLE_LIST_.NAME, "DOUBLE_NAME_2");
      doubleListInst.setDouble(I_OenComService.Request.DOUBLE_LIST_.VALUE, 2.0);
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Request.DOUBLE_LIST_.NAME, "DOUBLE_NAME_3");
      doubleListInst.setDouble(I_OenComService.Request.DOUBLE_LIST_.VALUE, 3.0);

      request.setString(I_OenComService.Request.PAYLOAD_ENCODING, "PayloadEncoding");
      request.setAsIs(I_OenComService.Request.PAYLOAD, new byte[] { 1, 2, 3, 4, 5, 6 });

      RequestContext requestContext = mapper.mapRequest(request);

      assertEquals("messageId", "MessageId", requestContext.getMessageId());
      assertEquals("ServiceClass", "ServiceClass", requestContext.getComServiceIdentifier().getServiceClass());
      assertEquals("ServiceType", "ServiceType", requestContext.getComServiceIdentifier().getServiceType());
      assertEquals("ServiceSubType", "ServiceSubType", requestContext.getComServiceIdentifier().getServiceSubType());
      assertEquals("subTypeDetail", "SubTypeDetail", requestContext.getSubTypeDetail());

      Map<String, Object> expectedMessageHeaders = new HashMap<String, Object>(3);
      expectedMessageHeaders.put("STRING_NAME_0", null);
      expectedMessageHeaders.put("STRING_NAME_1", "value1");
      expectedMessageHeaders.put("STRING_NAME_2", "value2");
      expectedMessageHeaders.put("STRING_NAME_3", "value3");

      expectedMessageHeaders.put("LONG_NAME_0", 0);
      expectedMessageHeaders.put("LONG_NAME_1", 1);
      expectedMessageHeaders.put("LONG_NAME_2", 2);
      expectedMessageHeaders.put("LONG_NAME_3", 3L);

      expectedMessageHeaders.put("DOUBLE_NAME_0", 0D);
      expectedMessageHeaders.put("DOUBLE_NAME_1", 1D);
      expectedMessageHeaders.put("DOUBLE_NAME_2", 2D);
      expectedMessageHeaders.put("DOUBLE_NAME_3", 3D);

      assertEquals(expectedMessageHeaders.keySet(), requestContext.getMessageHeaders().keySet());
      assertEquals("", requestContext.getMessageHeaders().get("STRING_NAME_0"));
      assertEquals("value1", requestContext.getMessageHeaders().get("STRING_NAME_1"));
      assertEquals("value2", requestContext.getMessageHeaders().get("STRING_NAME_2"));
      assertEquals("value3", requestContext.getMessageHeaders().get("STRING_NAME_3"));      

      assertEquals(new Long(0), requestContext.getMessageHeaders().get("LONG_NAME_0"));
      assertEquals(new Long(1), requestContext.getMessageHeaders().get("LONG_NAME_1"));
      assertEquals(new Long(2), requestContext.getMessageHeaders().get("LONG_NAME_2"));
      assertEquals(new Long(3), requestContext.getMessageHeaders().get("LONG_NAME_3"));

      assertEquals(new Double(0), requestContext.getMessageHeaders().get("DOUBLE_NAME_0"));
      assertEquals(new Double(1), requestContext.getMessageHeaders().get("DOUBLE_NAME_1"));
      assertEquals(new Double(2), requestContext.getMessageHeaders().get("DOUBLE_NAME_2"));
      assertEquals(new Double(3), requestContext.getMessageHeaders().get("DOUBLE_NAME_3"));

      assertEquals("payloadEncoding", "PayloadEncoding", requestContext.getPayloadEncoding());
      assertTrue("payload", Arrays.equals(new byte[] { 1, 2, 3, 4, 5, 6 }, requestContext.getPayload()));
   }

   @Test
   public void testMapDefaultReply_NoReplyContext()
   {
      Instance reply = host.createReplyInstance(messageId);
      Instance testReply = host.createReplyInstance(messageId);
      testReply.setString(I_OenComService.Reply.STATUS, ComServiceStatus.FAILURE.toString());

      Sequence subStatusesSeq = testReply.getList(I_OenComService.Reply.SUB_STATUSES);
      Instance failureReasonInst = subStatusesSeq.add();
      failureReasonInst.setString(I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT,
            "There has been a general OEN failure and there is no ReplyContext.");

      OenComServiceMapper mapper = new OenComServiceMapper();
      mapper.mapReply(reply, null);

      InstanceAsserter.assertEquals(reply, testReply, false);
   }

   @Test
   public void testMapDefaultReply()
   {
      Instance reply = host.createReplyInstance(messageId);
      Instance testReply = host.createReplyInstance(messageId);
      testReply.setString(I_OenComService.Reply.STATUS, ComServiceStatus.SUCCESS.toString());

      OenComServiceMapper mapper = new OenComServiceMapper();
      ReplyContext replyContext = new ReplyContext(null);
      mapper.mapReply(reply, replyContext);

      InstanceAsserter.assertEquals(reply, testReply, false);
   }

   @Test
   public void testMapFullReply()
   {
      Instance reply = host.createReplyInstance(messageId);
      Instance testReply = host.createReplyInstance(messageId);
      testReply.setString(I_OenComService.Reply.STATUS, ComServiceStatus.SUCCESS.toString());
      testReply.setString(I_OenComService.Reply.MESSAGE_ID, "MessageId");
      testReply.setString(I_OenComService.Reply.PAYLOAD_ENCODING, "PayloadEncoding");
      testReply.setAsIs(I_OenComService.Reply.PAYLOAD, new byte[] { 1, 2, 3, 4, 5, 6 });

      Sequence subStatusesSeq = testReply.getList(I_OenComService.Reply.SUB_STATUSES);
      Instance failureReasonInst = subStatusesSeq.add();
      failureReasonInst.setString(I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT, "FAILURE1");
      failureReasonInst = subStatusesSeq.add();
      failureReasonInst.setString(I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT, "FAILURE2");
      failureReasonInst = subStatusesSeq.add();
      failureReasonInst.setString(I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT, "FAILURE3");

      Sequence stringListSeq = testReply.getList(I_OenComService.Reply.STRING_LIST);
      Instance stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.NAME, "STRING_NAME_0");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.NAME, "STRING_NAME_1");
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.VALUE, "value1");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.NAME, "STRING_NAME_2");
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.VALUE, "value2");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.NAME, "STRING_NAME_3");
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.VALUE, "value3");      
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.NAME, "STRING_NAME_4");
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.VALUE, "value4.1");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.NAME, "STRING_NAME_4");
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.VALUE, "value4.2");
      stringListInst = stringListSeq.add();
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.NAME, "STRING_NAME_4");
      stringListInst.setString(I_OenComService.Reply.STRING_LIST_.VALUE, "value4.3");

      Sequence longListSeq = testReply.getList(I_OenComService.Reply.LONG_LIST);
      Instance longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "INTEGER_NAME_1");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 1);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "INTEGER_NAME_2");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 2);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "INTEGER_NAME_3");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 3);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "INTEGER_NAME_4");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 4);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "INTEGER_NAME_4");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 5);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "INTEGER_NAME_4");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 6);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "LONG_NAME_0");
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "LONG_NAME_1");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 1L);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "LONG_NAME_2");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 2L);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "LONG_NAME_3");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 3L);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "LONG_NAME_4");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 4L);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "LONG_NAME_4");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 5L);
      longListInst = longListSeq.add();
      longListInst.setString(I_OenComService.Reply.LONG_LIST_.NAME, "LONG_NAME_4");
      longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, 6L);

      Sequence doubleListSeq = testReply.getList(I_OenComService.Reply.DOUBLE_LIST);
      Instance doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Reply.DOUBLE_LIST_.NAME, "DOUBLE_NAME_0");
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Reply.DOUBLE_LIST_.NAME, "DOUBLE_NAME_1");
      doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, 1D);
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Reply.DOUBLE_LIST_.NAME, "DOUBLE_NAME_2");
      doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, 2D);
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Reply.DOUBLE_LIST_.NAME, "DOUBLE_NAME_3");
      doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, 3D);
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Reply.DOUBLE_LIST_.NAME, "DOUBLE_NAME_4");
      doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, 4D);
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Reply.DOUBLE_LIST_.NAME, "DOUBLE_NAME_4");
      doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, 5D);
      doubleListInst = doubleListSeq.add();
      doubleListInst.setString(I_OenComService.Reply.DOUBLE_LIST_.NAME, "DOUBLE_NAME_4");
      doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, 6D);

      OenComServiceMapper mapper = new OenComServiceMapper();
      ReplyContext replyContext = new ReplyContext(new byte[] { 1, 2, 3, 4, 5, 6 });
      replyContext.setStatus(ComServiceStatus.SUCCESS);
      replyContext.setMessageId("MessageId");

      SubStatus subStatus1 = new SubStatus();
      subStatus1.setSubStatusCode(ComServiceSubStatus.UNDEFINED);
      subStatus1.setSubStatuseText("FAILURE1");
      replyContext.addSubStatus(subStatus1);

      SubStatus subStatus2 = new SubStatus();
      subStatus2.setSubStatusCode(ComServiceSubStatus.UNDEFINED);
      subStatus2.setSubStatuseText("FAILURE2");
      replyContext.addSubStatus(subStatus2);

      SubStatus subStatus3 = new SubStatus();
      subStatus3.setSubStatusCode(ComServiceSubStatus.UNDEFINED);
      subStatus3.setSubStatuseText("FAILURE3");
      replyContext.addSubStatus(subStatus3);

      replyContext.addMessageHeader("STRING_NAME_0", null);
      replyContext.addMessageHeader("STRING_NAME_1", "value1");
      replyContext.addMessageHeader("STRING_NAME_2", "value2");
      replyContext.addMessageHeader("STRING_NAME_3", "value3");
      
      List<String> stringCollection = new ArrayList<String>();
      stringCollection.add("value4.1");
      stringCollection.add("value4.2");
      stringCollection.add("value4.3");
      replyContext.addMessageHeader("STRING_NAME_4", stringCollection);
      
      replyContext.addMessageHeader("INTEGER_NAME_1", 1);
      replyContext.addMessageHeader("INTEGER_NAME_2", 2);
      replyContext.addMessageHeader("INTEGER_NAME_3", 3);
      
      List<Integer> integerCollection = new ArrayList<Integer>();
      integerCollection.add(4);
      integerCollection.add(5);
      integerCollection.add(6);
      replyContext.addMessageHeader("INTEGER_NAME_4", integerCollection);

      replyContext.addMessageHeader("LONG_NAME_0", 0L);
      replyContext.addMessageHeader("LONG_NAME_1", 1L);
      replyContext.addMessageHeader("LONG_NAME_2", 2L);
      replyContext.addMessageHeader("LONG_NAME_3", 3L);
      
      List<Long> longCollection = new ArrayList<Long>();
      longCollection.add(4L);
      longCollection.add(5L);
      longCollection.add(6L);
      replyContext.addMessageHeader("LONG_NAME_4", longCollection);      

      replyContext.addMessageHeader("DOUBLE_NAME_0", 0D);
      replyContext.addMessageHeader("DOUBLE_NAME_1", 1D);
      replyContext.addMessageHeader("DOUBLE_NAME_2", 2D);
      replyContext.addMessageHeader("DOUBLE_NAME_3", 3D);
      
      List<Double> doubleCollection = new ArrayList<Double>();
      doubleCollection.add(4D);
      doubleCollection.add(5D);
      doubleCollection.add(6D);
      replyContext.addMessageHeader("DOUBLE_NAME_4", doubleCollection);

      replyContext.setPayloadEncoding("PayloadEncoding");

      mapper.mapReply(reply, replyContext);

      InstanceAsserter.assertEquals(reply, testReply, false);
   }

}
