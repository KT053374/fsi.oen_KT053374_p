package com.cerner.fsi.oen.plugin.connection.legacy;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

/**
 * Created: Nov 20, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Nov 20, 2009	JS011247         Initial Creation
 * 
 */

/**
 * @author [System Integration]
 */
public class LegacyComConnectionURIAssembler extends ConnectionURIAssembler<LegacyComConnectionAdapterDescriptor>
{
   private static final String scheme = "legacycom";

   public LegacyComConnectionURIAssembler(LegacyComConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      return new URI(scheme + ":" + descriptor.getListenerAlias());
   }
}
