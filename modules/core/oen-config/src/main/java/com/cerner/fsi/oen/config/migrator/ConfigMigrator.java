package com.cerner.fsi.oen.config.migrator;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.model.template.definition.TemplateException;

public interface ConfigMigrator
{
   @Transactional
   boolean migrateComChannelToTemplate(String comChannelName, String templateName, String contextName, boolean overwrite)
         throws TemplateException;

   /**
    * Determine whether standard templates will be migrated for a context when it is loaded via
    * {@link OenConfig#load(String)}.
    * 
    * @return whether to migrate templates when loading
    */
   boolean isMigrationEnabled();

   /**
    * Set to true to enable migration of standard templates for a context when it is loaded via
    * {@link OenConfig#load(String)}.
    * 
    * @param migrationEnabled
    */
   void setMigrationEnabled(boolean migrationEnabled);
}
