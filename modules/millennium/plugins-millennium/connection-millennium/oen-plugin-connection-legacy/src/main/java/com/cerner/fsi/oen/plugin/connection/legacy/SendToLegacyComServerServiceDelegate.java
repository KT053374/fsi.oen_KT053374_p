package com.cerner.fsi.oen.plugin.connection.legacy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.plugin.connection.legacy.tdb.I_1243110;
import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.client.ServiceDelegate;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.exception.Verifier;

/**
 * @author [System Integration]
 */
public class SendToLegacyComServerServiceDelegate implements ServiceDelegate
{
   private static final Logger log = LoggerFactory.getLogger(SendToLegacyComServerServiceDelegate.class);

   // the interface Id for Open Engine inbound interface.
   private final long interfaceId;

   // the queue id for the enqueued transaction
   private final double cqmQueueId;

   // the message size
   private final long messageSize;

   // Same is listener Alias/proc id in Openview.
   private final long procId;

   // the Trigger ID
   private final double cqmTriggerId;

   /**
    * <p>
    * Constructs a <code>SendToComServerServiceDelegate</code> instance using the provided parameters.
    * </p>
    * 
    * @param cqmQueueID
    *           The cqm_oeninterface_que Id for the enqueued transaction.
    * @param msgSize
    *           The message size.
    */
   public SendToLegacyComServerServiceDelegate(double cqmQueueID, long msgSize, double cqmTriggerId, long procId, long interfaceId)
   {
      this.cqmQueueId = cqmQueueID;
      this.messageSize = msgSize;
      this.cqmTriggerId = cqmTriggerId;
      this.procId = procId;
      this.interfaceId = interfaceId;
   }

   /**
    * @see com.cerner.system.enterprise.client.ServiceDelegate#begin(com.cerner.system.enterprise.client.ServiceCall)
    */
   @Override
   public void begin(ServiceCall call)
   {
      // verify that the queue id for the enqueued transaction is positive ie greater than 0.0
      Verifier.verifyPositive(this.cqmQueueId,
            "The queue Id provided is invalid. Unable to perform service call to notify the Esi com server.");
      // verify that the message size is valid ie greater than zero
      Verifier.verifyPositive(this.messageSize,
            "The message size provided is invalid. Unable to perform service call to notify the Esi com server.");
      Verifier.verify(cqmTriggerId > 0 && procId > 0 && interfaceId > 0,
            "Trigger ID/Proc ID/Interface ID one of the value is invalid");

   }

   /**
    * @see com.cerner.system.enterprise.client.ServiceDelegate#end()
    */
   @Override
   public void end()
   {

   }

   /**
    * @see com.cerner.system.enterprise.client.ServiceDelegate#error(java.lang.Exception)
    */
   @Override
   public void error(Exception e)
   {
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ServiceDelegate#prepare(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public void prepare(Instance req)
   {
      final Instance routeInstance = req.getList(I_1243110.RouteReq.ROUTE_LIST).add();

      // populate the request
      req.setULong(I_1243110.RouteReq.INTERFACEID, interfaceId);
      req.setULong(I_1243110.RouteReq.TX_SIZE, messageSize);
      req.setDouble(I_1243110.RouteReq.QUEUEID, cqmQueueId);

      routeInstance.setULong(I_1243110.RouteReq.ROUTE_LIST_.R_PID, procId);
      routeInstance.setULong(I_1243110.RouteReq.ROUTE_LIST_.SPLIT_CNT, 1);

      final Instance trigInstance = routeInstance.getList(I_1243110.RouteReq.ROUTE_LIST_.TRIGGERS).add();

      trigInstance.setDouble(I_1243110.RouteReq.ROUTE_LIST_.TRIGGERS_.TID, cqmTriggerId);

      req.setULong(I_1243110.RouteReq.ROLLBACKFLAG, 0);

      // is tracing enabled for this class?
      if (log.isTraceEnabled())
      {
         final StringBuilder builder = new StringBuilder();

         builder.append("\n<================= OEN RouteTrigger Request BEGIN ===================>\n");
         builder.append(req.toString());
         builder.append("<================= OEN RouteTrigger Request END ===================>");

         log.trace(builder.toString());
      }

   }

   /**
    * @see com.cerner.system.enterprise.client.ServiceDelegate#translate(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public Object translate(Instance rep)
   {
      final long repStatus = rep.getULong(I_1243110.RouteRep.ROUTE_STATUS);
      final Boolean retStatus;

      // is tracing enabled for this class?
      if (log.isTraceEnabled())
      {
         final StringBuilder builder = new StringBuilder();

         builder.append("\n<================= OEN RouteTrigger Reply BEGIN ===================>\n");
         builder.append(rep.toString());
         builder.append("<================= OEN RouteTrigger Reply END ===================>");

         log.trace(builder.toString());
      }

      // what is the status?
      if (repStatus == 0)
      {
         // successful
         retStatus = Boolean.TRUE;
      }
      else
      {
         // failed
         retStatus = Boolean.FALSE;
      }

      return retStatus;
   }

}
