package com.cerner.fsi.oen.plugin.connection.legacy.export;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

/**
 * @author [System Integration]
 */
public class OenLegacyConnPluginExporter extends BaseOenModelPluginExporter
{
   @Override
   protected URI getPluginsUri() throws URISyntaxException
   {
      return new URI("urn:cerner:fsi:oen:plugin:conn:legacy");
   }

}
