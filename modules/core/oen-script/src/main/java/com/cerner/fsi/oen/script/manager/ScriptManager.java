package com.cerner.fsi.oen.script.manager;

import java.util.Map;

public interface ScriptManager
{
   Map<String, String> getScripts();

   Map<String, String> getScriptsByLanguage(String language);

   Map<String, String> getScriptsByType(String type);

   Map<String, String> getScriptsByLanguageAndType(String language, String type);

   Map<String, String> getScriptMetadataByName(String name);

   String loadScriptByName(String name);

   void saveScript(String name, String description, String language, String type, String body);
}
