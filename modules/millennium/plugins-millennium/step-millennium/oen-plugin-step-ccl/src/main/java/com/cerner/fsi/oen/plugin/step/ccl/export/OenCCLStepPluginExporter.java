/**
 * 
 */
package com.cerner.fsi.oen.plugin.step.ccl.export;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.plugin.BaseOenModelPluginExporter;

/**
 * @author JS011247
 *
 */
public class OenCCLStepPluginExporter extends BaseOenModelPluginExporter 
{	
	protected URI getPluginsUri() throws URISyntaxException 
	{
		return new URI("urn:cerner:fsi:oen:cclstep");
	}

}
