package com.cerner.fsi.oen.plugin.connection.legacy;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.plugin.connection.legacy.i18n.OenLegacyConnI18n;
import com.cerner.fsi.oen.plugin.connection.legacy.tdb.I_1215357;
import com.cerner.system.enterprise.client.ScriptCall;
import com.cerner.system.enterprise.client.ScriptDelegate;
import com.cerner.system.enterprise.client.ScriptException;
import com.cerner.system.enterprise.client.ScriptStatus;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.exception.Verifier;

/**
 * @author [System Integration]
 */
public class CqmInsertTriggerScriptDelegate implements ScriptDelegate
{
   private final Logger log = LoggerFactory.getLogger(CqmInsertTriggerScriptDelegate.class);

   private final double triggerId;

   private final double queueId;

   private final double listenerId;

   // 0001 Using SimpleDateFormat, script expects local timezone
   private static final ThreadLocal<SimpleDateFormat> dateFormat = new ThreadLocal<SimpleDateFormat>() {
      @Override
      protected SimpleDateFormat initialValue() {
         return new SimpleDateFormat("yyyyMMddHHmmss");
      }
   }; // 0001

   private static final String TABLE_NAME = "cqm_oeninterface_tr_1";

   public CqmInsertTriggerScriptDelegate(double triggerId, double queueId, double listenerId)
   {
      this.triggerId = triggerId;
      this.queueId = queueId;
      this.listenerId = listenerId;
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ScriptDelegate#begin(com.cerner.system.enterprise.client.ScriptCall)
    */
   @Override
   public void begin(ScriptCall call)
   {
      Verifier.verifyTrue((queueId > 0.0 && listenerId > 0.0), // 0001
            "The values provided to insert into table are not valid. Unable to perform script call");
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ScriptDelegate#end()
    */
   @Override
   public void end()
   {
   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ScriptDelegate#error(java.lang.Exception)
    */
   @Override
   public void error(Exception e)
   {

   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ScriptDelegate#prepare(com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public void prepare(Instance req)
   {
      req.setString(I_1215357.Request.TABLENAME, TABLE_NAME);
      req.setDouble(I_1215357.Request.TRIGGER_ID, triggerId);
      req.setDouble(I_1215357.Request.QUEUE_ID, queueId);
      req.setDouble(I_1215357.Request.LISTENER_ID, listenerId);
      req.setLong(I_1215357.Request.PRIORITY, CQMConstants.Priorities.LOW);
      req.setShort(I_1215357.Request.ACTIVE_IND, CQMConstants.ActivityIndicators.ACTIVE);
      req.setLong(I_1215357.Request.NUMBER_OF_RETRIES, 1);

      // Script takes HL7 format of date YYYYMMDDHHMMSS
      // 0001 begin
      String date = dateFormat.get().format(new Date());

      req.setString(I_1215357.Request.CREATE_DT_TM, date);
      req.setString(I_1215357.Request.SCHEDULE_DT_TM, date);
      req.setString(I_1215357.Request.LAST_RETRY_DT_TM, date);
      req.setString(I_1215357.Request.PROCESS_START_DT_TM, date);
      // 0001 end

      req.setShort(I_1215357.Request.PROCESS_STATUS_FLAG, CQMConstants.ProcessStatuses.ACTIVE);
      req.setString(I_1215357.Request.TRIGGER_STATUS_TEXT, CQMConstants.CQM_TRIGGER_STATUS_TEXT_DEFAULT);
      req.setShort(I_1215357.Request.L_R_PROCESS_STATUS_FLAG, (short) 1); // 0001
      req.setString(I_1215357.Request.L_R_TRIGGER_STATUS_TEXT, CQMConstants.CQM_L_R_TRIGGER_STATUS_TEXT_DEFAULT);
      req.setShort(I_1215357.Request.DEBUG_IND, CQMConstants.CQM_DEBUG_IND_DEFAULT);
      req.setShort(I_1215357.Request.VERBOSITY_FLAG, CQMConstants.VerbosityFlags.WARNING);
      req.setDouble(I_1215357.Request.UPDT_ID, CQMConstants.CQM_UPDT_ID_DEFAULT);
      req.setLong(I_1215357.Request.UPDT_TASK, CQMConstants.CQM_UPDT_TASK_DEFAULT);
      req.setLong(I_1215357.Request.UPDT_CNT, CQMConstants.CQM_INITIAL_UPDT_CNT);
      req.setDouble(I_1215357.Request.UPDT_APPLCTX, CQMConstants.CQM_UPDT_APPLCTX_DEFAULT);

      if (log.isDebugEnabled())
      {
         StringBuilder builder = new StringBuilder();
         builder.append("\n<================= CQM Insert Trigger Request BEGIN ===================>\n");
         builder.append(req.toString());
         builder.append("\n<================= CQM Insert Trigger Request End ++===================>\n");
         log.debug(builder.toString());
      }

   }

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.system.enterprise.client.ScriptDelegate#translate(com.cerner.system.enterprise.client.ScriptStatus,
    * com.cerner.system.enterprise.client.ScriptException, com.cerner.system.enterprise.data.Instance)
    */
   @Override
   public Object translate(ScriptStatus status, ScriptException warnings, Instance rep)
   {
      if (log.isDebugEnabled())
      {
         StringBuilder builder = new StringBuilder();
         builder.append("\n<================= CQM Insert Trigger Reply BEGIN ===================>\n");
         builder.append(rep.toString());
         builder.append("\n<================= CQM Insert Trigger Reply End ++===================>\n");
         log.debug(builder.toString());
      }

      if (status.toString().equalsIgnoreCase("success"))
      {
         return new Double(rep.getDouble(I_1215357.Reply.TRIGGER_ID));
      }
      else
      {
         if (log.isErrorEnabled())
         {
            String scriptStatus = rep.getStruct(I_1215357.Reply.STATUS_DATA).getString(I_1215357.Reply.STATUS_DATA_.STATUS);
            log.error(OenLegacyConnI18n.get("com.cerner.fsi.oen.libconn.legacy.outbound.scriptdelegates.cqminserttrigger_failed",
                  scriptStatus), warnings);
         }
         return new Double(0.0);
      }
   }

}
