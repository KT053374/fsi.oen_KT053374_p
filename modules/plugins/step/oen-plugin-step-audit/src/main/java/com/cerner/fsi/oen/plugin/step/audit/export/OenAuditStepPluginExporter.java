package com.cerner.fsi.oen.plugin.step.audit.export;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

public class OenAuditStepPluginExporter extends BaseOenModelPluginExporter
{
   protected URI getPluginsUri() throws URISyntaxException
   {
      return new URI("urn:cerner:fsi:oen:step:audit");
   }
}
