package com.cerner.fsi.oen.connection.comservice;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.connection.comservice.ComServiceListenerRegistry.ComServiceListener;
import com.cerner.fsi.oen.connection.comservice.i18n.OenComServiceI18n;

/**
 * The {@code ComServiceContext} provides the request and reply context to a com server, supporting
 * a com service based com channel.
 * 
 * @author [System Integration]
 */
public class ComServiceContext
{
   
   /**
    * The supported Java OEN COM service statuses.
    * 
    * @author [System Integration]
    */
   public enum ComServiceStatus
   {
      /** The transaction was a success. */
      SUCCESS,
      /** The transaction resulted in a mix of success and failure. */
      PARTIAL,
      /** The transaction was a failure. */
      FAILURE;
   }
   
   private static final Logger log = LoggerFactory.getLogger(ComServiceContext.class);

   private final ComServiceListenerIdentifier comServiceIdentifier;
   private final ComServiceListener serviceListener;
   private Runnable receiveCallback;
   private final RequestContext requestContext;
   private ReplyContext replyContext;

   public ComServiceContext(ComServiceListenerIdentifier comServiceIdentifier, ComServiceListener serviceListener,
         RequestContext requestContext)
   {
      this.comServiceIdentifier = comServiceIdentifier;
      this.requestContext = requestContext;
      this.serviceListener = serviceListener;
   }

   public ComServiceListenerIdentifier getComServiceIdentifier()
   {
      return comServiceIdentifier;
   }

   public ComServiceListener getServiceListener()
   {
      return serviceListener;
   }

   public RequestContext getRequestContext()
   {
      return requestContext;
   }

   public ReplyContext getReplyContext()
   {
      return replyContext;
   }

   public void setReplyContext(ReplyContext replyContext)
   {
      this.replyContext = replyContext;
   }

   public Runnable getReceiveCallback()
   {
      return receiveCallback;
   }

   public void setReceiveCallback(Runnable receiveCallback)
   {
      this.receiveCallback = receiveCallback;
   }

   /**
    * The core set of elements used for the request and reply, for the {@code OenComService}.
    * 
    * @author [System Integration]
    */
   public static class ComServiceMessageContext
   {
      private String messageId;
      private final ComServiceListenerIdentifier comServiceIdentifier;
      private String subTypeDetail;
      private Map<String, Object> messageHeaders;
      private String payloadEncoding;
      private final byte[] payload;

      /**
       * Default constructor
       */
      public ComServiceMessageContext(byte[] payload)
      {
         super();
         this.payload = payload;
         comServiceIdentifier = new ComServiceListenerIdentifier();
      }

      /**
       * Get the unique message identifier assigned to the message.
       * 
       * @return The unique message identifier assigned to the message.
       */
      public String getMessageId()
      {
         return messageId;
      }

      /**
       * Set the unique message identifier assigned to the message.
       * 
       * @param messageId
       *           The unique message identifier assigned to the message.
       */
      public void setMessageId(String messageId)
      {
         this.messageId = messageId;
      }

      /**
       * Get the {@code ComServiceListenerIdentifier} that contains the service class, type, and sub
       * type, that identifies the transaction class, for the resolved COM channel.
       * 
       * @return The {@code ComServiceListenerIdentifier} that contains the service class, type, and
       *         sub type, that identifies the transaction class, for the resolved COM channel.
       */
      public ComServiceListenerIdentifier getComServiceIdentifier()
      {
         return comServiceIdentifier;
      }

      /**
       * Get the service sub-type details describes additional details of the transaction sub-type,
       * for the resolved COM channel.
       * 
       * @return The service sub-type details describes additional details of the transaction
       *         sub-type, for the resolved COM channel.
       */
      public String getSubTypeDetail()
      {
         return subTypeDetail;
      }

      /**
       * Set the service sub-type details describes additional details of the transaction sub-type,
       * for the resolved COM channel.
       * 
       * @param subTypeDetail
       *           The service sub-type details describes additional details of the transaction
       *           sub-type, for the resolved COM channel.
       */
      public void setSubTypeDetail(String subTypeDetail)
      {
         this.subTypeDetail = subTypeDetail;
      }

