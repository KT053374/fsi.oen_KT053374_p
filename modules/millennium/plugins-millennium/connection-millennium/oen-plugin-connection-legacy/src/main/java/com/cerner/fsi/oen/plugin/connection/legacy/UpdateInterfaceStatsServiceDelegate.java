package com.cerner.fsi.oen.plugin.connection.legacy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.plugin.connection.legacy.tdb.I_1243014;
import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.client.ServiceDelegate;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;
import com.cerner.system.exception.Verifier;

/**
 * @author [System Integration]
 */
public class UpdateInterfaceStatsServiceDelegate implements ServiceDelegate
{

   private static final Logger log = LoggerFactory.getLogger(UpdateInterfaceStatsServiceDelegate.class);

   // the interface Id for Open Engine inbound interface.
   private final long interfaceId;

   private final long procId;

   public UpdateInterfaceStatsServiceDelegate(long procId, long interfaceId)
   {
      this.procId = procId;
      this.interfaceId = interfaceId;
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ServiceDelegate#begin(com.cerner.system.enterprise.client.ServiceCall)
    */
   @Override
   public void begin(ServiceCall call)
   {
      Verifier.verifyTrue((procId > 0 && interfaceId > 0),
            "The Listener ID/Interface Id provided is not valid. Unable to update statistics for the interface");

   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ServiceDelegate#end()
    */
   @Override
   public void end()
   {

   }

   /*
    * (non-Javadoc)
    * 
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
      final Sequence outList = req.getList(I_1243014.UpdtInStatsReq.OUT_PID);

      req.getStruct(I_1243014.UpdtInStatsReq.IN_PID).setULong(I_1243014.UpdtInStatsReq.IN_PID_.PID, interfaceId);

      final Instance handle = outList.add();

      handle.setULong(I_1243014.UpdtInStatsReq.OUT_PID_.PID, procId);
      handle.setULong(I_1243014.UpdtInStatsReq.OUT_PID_.SPLIT_CNT, 1);

      if (log.isTraceEnabled())
      {
         final StringBuilder builder = new StringBuilder();

         builder.append("\n<================= OEN UpdtInStats Request BEGIN ===================>\n");
         builder.append(req.toString());
         builder.append("<================= OEN UpdtInStats Request END ===================>");

         log.trace(builder.toString());
      }

   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ServiceDelegate#translate(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public Object translate(Instance rep)
   {
      final long repStatus = rep.getULong(I_1243014.UpdtInStatsRep.UPDT_STATS_STATUS);
      Boolean retStatus = Boolean.FALSE;

      if (log.isTraceEnabled())
      {
         final StringBuilder builder = new StringBuilder();

         builder.append("\n<================= OEN UpdtInStats Reply BEGIN ===================>\n");
         builder.append(rep.toString());
         builder.append("<================= OEN UpdtInStats Reply END ===================>");

         log.trace(builder.toString());
      }

      // what is the status?
      if (repStatus == 0)
      {
         // successful
         retStatus = Boolean.TRUE;
      }

      return retStatus;
   }

}
