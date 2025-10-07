/**
 * Created: Nov 23, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Nov 23, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.step.mail.export;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

/**
 * @author [System Integration]
 * 
 */
public class OenMailStepPluginExporter extends BaseOenModelPluginExporter
{

   protected URI getPluginsUri() throws URISyntaxException
   {
      return new URI("urn:cerner:fsi:oen:plugin:step:mail");
   }

}
