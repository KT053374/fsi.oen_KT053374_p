package com.cerner.fsi.oen.plugin.step.ccl;

import java.util.HashMap;
import java.util.Map;

import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.context.OenGlobalContext;
import com.cerner.fsi.oen.millennium.common.MillenniumInfo;
import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.MessageContext;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.ccl.i18n.CclStepI18n;
import com.cerner.system.enterprise.client.Connection;
import com.cerner.system.enterprise.client.ConnectionFactory;
import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;

/*
 * File - CCLStep.java
 * Created Apr 14, 2009
 *	***************************** MOD BLOCK *****************************
 *	MOD #	FEATURE #	DATE			NAME		DESCRIPTION
 *	000				  Apr 14,2009	JS011247	
 *	***************************** MOD BLOCK *****************************
 */
/**
 * <p>
 * This step is utilized to execute existing CCL user mode scripts and engineeris mode scripts for open engine in-bound flow. Class
 * calls the C++ service - tdb request number 1243020 for executing scripts. Process requires to have specific set of trats that
 * needs to be sent to c++ step. Below is the list of all default values of the traits which can be changed by called
 * setPersonalityTrait method of the instance.
 * </p>
 * 
 * <li>site -> OEOCF</li></br> <li>typesegname -> MSH</li></br> <li>typefieldnumber -> 9</li></br> <li>typecomponentnumber -> 1</li>
 * </br> <li>triggersegname -> MSH</li></br> <li>triggerfieldnumber -> 9</li></br> <li>triggercomponentnumber -> 2</li></br> <li>
 * versegname -> MSH</li></br> <li>verfieldnumber -> 12</li></br> <li>vercomponentnumber -> 1</li></br> <li>structuresegname -> MSH</li>
 * </br> <li>structurefieldnumber -> 9</li></br> <li>structurecomponentnumber -> 3</li></br> <li>RELSEGNAME -> ""</li></br> <li>
 * RELFIELDNUMBER -> ""</li></br> <li>RELCOMPONENTNUMBER -> ""</li></br> <li>MAXBUFFERSIZE -> 330000</li></br> <li>DUMPMSGOBJECT ->
 * 0</li></br> <li>enqueuemessage -> 0</li></br> <li>EDIFLAG -> 0</li></br> <li>FLATTEN_TO -> HL7</li></br> <li>PEND -> ]</li></br>
 * <li>PSEP -> ,</li></br> <li>typescript -> ""</li></br> <li>typescript_eng -> ""</li></br> <li>AutotypeTrig_ind -> 1</li></br> <li>
 * DYNAMICVERSIONIND -> 1</li></br> <li>DelimDynLoad -> 1</li></br> <li>unpack1 -></li></br> <li>unpack2 -></li></br> <li>unpack3 ->
 * </li></br> <li>unpack1_eng -> ""</li></br> <li>unpack2_eng -> ""</li></br> <li>unpack3_eng -> ""</li></br> <li>HL7DELIMS ->
 * [\r][|,~][^,~][&]</li></br> <li>segdelimiter -> (char) 13</li></br></br>
 * 
 * 
 * Copyright (c) 2009 Cerner Corporation
 * 
 * @author JS011247 Shah,Jigar [FSI Engineering]
 */
@HandledEventTypes(MessageLevelEvent.class)
public class CCLStep extends BaseStep
{

   private LoginContext loginContext = null;

   // For STATUS, and FORMAT_STATUS
   private static final int FAIL = 0;

   // private static final int SUCCESS = 1;

   // For DETAIL_FORMAT_STATUS
   // private static final int CCL_PASS = 2;
   private static final int CCL_ERROR = 3;

   // private static final int DYNAMIC = 4;
   private static final int CCL_OK = 5;

   // private static final int CCL_WARNING = 6;
   private static final int DYNAMIC_FAIL = 7;

   private static final int FLATTEN_ERROR = 8;

   private static final String REQUEST_ID = "1243020";

   private Map<String, String> personalityTrait;

   private static final Logger log = LoggerFactory.getLogger(CCLStep.class);

