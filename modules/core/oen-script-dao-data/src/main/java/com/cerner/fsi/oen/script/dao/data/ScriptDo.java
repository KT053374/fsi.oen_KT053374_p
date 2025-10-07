package com.cerner.fsi.oen.script.dao.data;

public interface ScriptDo
{
   String getName();
   
   void setName(String name);
   
   String getDescription();
   
   void setDescription(String description);
   
   String getType();
   
   void setType(String type);
   
   String getScriptBody();
   
   void setScriptBody(String scriptBody);
   
   public String getLanguage();   

   public void setLanguage(String language);
}
