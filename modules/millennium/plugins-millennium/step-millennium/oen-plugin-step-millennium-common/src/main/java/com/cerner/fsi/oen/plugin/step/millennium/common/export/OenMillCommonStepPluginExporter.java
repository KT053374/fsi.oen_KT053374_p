package com.cerner.fsi.oen.plugin.step.millennium.common.export;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

public class OenMillCommonStepPluginExporter extends BaseOenModelPluginExporter
{

   @Override
   protected URI getPluginsUri() throws URISyntaxException
   {
      return new URI("urn:cerner:fsi:oen:plugin:step:millennium:common");
   }

}
