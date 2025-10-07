package com.cerner.fsi.oen.script.loader;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;

public abstract class BaseFileScriptLoader extends BaseScriptLoader
{
   public static final String DEFAULT_SCRIPT_DIR = "/scripts/";

   protected String scriptDir = DEFAULT_SCRIPT_DIR;

   public BaseFileScriptLoader()
   {
   }

   @Override
   protected ScriptReference[] doFindScripts(String[] context) throws ScriptLoadingException
   {
      File scriptDirectory = null;
      try
      {
         URL scriptUrl = resolveScriptUrl(context, null);
         if (scriptUrl != null)
         {
            scriptDirectory = new File(scriptUrl.toURI());
         }
      }
      catch (IOException e)
      {
         throw new ScriptLoadingException(e);
      }
      catch (URISyntaxException e)
      {
         throw new ScriptLoadingException(e);
      }

      File[] scriptFiles = scriptDirectory != null ? scriptDirectory.listFiles() : null;
      if (scriptFiles == null)
      {
         return new ScriptReference[0];
      }

      if (log.isTraceEnabled())
      {
         log.trace("[scriptFiles = " + Arrays.toString(scriptFiles) + "]");
      }

      List<ScriptReference> scriptRefs = new ArrayList<ScriptReference>(scriptFiles.length);
      for (int i = 0; i < scriptFiles.length; i++)
      {
         if (scriptFiles[i].isDirectory())
         {
            if (log.isTraceEnabled())
            {
               log.trace("scriptFile " + scriptFiles[i] + " is a directory; skipping.");
            }

            continue;
         }

         scriptRefs.add(new ScriptReference(context, scriptFiles[i].getName(), scriptFiles[i].getAbsolutePath()));
      }

      if (log.isTraceEnabled())
      {
         log.trace("[scriptRefs = " + scriptRefs + "]");
      }

      return scriptRefs.toArray(new ScriptReference[0]);
   }

   protected abstract URL getScriptDirectoryUrl();

   protected String doLoadScript(ScriptReference scriptRef) throws IOException
   {
      if (scriptRef.scriptName == null)
      {
         return null;
      }

      URL scriptUrl = resolveScriptUrl(scriptRef.context, scriptRef.scriptName);

      if (scriptUrl == null)
      {
         return null;
      }

      InputStream is = null;
      try
      {
         is = scriptUrl.openStream();
         BufferedReader reader = new BufferedReader(new InputStreamReader(is));
         return IOUtils.toString(reader);
      }
      finally
      {
         if (is != null)
         {
            try
            {
               is.close();
            }
            catch (IOException e2)
            {
            }
         }
      }
   }

   protected abstract URL resolveScriptUrl(String[] context, String scriptName) throws MalformedURLException;

   protected static String ensureTrailingSeparator(String path)
   {
      if (path.charAt(path.length() - 1) != '/')
      {
         path += '/';
      }
      return path;
   }

   protected static String constructContextPath(String[] context)
   {
      return context != null && context.length > 0 ? ensureTrailingSeparator(StringUtils.join(context, '/')) : "";
   }

   public void setScriptDir(String scriptDir)
   {
      this.scriptDir = scriptDir;
   }
}
