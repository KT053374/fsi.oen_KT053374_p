package com.cerner.fsi.oen.millennium.ejs.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import com.cerner.fsi.oen.connection.comservice.SubStatus;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ComServiceStatus;
import com.cerner.junit.madhatter.enterprise.client.mock.MockManager;
import com.cerner.junit.madhatter.enterprise.server.EnterpriseServerJunitHost;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;
import com.cerner.system.enterprise.server.ServerException;

public class OenComService2Test
{
   private final static String AUTHORITY = "surround.ip.devcerner.net";
   private final static String OEN_COM_SERVICE2_ID = "1215272";

   private final EnterpriseServerJunitHost host = new EnterpriseServerJunitHost("OenComServiceTest2");

   @BeforeClass
   public static void init()
   {
      MockManager.addDomain(AUTHORITY, "FSIAUTOTESTUSER");
   }

   @AfterClass
   public static void tearDown()
   {
      MockManager.clearDomains();
   }

   @SuppressWarnings("unchecked")
   @Test
   public void testHandleOenComService2() throws ServerException
   {
      Instance request = host.createRequestInstance(OEN_COM_SERVICE2_ID);
      request.setString(I_OenComService.Request.CLASS, "MOCK_CLASS");
      request.setString(I_OenComService.Request.TYPE, "MOCK_TYPE");
      request.setString(I_OenComService.Request.SUBTYPE, "MOCK_SUBTYPE");

      Date begin = new Date();

      Instance reply = host.executeOnServer(OEN_COM_SERVICE2_ID, request);

      Date end = new Date();

      assertTrue("The Thread should have waited at least 60 seconds, not [" + ((end.getTime() - begin.getTime()) / 1000) + "].",
            ((end.getTime() - begin.getTime()) / 1000) >= 60);

      ComServiceStatus comServiceStatus = ComServiceStatus.valueOf(reply.getString(I_OenComService.Reply.STATUS));

      assertEquals(ComServiceStatus.FAILURE, comServiceStatus);

      Sequence subStatusesSeq = reply.getList(I_OenComService.Reply.SUB_STATUSES);

      List<SubStatus> subStatuses = new ArrayList<SubStatus>();

      if (subStatusesSeq.size() > 0)
      {
         for (Iterator<Instance> subStatusesIter = subStatusesSeq.iterator(); subStatusesIter.hasNext();)
         {
            Instance subStatusInst = subStatusesIter.next();

            SubStatus subStatus = new SubStatus();
            subStatus.setSubStatuseText(subStatusInst.getString(I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT));
            subStatuses.add(subStatus);
         }
      }

      assertTrue("There should only be one failure message.", subStatuses.size() == 1);
      assertEquals(
            "OenComService1 no com service located for service: class [MOCK_CLASS], type [MOCK_TYPE], sub-type [MOCK_SUBTYPE].",
            subStatuses.get(0).getSubStatusText());
   }

}
