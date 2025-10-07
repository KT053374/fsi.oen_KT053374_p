package com.cerner.fsi.oen.millennium.msgview.jni;


import com.cerner.fsi.oen.millennium.msgview.MsgviewInvocationHook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JniMsgviewInvocationHook implements MsgviewInvocationHook
{
   private static final Logger log = LoggerFactory.getLogger(JniMsgviewInvocationHook.class);
   @Override
   public void writeEx(int handle, int commit, String user, String location, String source, String sourceref, String event,
         int level, String data)
   {
           if (log.isTraceEnabled())
            {
               log.trace("[handle = " + handle + "]");
               log.trace("[commit = " + commit + "]");
               log.trace("[user = " + user + "]");
	       log.trace("[location = " + location + "]");
               log.trace("[source = " + source + "]");
               log.trace("[sourceref = " + sourceref + "]");
	       log.trace("[event = " + event + "]");
               log.trace("[level = " + level + "]");
               log.trace("[data = " + data + "]");
            }
   }

}