   private MillenniumInfo millenniumInfo = null;

   public CCLStep()
   {
      super();
      initPersonality();
   }

   /**
    * Default value for the traits. These traits are necessary to be passed to CCL step to be able to execute scripts. If value of
    * this traits needs to be changed, that can be achieved by calling setPersonalityTrait method of the instance.
    */
   private void initPersonality()
   {
      personalityTrait = new HashMap<String, String>();
      personalityTrait.put("site", "OEOCF");
      personalityTrait.put("typesegname", "MSH");
      personalityTrait.put("typefieldnumber", "9");
      personalityTrait.put("typecomponentnumber", "1");
      personalityTrait.put("triggersegname", "MSH");
      personalityTrait.put("triggerfieldnumber", "9");
      personalityTrait.put("triggercomponentnumber", "2");
      personalityTrait.put("versegname", "MSH");
      personalityTrait.put("verfieldnumber", "12");
      personalityTrait.put("vercomponentnumber", "1");
      personalityTrait.put("structuresegname", "MSH");
      personalityTrait.put("structurefieldnumber", "9");
      personalityTrait.put("structurecomponentnumber", "3");
      personalityTrait.put("relsegname", "");
      personalityTrait.put("relfieldnumber", "");
      personalityTrait.put("relcomponentnumber", "");
      personalityTrait.put("maxbuffersize", "330000");
      personalityTrait.put("dumpmsgobject", "0");
      personalityTrait.put("enqueuemessage", "0");
      personalityTrait.put("ediflag", "0");
      personalityTrait.put("flatten_to", "HL7");
      personalityTrait.put("pend", "]");
      personalityTrait.put("psep", ",");
      personalityTrait.put("unpack1_eng", "");
      personalityTrait.put("unpack2_eng", "");
      personalityTrait.put("unpack3_eng", "");
      personalityTrait.put("typescript", "");
      personalityTrait.put("typescript_eng", "");
      personalityTrait.put("autotypetrig_ind", "1");
      personalityTrait.put("dynamicversionind", "1");
      personalityTrait.put("delimdynload", "1");
      personalityTrait.put("segdelimiter", (char) 13 + "");
      personalityTrait.put("unpack1", "");
      personalityTrait.put("unpack2", "");
      personalityTrait.put("unpack3", "");
      personalityTrait.put("hl7delims", "[\r][|,~][^,~][&]");
   }

   public void setMillenniumInfo(MillenniumInfo info)
   {
      this.millenniumInfo = info;
   }

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException
   {
      // If we are not logged in attempt to do so.
      if (loginContext == null)
      {
         try
         {
            millenniumInfo = OenGlobalContext.get().getObject(MillenniumInfo.class, MillenniumInfo.MILLENNIUM_INFO_OBJECT_NAME);
            millenniumInfo.login();
            loginContext = millenniumInfo.getLoginContext();

         }
         catch (LoginException e)
         {
            if (log.isErrorEnabled())
            {
               log.error(CclStepI18n.get("com.cerner.fsi.oen.libstep.cclstep.domainloginerror", e.getMessage()), e);
            }

            throw new CCLStepException(e, event.getMessageContext());
         }
         catch (Exception e)
         {
            throw new CCLStepException(e, event.getMessageContext());
         }
      }

      MessageContext messageContext = event.getMessageContext();
      String message = messageContext.getMessagePayload().getString();
      String comChannelName = messageContext.getComChannel().getName();

      Instance reply;
      try
      {
         reply = sendToCCL(message, comChannelName, millenniumInfo.getValueForKey(MillenniumInfo.MILLENNIUM_DOMAIN_NAME));
         String payload = processReply(reply);

         if (payload != null)
         {
            MessagePayload messagePayload = new MessagePayload(payload);
            messageContext.setMessagePayload(messagePayload);
         }
      }
      catch (Exception e)
      {
         throw new CCLStepException(e, event.getMessageContext());
      }

   }

