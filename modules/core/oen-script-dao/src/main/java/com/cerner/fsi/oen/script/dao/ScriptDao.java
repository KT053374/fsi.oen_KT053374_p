package com.cerner.fsi.oen.script.dao;

import java.util.List;

import com.cerner.fsi.oen.script.dao.data.ScriptDo;

public interface ScriptDao
{
   ScriptDo findByName(String name);
   
   List<ScriptDo> findAll();
   
   List<ScriptDo> findAllByLanguage(String language);
   
   List<ScriptDo> findAllByType(String type);
   
   List<ScriptDo> findAllByLanguageAndType(String language, String type);

   void add(ScriptDo scriptDo);

   void update(ScriptDo scriptDo);

   void delete(ScriptDo scriptDo);
}
