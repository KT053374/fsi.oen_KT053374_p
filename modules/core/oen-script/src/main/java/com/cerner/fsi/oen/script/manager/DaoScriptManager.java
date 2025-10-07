package com.cerner.fsi.oen.script.manager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.script.dao.ScriptDao;
import com.cerner.fsi.oen.script.dao.data.ScriptDo;
import com.cerner.fsi.oen.script.model.ScriptModel;

public class DaoScriptManager implements ScriptManager
{
   private static final Logger log = LoggerFactory.getLogger(ScriptManager.class);

   private ScriptDao scriptDao;
   
   private ScriptModel scriptModel;

   public DaoScriptManager()
   {
   }

   public synchronized Map<String, String> getScripts()
   {
      List<ScriptDo> scriptDos = scriptDao.findAll();
      return toMap(scriptDos);
   }

   public synchronized Map<String, String> getScriptsByLanguage(String language)
   {
      List<ScriptDo> scriptDos = scriptDao.findAllByLanguage(language);
      return toMap(scriptDos);
   }

   public synchronized Map<String, String> getScriptsByType(String type)
   {
      List<ScriptDo> scriptDos = scriptDao.findAllByType(type);
      return toMap(scriptDos);
   }

   public synchronized Map<String, String> getScriptsByLanguageAndType(String language, String type)
   {
      List<ScriptDo> scriptDos = scriptDao.findAllByLanguageAndType(language, type);
      return toMap(scriptDos);
   }

   public synchronized Map<String, String> getScriptMetadataByName(String name)
   {
      ScriptDo scriptDo = scriptDao.findByName(name);

      Map<String, String> metadata = new HashMap<String, String>();

      metadata.put("name", scriptDo.getName());
      metadata.put("description", scriptDo.getDescription());
      metadata.put("language", scriptDo.getLanguage());
      metadata.put("type", scriptDo.getType());

      return metadata;
   }

   public synchronized String loadScriptByName(String name)
   {
      ScriptDo scriptDo = scriptDao.findByName(name);

      if (scriptDo == null)
      {
         return null;
      }

      return scriptDo.getScriptBody();
   }

   public synchronized void saveScript(String name, String description, String language, String type, String body)
   {
      ScriptDo scriptDo = scriptDao.findByName(name);
      boolean isNew = false;
      
      if (scriptDo == null)
      {
         scriptDo = scriptModel.createScriptDo();
         scriptDo.setName(name);
         
         isNew = true;
      }

      scriptDo.setDescription(description);
      scriptDo.setLanguage(language.toLowerCase());
      scriptDo.setType(type);
      scriptDo.setScriptBody(body);

      if (isNew)
      {
         scriptDao.add(scriptDo);
      }
      else
      {
         scriptDao.update(scriptDo);
      }
   }

   private Map<String, String> toMap(List<ScriptDo> scriptDos)
   {
      Map<String, String> scripts = new HashMap<String, String>(scriptDos.size());

      for (ScriptDo scriptDo : scriptDos)
      {
         scripts.put(scriptDo.getName(), scriptDo.getDescription());
      }

      return scripts;
   }

   public void setScriptDao(ScriptDao scriptDao)
   {
      this.scriptDao = scriptDao;
   }
   
   public void setScriptModel(ScriptModel scriptModel)
   {
      this.scriptModel = scriptModel;
   }
}