   /**
    * Method to process the reply structure that is returned after calling oen_srvjavacclutil. This method collects all error
    * information and logs them.
    * 
    * @param reply
    *           Instance that represents the reply of tdb id 1243020
    * @return Modified message after executing scripts or null if there as error while calling service.
    */
   public String processReply(Instance reply) throws CCLStepScriptException
   {
      long status = reply.getULong(I_1243020.ScrRep.STATUS);

      Instance unpack_handle;
      if (status == CCLStep.FAIL)
      {
         // find out which one of the three phase failed and log message accordingly
         String errorMessage;
         unpack_handle = reply.getStruct(I_1243020.ScrRep.UNPACK1);
         errorMessage = checkHandleForError(unpack_handle, true);

         if ("".equals(errorMessage))
         {
            unpack_handle = reply.getStruct(I_1243020.ScrRep.UNPACK2);
            errorMessage = checkHandleForError(unpack_handle, false);

            if ("".equals(errorMessage))
            {
               unpack_handle = reply.getStruct(I_1243020.ScrRep.UNPACK3);
               errorMessage = checkHandleForError(unpack_handle, false);
            }
         }

         String msg = CclStepI18n.get("com.cerner.fsi.oen.libstep.ccl.ccl_status_fail", errorMessage);

         if (log.isWarnEnabled())
         {
            log.warn(msg);
         }

         throw new CCLStepScriptException(msg);
      }
      else
      {
         Instance unpack3_handle = reply.getStruct(I_1243020.ScrRep.UNPACK3);
         Object payload = unpack3_handle.getString(I_1243020.ScrRep.UNPACK3_.TX_OUT);

         if (log.isDebugEnabled())
         {
            log.debug(CclStepI18n.get("com.cerner.fsi.oen.libstep.ccl.finalpayload", (String) payload));
         }

         return (String) payload;
      }
   }

   /**
    * Method that is responsible of doing service call to java CCL utility step.
    * 
    * @param message
    * @param comChannelName
    * @param domain
    * @return
    * 
    * @throws Exception
    */
   protected Instance sendToCCL(String message, String comChannelName, String domain) throws Exception
   {
      // TODO convert this method to private once we have framework for JUnit to call handleEvent.
      try
      {
         Connection connection = ConnectionFactory.getInstance().getConnection(loginContext.getSubject(), domain);
         ServiceCall serviceCall = connection.getServiceCall(REQUEST_ID, new CCLServiceDelegate(message, comChannelName,
               personalityTrait));
         return (Instance) serviceCall.call();

      }
      catch (Exception e)
      {
         if (log.isErrorEnabled())
         {
            log.error(CclStepI18n.get("com.cerner.fsi.oen.libstep.ccl.servicecall_fail", REQUEST_ID, e.getMessage()), e);
         }

         throw e;
      }
   }

   private String checkHandleForError(Instance unpack_handle, boolean first)
   {
      int format_status = unpack_handle.getShort(I_1243020.ScrRep.UNPACK1_.DETAIL_FORMAT_STATUS);

      if (format_status != CCLStep.CCL_OK)
      {
         switch (format_status)
         {
            case (CCLStep.CCL_ERROR):
            {
               StringBuilder errorMessage = new StringBuilder();
               Sequence error_handle = null;

               // Log CCL error message
               if (first)
               {
                  error_handle = unpack_handle.getList(I_1243020.ScrRep.UNPACK1_.CCL_ERRORS);
               }
               else
               {
                  error_handle = unpack_handle.getList(I_1243020.ScrRep.UNPACK2_.CCL_ERRORS);
               }

               int size = error_handle.size();

               for (int i = 0; i < size; i++)
               {
                  Instance error = error_handle.get(i);
                  errorMessage.append(error.getString(I_1243020.ScrRep.UNPACK1_.CCL_ERRORS_.ERROR));
               }

               return CclStepI18n.get("com.cerner.fsi.oen.libstep.ccl.ccl_error", errorMessage.toString());
            }
            case (CCLStep.DYNAMIC_FAIL):
            {
               // Log dynamic conversion for message to srvobject failed
               return CclStepI18n.get("com.cerner.fsi.oen.libstep.ccl.dynamic_fail");
            }
            case (CCLStep.FLATTEN_ERROR):
            {
               // Log srvobject could not be flattened to string.
               return CclStepI18n.get("com.cerner.fsi.oen.libstep.ccl.flatten_error");
            }
         }
      }
      return "";
   }

