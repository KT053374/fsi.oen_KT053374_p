package com.cerner.fsi.oen.schema.config;

import java.net.URL;

public class BaseOenDefaultConfigExporter
{
   private OenDefaultConfig oenDefaultConfig;

   private URL defaultConfigUrl;

   public BaseOenDefaultConfigExporter()
   {
   }

   public void export()
   {
      String defaultConfigResourcePath = getClass().getPackage().getName().replace(".", "/") + "/"
            + OenDefaultConfig.DEFAULT_CONFIG_RESOURCE_NAME;

      defaultConfigUrl = getClass().getClassLoader().getResource(defaultConfigResourcePath);

      if (defaultConfigUrl == null)
      {
         throw new IllegalStateException();
      }

      if (oenDefaultConfig == null)
      {
         throw new IllegalStateException();
      }

      oenDefaultConfig.addDefaultConfig(defaultConfigUrl);
   }

   public void unexport()
   {
      // TODO need initlevels first
      // oenDefaultConfig.removeDefaultConfig(defaultConfigUrl);
   }

   public void setOenDefaultConfig(OenDefaultConfig oenDefaultConfig)
   {
      this.oenDefaultConfig = oenDefaultConfig;
   }
}
