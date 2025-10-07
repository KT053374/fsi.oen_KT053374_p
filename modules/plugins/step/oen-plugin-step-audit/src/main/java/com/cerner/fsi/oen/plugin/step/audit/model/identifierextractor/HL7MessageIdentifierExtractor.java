/**
 * Created: Aug 12, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Aug 12, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.step.audit.model.identifierextractor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.message.model.AbstractMessage;
import com.cerner.fsi.message.model.AbstractSegment;
import com.cerner.fsi.message.model.Message;
import com.cerner.fsi.message.model.MessageException;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

/**
 * @author [System Integration]
 * 
 */
public class HL7MessageIdentifierExtractor implements MessageIdentifierExtractor
{
   private static final Logger log = LoggerFactory.getLogger(HL7MessageIdentifierExtractor.class);

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.libstep.logmessage.MessageIdentifierExtractor#extractIdentifier(java.lang.String)
    */
   public String extractIdentifier(MessagePayload<?> payload) throws MessageException, UnsupportedTypeConversionException 
   {
      Message message = (AbstractMessage) payload.getContent(Message.class);

      if (message != null)
      {
         // Get the msh segment
         AbstractSegment segment = (AbstractSegment) message.get(0);
         // MessageControlID is the 10th field
         return segment.getField(10).toString();
      }
      else
      {
         // Message is in raw hl7 form.
         String tempMessage = payload.getContent(String.class);

         if (tempMessage.length() > 3)
         {
            char delimiter = tempMessage.charAt(3);
            int pos1 = indexof(tempMessage, delimiter, 9);
            int pos2 = -1;
            if (pos1 != -1)
            {
               pos2 = indexof(tempMessage, delimiter, 10);

               if (pos2 != -1)
               {
                  return tempMessage.substring(pos1 + 1, pos2);
               }

               return tempMessage.substring(pos1 + 1);
            }
         }

         throw new MessageException(tempMessage);
      }
   }

   private int indexof(String source, char searchCharacter, int rep)
   {
      String tempString = source;
      int retPos = -1;
      int tempPos = 0;

      while (rep != 0)
      {
         tempPos = tempString.indexOf(searchCharacter);

         if (tempPos == -1)
         {
            return -1;
         }

         retPos = retPos + tempPos + 1;
         tempString = tempString.substring(tempPos + 1);
         rep--;
      }

      return retPos;
   }

}
