package com.cerner.fsi.oen.plugin.step.ccl;

import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.client.ServiceDelegate;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;

/*
 * File - CCLServiceDelegate.java
 * Created Apr 14, 2009
 *	***************************** MOD BLOCK *****************************
 *	MOD #	FEATURE #   DATE			NAME		DESCRIPTION
 *	000	xxx     	   Apr 14,2009	JS011247	Initial Creation.
 *	***************************** MOD BLOCK *****************************
 */
/**
 * <br/>
 * Copyright (c) 2009 Cerner Corporation
 * @author JS011247 Shah,Jigar [FSI Engineering]
 */
public class CCLServiceDelegate implements ServiceDelegate
{

   private final String msgString;
   private final String comChannelName;
   private final Map<String, String> traits;
   private static final Logger log = LoggerFactory.getLogger(CCLServiceDelegate.class);

   /**
    * 
    * @param message
    *   Message in java string that needs to be sent to ESI.
    * @param comChannelName
    *   Name of the com-channel that is processing message.
    * @param traits
    *   List of Name Value pairs as Map<String, String>. This list identifies all required personality to execute CCL step.
    */

   public CCLServiceDelegate (String message, String comChannelName, Map<String, String> traits)
   {
      msgString = message;
      this.comChannelName = comChannelName;
      this.traits = traits;
   }

   /* (non-Javadoc)
    * @see com.cerner.system.enterprise.client.ServiceDelegate#begin(com.cerner.system.enterprise.client.ServiceCall)
    */
   public void begin (ServiceCall call)
   {
      //TODO verify that message is not empty.
   }

   /* (non-Javadoc)
    * @see com.cerner.system.enterprise.client.ServiceDelegate#end()
    */
   public void end ()
   {
      //Do nothing
   }

   /* (non-Javadoc)
    * @see com.cerner.system.enterprise.client.ServiceDelegate#error(java.lang.Exception)
    */
   public void error (Exception e)
   {
     //Do nothing
   }

   /* (non-Javadoc)
    * @see com.cerner.system.enterprise.client.ServiceDelegate#prepare(com.cerner.system.enterprise.data.Instance)
    */
   public void prepare (Instance req)
   {
      try
      {
         //Encode message string so that c++ server can understand.
         req.setAsIs(I_1243020.ScrReq.TRANSACTION, msgString.getBytes("US-ASCII"));

         req.setString(I_1243020.ScrReq.PROC_ID, comChannelName);

         Sequence nameValuePairs = req.getList(I_1243020.ScrReq.STRINGLIST);
         Set<Entry<String, String>> entrySet = traits.entrySet();

         for (Entry<String, String> pair : entrySet)
         {
            Instance nameValue = nameValuePairs.add();
            nameValue.setString(I_1243020.ScrReq.STRINGLIST_.NAME, pair.getKey());
            nameValue.setString(I_1243020.ScrReq.STRINGLIST_.VALUE, pair.getValue());
         }
      }
      catch (UnsupportedEncodingException e)
      {
         throw new RuntimeException(e);
      }

      if (log.isTraceEnabled())
      {
         StringBuilder msg = new StringBuilder();
         msg.append("*****************REQUEST TO JAVA CCL STEP START*********************");
         msg.append(req.toString());
         msg.append("*****************REQUEST TO JAVA CCL STEP END***********************");
         log.trace(msg.toString());
      }

   }

   /* (non-Javadoc)
    * @see com.cerner.system.enterprise.client.ServiceDelegate#translate(com.cerner.system.enterprise.data.Instance)
    */
   public Object translate (Instance rep)
   {
      if (log.isTraceEnabled())
      {
         StringBuilder msg = new StringBuilder();
         msg.append("*****************REPLY FROM JAVA CCL STEP START*********************");
         msg.append(rep.toString());
         msg.append("*****************REPLY FROM JAVA CCL STEP END***********************");
         log.trace(msg.toString());
      }

      return rep;
   }

}
