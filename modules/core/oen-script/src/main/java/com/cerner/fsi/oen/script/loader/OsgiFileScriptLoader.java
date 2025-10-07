package com.cerner.fsi.oen.script.loader;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

import com.cerner.fsi.oen.common.util.ResourceDiscoverer;

public class OsgiFileScriptLoader extends BaseFileScriptLoader
{
   private ResourceDiscoverer resourceDiscoverer;

   public OsgiFileScriptLoader()
   {
   }

   @Override
   protected URL getScriptDirectoryUrl()
   {
      URL baseDirectory = resourceDiscoverer.getWorkDirLocation();
      if (baseDirectory == null)
      {
         return null;
      }

      String scriptDirectoryString = ensureTrailingSeparator(baseDirectory.toExternalForm()) + ensureTrailingSeparator(scriptDir);
      try
      {
         URL scriptDirectoryUrl = new URL(scriptDirectoryString);
         return scriptDirectoryUrl;
      }
      catch (IOException e)
      {
         return null;
      }
   }

   @Override
   protected URL resolveScriptUrl(String[] context, String scriptName) throws MalformedURLException
   {
      URL scriptDirectoryUrl = getScriptDirectoryUrl();

      if (scriptDirectoryUrl == null)
      {
         return null;
      }

      String contextPath = constructContextPath(context);
      String scriptDirectoryUrlString = ensureTrailingSeparator(scriptDirectoryUrl.toExternalForm());
      String scriptUrlString = scriptDirectoryUrlString + constructContextPath(context) + (scriptName != null ? scriptName : "");

      if (log.isTraceEnabled())
      {
         log.trace("[contextPath = " + contextPath + "]");
         log.trace("[scriptDirectoryUrlString = " + scriptDirectoryUrlString + "]");
         log.trace("[scriptUrlString = " + scriptUrlString + "]");
      }

      URL scriptUrl = new URL(scriptUrlString);
      return scriptUrl;
   }

   public void setResourceDiscoverer(ResourceDiscoverer resourceDiscoverer)
   {
      this.resourceDiscoverer = resourceDiscoverer;
   }
}