      /**
       * Add a message header name value pair, where the value can be a {@code String}, {@code
       * Integer}, or {@code Double}.
       * 
       * @param name
       *           The {@code String} name.
       * @param newValue
       *           The {@code Object} value.
       */
      @SuppressWarnings("unchecked")
      public void addMessageHeader(String name, Object newValue)
      {
         //The name must be valued.
         if (StringUtils.isNotBlank(name))
         {
            if (messageHeaders == null)
            {
               messageHeaders = new HashMap<String, Object>();
            }

            //If the name already exists, then the value will need to be added to a list.
            if (messageHeaders.containsKey(name))
            {
               //This can be a single value or a list.
               Object curentValues = messageHeaders.get(name);

               if (curentValues instanceof List<?>)
               {
                  if (newValue == null)
                  {
                     ((List) curentValues).add(newValue);
                  }
                  else
                  {
                     Class clazz = null;

                     for (Object value : ((List<Object>) curentValues))
                     {
                        if (value != null)
                        {
                           clazz = value.getClass();
                           break;
                        }
                     }

                     if (clazz == null || clazz == newValue.getClass())
                     {
                        ((List) curentValues).add(newValue);
                     }
                     else
                     {
                        //If the value is a number, format the value so commas are not logged.
                        if (newValue instanceof Long)
                        {
                           log.error(OenComServiceI18n.get("oen.comservice.err.message_header_unsupported", name, String.format(
                                 "%d", newValue), clazz.getSimpleName()));
                        }
                        else if (newValue instanceof Double)
                        {
                           log.error(OenComServiceI18n.get("oen.comservice.err.message_header_unsupported", name, String.format(
                                 "%.2f", newValue), clazz.getSimpleName()));
                        }
                        else
                        {
                           log.error(OenComServiceI18n.get("oen.comservice.err.message_header_unsupported", name, newValue,
                                 clazz.getSimpleName()));
                        }
                     }
                  }
               }
               else
               {
                  //Get the single value
                  Object curentValue = curentValues;

                  //Create a new list, and make sure to maintain order.
                  List<Object> newCurrentValues = new ArrayList<Object>();
                  newCurrentValues.add(curentValue);
                  newCurrentValues.add(newValue);

                  messageHeaders.put(name, newCurrentValues);
               }
            }
            else
            {
               messageHeaders.put(name, newValue);
            }
         }
      }

      /**
       * Get the optional message headers.
       * 
       * @return A non <tt>null</tt> {@code Map} of message headers.
       */
      public Map<String, Object> getMessageHeaders()
      {
         if (messageHeaders == null)
         {
            return Collections.emptyMap();
         }
         else
         {
            return messageHeaders;
         }
      }

      /**
       * Get the string that represents the encoding of the payload.
       * 
       * @return The string that represents the encoding of the payload.
       */
      public String getPayloadEncoding()
      {
         return payloadEncoding;
      }

      /**
       * Set the string that represents the encoding of the payload.
       * 
       * @param payloadEncoding
       *           The string that represents the encoding of the payload.
       */
      public void setPayloadEncoding(String payloadEncoding)
      {
         this.payloadEncoding = payloadEncoding;
      }

      /**
       * Get the {@code byte} array representation of the request payload.
       * 
       * @return The {@code byte} array representation of the request payload.
       */
      public byte[] getPayload()
      {
         return payload;
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((comServiceIdentifier == null) ? 0 : comServiceIdentifier.hashCode());
         result = prime * result + ((messageId == null) ? 0 : messageId.hashCode());
         result = prime * result + Arrays.hashCode(payload);
         result = prime * result + ((payloadEncoding == null) ? 0 : payloadEncoding.hashCode());
         result = prime * result + ((subTypeDetail == null) ? 0 : subTypeDetail.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
            return true;
         if (obj == null)
            return false;
         if (getClass() != obj.getClass())
            return false;
         ComServiceMessageContext other = (ComServiceMessageContext) obj;
         if (comServiceIdentifier == null)
         {
            if (other.comServiceIdentifier != null)
               return false;
         }
         else if (!comServiceIdentifier.equals(other.comServiceIdentifier))
            return false;
         if (messageId == null)
         {
            if (other.messageId != null)
               return false;
         }
         else if (!messageId.equals(other.messageId))
            return false;
         if (!Arrays.equals(payload, other.payload))
            return false;
         if (payloadEncoding == null)
         {
            if (other.payloadEncoding != null)
               return false;
         }
         else if (!payloadEncoding.equals(other.payloadEncoding))
            return false;
         if (subTypeDetail == null)
         {
            if (other.subTypeDetail != null)
               return false;
         }
         else if (!subTypeDetail.equals(other.subTypeDetail))
            return false;
         return true;
      }

      @Override
      public String toString()
      {
         return "ComServiceMessageContext [comServiceIdentifier=" + comServiceIdentifier + ", messageId=" + messageId
               + ", payload=" + Arrays.toString(payload) + ", payloadEncoding=" + payloadEncoding + ", subTypeDetail="
               + subTypeDetail + "]";
      }

   }

