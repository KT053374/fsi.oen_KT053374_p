/**
 * Created: Aug 12, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date           Engineer Feature Description
 * ----  ------------   -------- ------- -------------------------------------------------------------------
 * 0000  Aug 11, 2009   JS011247         Initial Creation
 * 
 */
package com.cerner.fsi.oen.plugin.step.audit.model.identifierextractor;

import com.cerner.fsi.message.model.MessageException;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

public interface MessageIdentifierExtractor
{
   public String extractIdentifier(MessagePayload<?> payload) throws MessageException, UnsupportedTypeConversionException;
}
