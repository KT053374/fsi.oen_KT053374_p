
package com.cerner.fsi.oen.plugin.template.haad.export;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

public class OenHaadTemplatePluginExporter extends BaseOenModelPluginExporter
{
   protected URI getPluginsUri() throws URISyntaxException
   {
      return new URI("urn:cerner:fsi:oen:plugin:template:haad");
   }
}