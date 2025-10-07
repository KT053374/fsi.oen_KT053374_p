package com.cerner.fsi.oen.script.model;

import java.util.Calendar;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.script.dao.data.LegacyScriptDo;
import com.cerner.fsi.oen.script.dao.data.ScriptDo;

public class LegacyScriptModel implements ScriptModel
{
   private TimeZoneRetriever timeZoneRetriever;
   
   private volatile Calendar calendar;
   
   public LegacyScriptModel()
   {
   }
   
   public ScriptDo createScriptDo()
   {
      LegacyScriptDo scriptDo = new LegacyScriptDo();
      
      scriptDo.setNotExecutable((short) 0);
      scriptDo.setReadOnly((short) 0);
      scriptDo.setUpdtDateDisplay(getDateString());
      scriptDo.setUpdtTimeDisplay(getTimeString());
      scriptDo.setBuildDateDisplay("");
      scriptDo.setBuildTimeDisplay("");
      scriptDo.setReferenceCount(1);

      return scriptDo;
   }
   
   public void prepareScriptDoForUpdate(ScriptDo scriptDo)
   {
      LegacyScriptDo legacyScriptDo = (LegacyScriptDo) scriptDo;
      
      legacyScriptDo.setUpdtDateDisplay(getDateString());
      legacyScriptDo.setUpdtTimeDisplay(getTimeString());
      legacyScriptDo.setReferenceCount(legacyScriptDo.getReferenceCount() + 1);
   }
   
   private String getDateString()
   {
      StringBuilder dateString = new StringBuilder();
      Calendar calendar = getCalendar();
      
      dateString.append(calendar.get(Calendar.MONTH));
      dateString.append("/");
      dateString.append(calendar.get(Calendar.DATE));
      dateString.append("/");
      dateString.append(calendar.get(Calendar.YEAR));
      
      return dateString.toString();
   }
   
   private String getTimeString()
   {
      StringBuilder timeString = new StringBuilder();
      Calendar calendar = getCalendar();
      
      timeString.append(calendar.get(Calendar.HOUR_OF_DAY));
      timeString.append(":");
      timeString.append(calendar.get(Calendar.MINUTE));
      timeString.append(":00"); 
      
      return timeString.toString();
   }
   
   private Calendar getCalendar()
   {
      if (calendar == null)
      {
         synchronized (this)
         {
            if (calendar == null)
            {
               calendar = Calendar.getInstance(timeZoneRetriever.getTimeZone());
            }

         }
      }
      return calendar;
   }
   
   public void setTimeZoneRetriever(TimeZoneRetriever timeZoneRetriever)
   {
      this.timeZoneRetriever = timeZoneRetriever;
   }
}
