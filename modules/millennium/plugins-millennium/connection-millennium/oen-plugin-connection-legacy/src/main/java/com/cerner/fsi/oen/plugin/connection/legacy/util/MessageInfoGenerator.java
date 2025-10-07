/**
 * Created: Dec 4, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date        	Engineer Feature Description
 * ----  ------------	-------- ------- -------------------------------------------------------------------
 * 0000  Dec 4, 2009	JS011247         Initial Creation
 * 
 */

package com.cerner.fsi.oen.plugin.connection.legacy.util;

import java.util.StringTokenizer;
import java.util.UUID;

import com.cerner.fsi.message.model.Delimiters;
import com.cerner.fsi.message.model.hl7.HL7Exception;
import com.cerner.fsi.message.model.hl7.HL7MessageParser;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;

/**
 * @author [System Integration]
 */
public class MessageInfoGenerator
{
   public static MessageInfo getMessageInfo(String message, String messageClass, UUID messageRefNum)
         throws IllegalArgumentException, UnsupportedTypeConversionException, HL7Exception
   {
      MessageInfo info = new MessageInfo();

      if ("HL7_V2".equals(messageClass))
      {
         info.messageClass = "HL7";
         String fieldSeparator = message.charAt(3) + "";
         // Segments must be delimited by "\r"/char 13 or new line character "\n"
         StringTokenizer st = new StringTokenizer(message, "\r");
         if (st.countTokens() == 0)
         {
            st = new StringTokenizer(message, "\n");
            if (st.countTokens() == 0)
            {
               throw new HL7Exception("Segments are not delimited using carage return character \\r or new line character");
            }
         }
         String mshSegment = st.nextToken();

         // Tokenize the segment for individual fields using fieldSeparator.
         String fields[] = HL7MessageParser.getListofTokens(mshSegment, fieldSeparator);

         // This is first segment so get the trigger type. Array should have at least length of 9 to populate
         // Message and trigger type.
         if (fields.length < 9)
         {
            throw new HL7Exception("Trigger and Event information not found in MSH segment  INPUT : \n\n" + message);
         }

         // Get the field separator, component separator, subcomponent separator, repeating character and escape character.
         char[] delimiterArray = fields[1].toCharArray();
         Delimiters delimiter = new Delimiters(fieldSeparator + "", delimiterArray[0] + "", delimiterArray[3] + "",
               delimiterArray[1] + "", delimiterArray[2] + "");

         // Get the position of first component delimiter
         int pos = fields[8].indexOf(delimiter.getComponentSeparator());
         info.messageType = fields[8].substring(0, pos);
         info.messageSubType = fields[8].substring(pos + 1);
      }
      else
      {
         info.messageClass = messageClass;
      }

      info.messageRefNum = messageRefNum.toString();

      return info;
   }
}
