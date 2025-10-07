package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.xds.common.retrievedoc.XDSDocument;

public interface XdsDocumentEvent extends OpenEngineEvent
{
   XDSDocument getDocument();

   String getContentType();
}
