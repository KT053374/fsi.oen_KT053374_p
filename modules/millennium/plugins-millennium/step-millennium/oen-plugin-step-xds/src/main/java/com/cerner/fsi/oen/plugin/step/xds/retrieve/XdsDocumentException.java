package com.cerner.fsi.oen.plugin.step.xds.retrieve;

import com.cerner.fsi.common.error.ErrorMnemonic;

public interface XdsDocumentException extends ErrorMnemonic, XdsDocumentEvent
{
   String getMessage();
}