   public void setLoginContext(LoginContext loginContext)
   {
      this.loginContext = loginContext;
   }

   /**
    * Sets traits for calling ccl scripts. This will update any default values set by the class.
    * 
    * @param traits
    *           Map of strings that represent name value pair of traits.
    */
   public void setPersonalityTrait(Map<String, String> traits)
   {
      personalityTrait.putAll(traits);
   }

   public void setSite(String strValue)
   {
      personalityTrait.put("site", strValue);
   }

   public void setTypesegname(String strValue)
   {
      personalityTrait.put("typesegname", strValue);
   }

   public void setTypefieldnumber(String strValue)
   {
      personalityTrait.put("typefieldnumber", strValue);
   }

   public void setTypecomponentnumber(String strValue)
   {
      personalityTrait.put("typecomponentnumber", strValue);
   }

   public void setTriggersegname(String strValue)
   {
      personalityTrait.put("triggersegname", strValue);
   }

   public void setTriggerfieldnumber(String strValue)
   {
      personalityTrait.put("triggerfieldnumber", strValue);
   }

   public void setTriggercomponentnumber(String strValue)
   {
      personalityTrait.put("triggercomponentnumber", strValue);
   }

   public void setVersegname(String strValue)
   {
      personalityTrait.put("versegname", strValue);
   }

   public void setVerfieldnumber(String strValue)
   {
      personalityTrait.put("verfieldnumber", strValue);
   }

   public void setVercomponentnumber(String strValue)
   {
      personalityTrait.put("vercomponentnumber", strValue);
   }

   public void setStructuresegname(String strValue)
   {
      personalityTrait.put("structuresegname", strValue);
   }

   public void setStructurefieldnumber(String strValue)
   {
      personalityTrait.put("structurefieldnumber", strValue);
   }

   public void setStructurecomponentnumber(String strValue)
   {
      personalityTrait.put("structurecomponentnumber", strValue);
   }

   public void setRelsegname(String strValue)
   {
      personalityTrait.put("relsegname", strValue);
   }

   public void setRelfieldnumber(String strValue)
   {
      personalityTrait.put("relfieldnumber", strValue);
   }

   public void setRelcomponentnumber(String strValue)
   {
      personalityTrait.put("relcomponentnumber", strValue);
   }

   public void setMaxbuffersize(String strValue)
   {
      personalityTrait.put("maxbuffersize", strValue);
   }

   public void setDumpmsgobject(String strValue)
   {
      personalityTrait.put("dumpmsgobject", strValue);
   }

   public void setEnqueuemessage(String strValue)
   {
      personalityTrait.put("enqueuemessage", strValue);
   }

   public void setEdiflag(String strValue)
   {
      personalityTrait.put("ediflag", strValue);
   }

   public void setFlatten_to(String strValue)
   {
      personalityTrait.put("flatten_to", strValue);
   }

   public void setPend(String strValue)
   {
      personalityTrait.put("pend", strValue);
   }

   public void setPsep(String strValue)
   {
      personalityTrait.put("psep", strValue);
   }

   public void setUnpack1_eng(String strValue)
   {
      personalityTrait.put("unpack1_eng", strValue);
   }

   public void setUnpack2_eng(String strValue)
   {
      personalityTrait.put("unpack2_eng", strValue);
   }

   public void setUnpack3_eng(String strValue)
   {
      personalityTrait.put("unpack3_eng", strValue);
   }

   public void setTypescript(String strValue)
   {
      personalityTrait.put("typescript", strValue);
   }

   public void setTypescript_eng(String strValue)
   {
      personalityTrait.put("typescript_eng", strValue);
   }

   public void setTutotypetrig_ind(String strValue)
   {
      personalityTrait.put("autotypetrig_ind", strValue);
   }

   public void setDynamicversionind(String strValue)
   {
      personalityTrait.put("dynamicversionind", strValue);
   }

