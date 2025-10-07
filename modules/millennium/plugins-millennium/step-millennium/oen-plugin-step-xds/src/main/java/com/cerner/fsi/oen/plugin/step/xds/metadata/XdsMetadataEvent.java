package com.cerner.fsi.oen.plugin.step.xds.metadata;

import com.cerner.fsi.oen.model.event.MessageLevelEvent;
import com.cerner.fsi.xds.common.metadata.retrieved.XDSRetrievedDocumentEntry;

public interface XdsMetadataEvent extends MessageLevelEvent
{
   XDSRetrievedDocumentEntry getRetrievedDocumentEntry();
}
