/**
 * 
 */
package com.cerner.fsi.oen.queue.plugin.export;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

/**
 * @author SS6485
 */
public class OenQueuePluginExporter extends BaseOenModelPluginExporter
{
   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.plugin.BaseOenPluginExporter#getPluginsUri()
    */
   @Override
   protected URI getPluginsUri() throws URISyntaxException
   {
      return new URI("urn:cerner:fsi:oen:queue");
   }

}