   public void setDelimdynload(String strValue)
   {
      personalityTrait.put("delimdynload", strValue);
   }

   public void setSegdelimiter(String strValue)
   {
      personalityTrait.put("segdelimiter", strValue);
   }

   public void setUnpack1(String strValue)
   {
      personalityTrait.put("unpack1", strValue);
   }

   public void setUnpack2(String strValue)
   {
      personalityTrait.put("unpack2", strValue);
   }

   public void setUnpack3(String strValue)
   {
      personalityTrait.put("unpack3", strValue);
   }

   public void setHl7delims(String strValue)
   {
      personalityTrait.put("hl7delims", strValue);
   }

   public String getSite()
   {
      return personalityTrait.get("site");
   }

   public String getTypesegname()
   {
      return personalityTrait.get("typesegname");
   }

   public String getTypefieldnumber()
   {
      return personalityTrait.get("typefieldnumber");
   }

   public String getTypecomponentnumber()
   {
      return personalityTrait.get("typecomponentnumber");
   }

   public String getTriggersegname()
   {
      return personalityTrait.get("triggersegname");
   }

   public String getTriggerfieldnumber()
   {
      return personalityTrait.get("triggerfieldnumber");
   }

   public String getTriggercomponentnumber()
   {
      return personalityTrait.get("triggercomponentnumber");
   }

   public String getVersegname()
   {
      return personalityTrait.get("versegname");
   }

   public String getVerfieldnumber()
   {
      return personalityTrait.get("verfieldnumber");
   }

   public String getVercomponentnumber()
   {
      return personalityTrait.get("vercomponentnumber");
   }

   public String getStructuresegname()
   {
      return personalityTrait.get("structuresegname");
   }

   public String getStructurefieldnumber()
   {
      return personalityTrait.get("structurefieldnumber");
   }

   public String getStructurecomponentnumber()
   {
      return personalityTrait.get("structurecomponentnumber");
   }

   public String getRelsegname()
   {
      return personalityTrait.get("relsegname");
   }

   public String getRelfieldnumber()
   {
      return personalityTrait.get("relfieldnumber");
   }

   public String getRelcomponentnumber()
   {
      return personalityTrait.get("relcomponentnumber");
   }

   public String getMaxbuffersize()
   {
      return personalityTrait.get("maxbuffersize");
   }

   public String getDumpmsgobject()
   {
      return personalityTrait.get("dumpmsgobject");
   }

   public String getEnqueuemessage()
   {
      return personalityTrait.get("enqueuemessage");
   }

   public String getEdiflag()
   {
      return personalityTrait.get("ediflag");
   }

   public String getFlatten_to()
   {
      return personalityTrait.get("flatten_to");
   }

   public String getPend()
   {
      return personalityTrait.get("pend");
   }

   public String getPsep()
   {
      return personalityTrait.get("psep");
   }

   public String getUnpack1_eng()
   {
      return personalityTrait.get("unpack1_eng");
   }

   public String getUnpack2_eng()
   {
      return personalityTrait.get("unpack2_eng");
   }

   public String getUnpack3_eng()
   {
      return personalityTrait.get("unpack3_eng");
   }

   public String getTypescript()
   {
      return personalityTrait.get("typescript");
   }

   public String getTypescript_eng()
   {
      return personalityTrait.get("typescript_eng");
   }

   public String getTutotypetrig_ind()
   {
      return personalityTrait.get("autotypetrig_ind");
   }

   public String getDynamicversionind()
   {
      return personalityTrait.get("dynamicversionind");
   }

   public String getDelimdynload()
   {
      return personalityTrait.get("delimdynload");
   }

   public String getSegdelimiter()
   {
      return personalityTrait.get("segdelimiter");
   }

   public String getUnpack1()
   {
      return personalityTrait.get("unpack1");
   }

   public String getUnpack2()
   {
      return personalityTrait.get("unpack2");
   }

   public String getUnpack3()
   {
      return personalityTrait.get("unpack3");
   }

   public String getHl7delims()
   {
      return personalityTrait.get("hl7delims");
   }

}
