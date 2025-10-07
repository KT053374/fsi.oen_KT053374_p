package com.cerner.fsi.oen.script.loader;

import java.io.IOException;

import com.cerner.fsi.oen.script.dao.ScriptDao;
import com.cerner.fsi.oen.script.dao.data.ScriptDo;

public class DaoScriptLoader extends BaseScriptLoader
{
   private ScriptDao scriptDao;

   public DaoScriptLoader()
   {
   }

   @Override
   protected ScriptReference[] doFindScripts(String[] context)
   {
      // TODO will determine later if the DAO impl should even support this.
      return null;
   }

   protected String doLoadScript(ScriptReference scriptRef) throws IOException
   {
      ScriptDo scriptDo = scriptDao.findByName(scriptRef.scriptName);

      if (scriptDo == null)
      {
         return null;
      }

      return scriptDo.getScriptBody();
   }

   public void setScriptDao(ScriptDao scriptDao)
   {
      this.scriptDao = scriptDao;
   }
}
