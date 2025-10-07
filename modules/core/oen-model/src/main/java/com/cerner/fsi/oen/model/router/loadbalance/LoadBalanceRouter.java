package com.cerner.fsi.oen.model.router.loadbalance;

import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.message.model.hl7.HL7Exception;
import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.MessageNotSentException;
import com.cerner.fsi.oen.model.message.SendException;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.router.BaseRouter;
import com.cerner.fsi.oen.model.router.Route;
import com.cerner.fsi.oen.model.router.RouteException;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.router.loadbalance.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.router.loadbalance.description")
public class LoadBalanceRouter extends BaseRouter<LoadBalanceRouterProperties> implements LoadBalanceRouterDescriptor
{
   private static final Logger log = LoggerFactory.getLogger(LoadBalanceRouter.class);

   public LoadBalanceRouter()
   {
   }

   public LoadBalanceRouter(ComChannel comChannel)
   {
      super(comChannel);
   }

   @Override
   protected LoadBalanceRouterProperties initRouterProperties()
   {
      return new LoadBalanceRouterProperties();
   }

   @Override
   protected void doActivate(LoadBalanceRouterProperties activeRouterProperties)
   {
   }

   @Override
   protected void doInactivate()
   {
   }

   @Override
   protected void doRoute(MessageHeaders messageHeaders, MessagePayload<?> messagePayload, List<Route> routes)
         throws RouteException, SendException, MessageNotSentException, InterruptedException
   {
      final String segmentName = getSegmentName();
      final int fieldNumber = getFieldNumber();
      final int fieldComponent = getFieldComponent();
      final int fieldSubcomponent = getFieldSubcomponent();

      int idx = 0;
      try
      {
         idx = getHashValueOfField(messagePayload.getContent(String.class), segmentName, fieldNumber, fieldComponent,
               fieldSubcomponent);
      }
      catch (UnsupportedTypeConversionException e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCommonI18n.get("oen.router.loadbalance.error_calculating_hash"));
         }
      }
      catch (HL7Exception e)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCommonI18n.get("oen.router.loadbalance.error_calculating_hash"));
         }
      }

      if (idx < 0)
      {
         idx = idx * -1;
      }

      Iterator<Route> itr = routes.iterator();
      int routeCount = routes.size();
      Route route;

      int mod = idx % routeCount;

      while (itr.hasNext() && mod != -1)
      {
         route = itr.next();
         if (mod == 0)
         {
            route.sendMessage();
            return;
         }
         mod--;
      }
   }

   /**
    * Method to obtain specific field from the message and calculate hash value of that field.
    * 
    * @param message
    *           a Object that could be String of AbstractMessage based on the payload of the message context.
    * @param segmentName
    *           a String that defines segment name of the message.
    * @param fieldNumber
    *           a int that defines with field of the segment is to be extracted.
    * @param fieldComponent
    *           a int that defines which subcomponent of field extracted from the segment of the message is to utilize.
    * @return int calculatd hash value of the field
    * @throws HL7Exception
    */
   private int getHashValueOfField(Object message, String segmentName, int fieldNumber, int fieldComponent, int fieldSubComponent)
         throws HL7Exception
   {
      String value = "";

      if (segmentName.length() > 0)
      {
         value = parseField((String) message, segmentName, fieldNumber, fieldComponent, fieldSubComponent);
      }
      return calculateHash(value);
   }

   /**
    * Method to parse the field of the given String message.
    * 
    * @param message
    *           a String that represent HL7 message
    * @param segmentName
    *           a String that indicates segment name of the message.
    * @param fieldNumber
    *           a int that indicates what field of the segment to use to calculate hash.
    * @param fieldComponent
    *           a int that indicates what component of field to be utilized to calculate hash.
    * @return String parsed string based on segmentName, fieldNumber and component number or empty string if field or component
    *         within field does not exists.
    */
   private String parseField(String message, String segmentName, int fieldNumber, int fieldComponent, int fieldSubComponent)
   {
      StringTokenizer st = new StringTokenizer(message, "\r");
      String fieldDelimiter = "|";
      String componentDelimiter = "^";
      String subComponentDelimiter = "&";

      while (st.hasMoreTokens())
      {
         String segment = st.nextToken();

         if (segment.startsWith("MSH"))
         {
            fieldDelimiter = segment.substring(3, 4);
            componentDelimiter = segment.substring(4, 5);
            subComponentDelimiter = segment.substring(5, 6);
         }

         if (segment.startsWith(segmentName))
         {
            String field = getSubstring(segment, fieldNumber, fieldDelimiter, false);

            if (field.length() == 0)
            {
               break;
            }

            field = getSubstring(field, fieldComponent, componentDelimiter, true);

            if (field.length() == 0)
            {
               break;
            }

            return getSubstring(field, fieldSubComponent, subComponentDelimiter, true);
         }
      }
      return "";
   }

   /**
    * Method to get substring at a given positions for specific component and subcomponent of field.
    * 
    * @param source
    *           a String that needs to be parsed and field/component to be determined.
    * @param positionCount
    *           a int that indicates position of the field/component.
    * @param delimiter
    *           a String that indicates what delimiter is to use for search.
    * @return a String that has start and end positions within a source string that identifies field/component
    */
   private String getSubstring(String source, int positionCount, String delimiter, boolean subComponentFlag)
   {
      int endIndex = 0;
      int position;
      String tempStr = new String(source);

      // This special logic is for subcomponent because segment starts with segment name so first field is neglected
      // (PID|xyz|..||| if you ask for 1st field xyz should be returned) however fields don't start with field name and hence
      // first component of field is not neglected (ABC^DEF^GHI if you ask for 1st component ABC should be returned).
      if (subComponentFlag && positionCount == 1)
      {
         position = tempStr.indexOf(delimiter);

         if (position != -1)
         {
            return tempStr.substring(0, position);
         }

         return source;
      }

      // fields start with '|' after removing segment name. So to use same logic add delimiter to subcomponent of fields.
      if (subComponentFlag)
      {
         tempStr = delimiter + tempStr;
      }

      for (int i = 0; i < positionCount; i++)
      {
         if (i == (positionCount - 1))
         {
            position = tempStr.indexOf(delimiter);
            if (position != -1)
            {
               endIndex = tempStr.indexOf(delimiter, position + 1);

               if (endIndex == -1)
               {
                  endIndex = tempStr.length();
               }

               return tempStr.substring(position + 1, endIndex);
            }

            break;
         }

         position = tempStr.indexOf(delimiter);

         if (position != -1)
         {
            tempStr = tempStr.substring(position + 1);
         }
         else
         {
            break;
         }

      }
      return source;
   }

   /**
    * Method to calculate the hash of the string. It simply converts string into char array. Adds the int value of a character to
    * previous character and right shift value once.
    * 
    * @param value
    *           a string whose hash needs to be calculated
    * @return int
    */
   private int calculateHash(String value)
   {
      int idx = 0;
      value = value.trim();
      char[] valCharArray = value.toCharArray();
      for (int i = 0; i < valCharArray.length; i++)
      {
         idx += valCharArray[i];
         idx <<= 1;
      }
      return idx;
   }

   @Override
   public String getSegmentName()
   {
      return getDescriptor().getSegmentName();
   }

   @Override
   public int getFieldNumber()
   {
      return getDescriptor().getFieldNumber();
   }

   @Override
   public int getFieldComponent()
   {
      return getDescriptor().getFieldComponent();
   }

   @Override
   public int getFieldSubcomponent()
   {
      return getDescriptor().getFieldSubcomponent();
   }

   @Override
   protected LoadBalanceRouterProperties getDescriptor()
   {
      return (LoadBalanceRouterProperties) super.getDescriptor();
   }

}
