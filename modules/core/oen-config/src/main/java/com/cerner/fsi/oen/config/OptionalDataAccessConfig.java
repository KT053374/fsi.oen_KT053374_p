package com.cerner.fsi.oen.config;

/**
 * Interface for a configuration API that has the ability to enable or disable its access to the database.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface OptionalDataAccessConfig
{
   /**
    * Check whether data access has been enabled.
    * 
    * @return true if data access is enabled
    */
   boolean isDataAccessEnabled();

   /**
    * Enabled or disable data access on this configuration API.
    * 
    * @param isDataAccessEnabled
    */
   void setDataAccessEnabled(boolean isDataAccessEnabled);
}
