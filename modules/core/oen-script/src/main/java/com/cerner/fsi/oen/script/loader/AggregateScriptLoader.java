package com.cerner.fsi.oen.script.loader;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

public class AggregateScriptLoader extends BaseScriptLoader
{
   private final List<ScriptLoader> scriptLoaders = new LinkedList<ScriptLoader>();

   @Override
   public ScriptReference[] findScripts(String[] context, ClassLoader classLoader) throws ScriptLoadingException
   {
      List<ScriptReference> scripts = new LinkedList<ScriptReference>();

      for (ScriptLoader scriptLoader : scriptLoaders)
      {
         scripts.addAll(Arrays.asList(scriptLoader.findScripts(context, classLoader)));
      }

      return scripts.toArray(new ScriptReference[0]);
   }

   @Override
   protected ScriptReference[] doFindScripts(String[] context)
   {
      // findScripts(..) is overridden instead and delegates to the aggregated script loaders, so
      // that finding and loading is done pairwise by each loader.
      throw new UnsupportedOperationException();
   }

   protected String doLoadScript(ScriptReference scriptRef) throws IOException
   {
      String script = null;

      for (ScriptLoader scriptLoader : scriptLoaders)
      {
         script = ((BaseScriptLoader) scriptLoader).doLoadScript(scriptRef);

         if (script != null)
         {
            break;
         }
      }

      return script;
   }

   public void setScriptLoaders(Collection<ScriptLoader> scriptLoaders)
   {
      this.scriptLoaders.clear();
      this.scriptLoaders.addAll(scriptLoaders);
   }

}
