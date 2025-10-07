package com.cerner.fsi.oen.script.loader;

import java.util.Arrays;

public class ScriptReference
{
   protected String[] context;

   protected String scriptName;

   protected String scriptPath;

   public ScriptReference()
   {
   }

   public ScriptReference(String scriptName)
   {
      this.scriptName = scriptName;
   }

   public ScriptReference(String[] context, String scriptName, String scriptPath)
   {
      this.context = context;
      this.scriptName = scriptName;
      this.scriptPath = scriptPath;
   }

   public String[] getContext()
   {
      return context;
   }

   public void setContext(String[] context)
   {
      this.context = context;
   }

   public String getScriptName()
   {
      return scriptName;
   }

   public void setScriptName(String scriptName)
   {
      this.scriptName = scriptName;
   }

   public String getScriptPath()
   {
      return scriptPath;
   }

   public void setScriptPath(String scriptPath)
   {
      this.scriptPath = scriptPath;
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + Arrays.hashCode(context);
      result = prime * result + ((scriptName == null) ? 0 : scriptName.hashCode());
      result = prime * result + ((scriptPath == null) ? 0 : scriptPath.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;
      ScriptReference other = (ScriptReference) obj;
      if (!Arrays.equals(context, other.context))
         return false;
      if (scriptName == null)
      {
         if (other.scriptName != null)
            return false;
      }
      else if (!scriptName.equals(other.scriptName))
         return false;
      if (scriptPath == null)
      {
         if (other.scriptPath != null)
            return false;
      }
      else if (!scriptPath.equals(other.scriptPath))
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "ScriptReference [context=" + Arrays.toString(context) + ", scriptName=" + scriptName + ", scriptPath=" + scriptPath
            + "]";
   }

}