   /**
    * The additional elements used for the request, for the {@code OenComService}.
    * 
    * @author [System Integration]
    */
   public static class RequestContext extends ComServiceMessageContext
   {
      private String contributorAlias;

      /**
       * Default constructor
       */
      public RequestContext(byte[] payload)
      {
         super(payload);
      }

      /**
       * Get the contributor alias is the contributor alias for interface that the message is
       * originating from.
       * 
       * @return The contributor alias is the contributor alias for interface that the message is
       *         originating from.
       */
      public String getContributorAlias()
      {
         return contributorAlias;
      }

      /**
       * Set the contributor alias is the contributor alias for interface that the message is
       * originating from.
       * 
       * @param contributorAlias
       *           The contributor alias is the contributor alias for interface that the message is
       *           originating from.
       */
      public void setContributorAlias(String contributorAlias)
      {
         this.contributorAlias = contributorAlias;
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = super.hashCode();
         result = prime * result + ((contributorAlias == null) ? 0 : contributorAlias.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
            return true;
         if (!super.equals(obj))
            return false;
         if (getClass() != obj.getClass())
            return false;
         RequestContext other = (RequestContext) obj;
         if (contributorAlias == null)
         {
            if (other.contributorAlias != null)
               return false;
         }
         else if (!contributorAlias.equals(other.contributorAlias))
            return false;
         return true;
      }

      @Override
      public String toString()
      {
         return "RequestContext [contributorAlias=" + contributorAlias + ", toString()=" + super.toString() + "]";
      }

   }

   /**
    * The additional elements used for the reply, for the {@code OenComService}.
    * 
    * @author [System Integration]
    */
   public static class ReplyContext extends ComServiceMessageContext
   {
      private ComServiceStatus status;
      private List<SubStatus> subStatuses;

      /**
       * Default constructor
       */
      public ReplyContext(byte[] payload)
      {
         super(payload);

         //Default to success.
         status = ComServiceStatus.SUCCESS;
      }

      /**
       * Get the overall status of the reply.
       * 
       * @return The overall status of the reply.
       */
      public ComServiceStatus getStatus()
      {
         return status;
      }

      /**
       * Set the overall status of the reply.
       * 
       * @param status
       *           The overall status of the reply.
       */
      public void setStatus(ComServiceStatus status)
      {
         this.status = status;
      }

      /**
       * Get the <tt>optional</tt> list of {@code SubStatus} results, that provides additional
       * context to the overall status of the transaction.
       * 
       * @return A {@code List} containing the <tt>optional</tt> list of {@code SubStatus} results,
       *         that provides additional context to the overall status of the transaction.
       */
      public List<SubStatus> getSubStatuses()
      {
         if (subStatuses == null)
         {
            return Collections.emptyList();
         }
         else
         {
            return subStatuses;
         }
      }

      /**
       * Add a {@code SubStatus} result, that provides additional context to the overall status of
       * the transaction.
       * 
       * @param subStatus
       *           A {@code SubStatus} result, that provides additional context to the overall
       *           status of the transaction.
       */
      public void addSubStatus(SubStatus subStatus)
      {
         if (subStatus != null && StringUtils.isNotBlank(subStatus.getSubStatusText()))
         {
            if (subStatuses == null)
            {
               subStatuses = new ArrayList<SubStatus>();
            }

            subStatuses.add(subStatus);
         }
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = super.hashCode();
         result = prime * result + ((status == null) ? 0 : status.hashCode());
         result = prime * result + ((subStatuses == null) ? 0 : subStatuses.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
            return true;
         if (!super.equals(obj))
            return false;
         if (getClass() != obj.getClass())
            return false;
         ReplyContext other = (ReplyContext) obj;
         if (status == null)
         {
            if (other.status != null)
               return false;
         }
         else if (!status.equals(other.status))
            return false;
         if (subStatuses == null)
         {
            if (other.subStatuses != null)
               return false;
         }
         else if (!subStatuses.equals(other.subStatuses))
            return false;
         return true;
      }

      @Override
      public String toString()
      {
         return "ReplyContext [status=" + status + ", subStatuses=" + subStatuses + "]";
      }

   }

}
