package com.cerner.fsi.oen.script.loader;

import java.net.MalformedURLException;
import java.net.URL;

public class FileScriptLoader extends BaseFileScriptLoader
{
   protected java.net.URL getScriptDirectoryUrl()
   {
      return getClass().getResource(scriptDir);
   }

   @Override
   protected URL resolveScriptUrl(String[] context, String scriptName) throws MalformedURLException
   {
      String contextPath = constructContextPath(context);
      String scriptUrlString = ensureTrailingSeparator(scriptDir) + contextPath + (scriptName != null ? scriptName : "");
      
      if (log.isTraceEnabled())
      {
         log.trace("[contextPath = " + contextPath + "]");
         log.trace("[scriptUrlString = " + scriptUrlString + "]");
      }
      
      URL scriptUrl = getClass().getResource(scriptUrlString);
      return scriptUrl;
   }
}
