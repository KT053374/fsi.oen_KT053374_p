package com.cerner.fsi.oen.millennium.ejs.service;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.connection.comservice.ComServiceListenerIdentifier;
import com.cerner.fsi.oen.connection.comservice.SubStatus;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ComServiceStatus;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.ReplyContext;
import com.cerner.fsi.oen.connection.comservice.ComServiceContext.RequestContext;
import com.cerner.fsi.oen.millennium.ejs.service.i18n.OenComServiceEjsI18n;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;

/**
 * The {@code OenComServiceMapper} can be used to map any request\reply message, that meets the
 * defined {@code I_OenComService} contract.
 * 
 * @author [System Integration]
 */
public class OenComServiceMapper
{
   private static final Logger log = LoggerFactory.getLogger(OenComServiceMapper.class);

   /**
    * Map the request to a {@code RequestContext} instance object.
    * 
    * @param requestInstance
    *           The request to map.
    * @return A non <tt>null</tt> {@code RequestContext}.
    */
   @SuppressWarnings("unchecked")
   public RequestContext mapRequest(final Instance requestInstance)
   {
      RequestContext requestContext = new RequestContext(requestInstance.getAsIs(I_OenComService.Request.PAYLOAD));

      requestContext.setMessageId(requestInstance.getString(I_OenComService.Request.MESSAGE_ID));
      requestContext.setContributorAlias(requestInstance.getString(I_OenComService.Request.CONTRIBUTOR_ALIAS));

      String serviceClass = StringUtils.trimToNull(requestInstance.getString(I_OenComService.Request.CLASS));
      String serviceType = StringUtils.trimToNull(requestInstance.getString(I_OenComService.Request.TYPE));
      String serviceSubType = StringUtils.trimToNull(requestInstance.getString(I_OenComService.Request.SUBTYPE));

      ComServiceListenerIdentifier comServiceListenerIdentifier = requestContext.getComServiceIdentifier();
      comServiceListenerIdentifier.setServiceClass(serviceClass);
      comServiceListenerIdentifier.setServiceType(serviceType);
      comServiceListenerIdentifier.setServiceSubType(serviceSubType);

      requestContext.setSubTypeDetail(requestInstance.getString(I_OenComService.Request.SUBTYPE_DETAIL));

      Sequence stringListSeq = requestInstance.getList(I_OenComService.Request.STRING_LIST);

      if (stringListSeq.size() > 0)
      {
         for (Iterator<Instance> stringListIter = stringListSeq.iterator(); stringListIter.hasNext();)
         {
            Instance stringListInst = stringListIter.next();
            String name = stringListInst.getString(I_OenComService.Request.STRING_LIST_.NAME);
            String value = stringListInst.getString(I_OenComService.Request.STRING_LIST_.VALUE);
            requestContext.addMessageHeader(name, value);
         }
      }

      Sequence longListSeq = requestInstance.getList(I_OenComService.Request.LONG_LIST);

      if (longListSeq.size() > 0)
      {
         for (Iterator<Instance> longListIter = longListSeq.iterator(); longListIter.hasNext();)
         {
            Instance longListInst = longListIter.next();
            String name = longListInst.getString(I_OenComService.Request.LONG_LIST_.NAME);
            long value = longListInst.getLong(I_OenComService.Request.LONG_LIST_.VALUE);
            requestContext.addMessageHeader(name, value);
         }
      }

      Sequence doubleListSeq = requestInstance.getList(I_OenComService.Request.DOUBLE_LIST);

      if (doubleListSeq.size() > 0)
      {
         for (Iterator<Instance> doubleListIter = doubleListSeq.iterator(); doubleListIter.hasNext();)
         {
            Instance doubleListInst = doubleListIter.next();
            String name = doubleListInst.getString(I_OenComService.Request.DOUBLE_LIST_.NAME);
            double value = doubleListInst.getDouble(I_OenComService.Request.DOUBLE_LIST_.VALUE);
            requestContext.addMessageHeader(name, value);
         }
      }

      requestContext.setPayloadEncoding(requestInstance.getString(I_OenComService.Request.PAYLOAD_ENCODING));

      return requestContext;
   }

   /**
    * Map a {@code ReplyContext} to the reply {@code Instance}. If the {@code ReplyContext} is null,
    * a failure and failure message will be added to the reply.
    * 
    * @param replyInstance
    *           The reply {@code Instance} to map.
    * @param replyContext
    *           The {@code ReplyContext} used to map the reply.
    */
   public void mapReply(final Instance replyInstance, final ReplyContext replyContext)
   {
      if (replyContext != null)
      {
         setString(replyInstance, I_OenComService.Reply.STATUS, replyContext.getStatus().toString());

         Sequence subStatusesSeq = replyInstance.getList(I_OenComService.Reply.SUB_STATUSES);

         for (SubStatus subStatus : replyContext.getSubStatuses())
         {
            Instance subStatusInst = subStatusesSeq.add();

            //TODO: Determine sub status code.
            //setString(subStatusInst, I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_CODE, subStatus.getSubStatusCode().toString());
            setString(subStatusInst, I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT, subStatus.getSubStatusText());
         }

         setString(replyInstance, I_OenComService.Reply.MESSAGE_ID, replyContext.getMessageId());

         ComServiceListenerIdentifier comServiceListenerIdentifier = replyContext.getComServiceIdentifier();
         setString(replyInstance, I_OenComService.Reply.CLASS, comServiceListenerIdentifier.getServiceClass());
         setString(replyInstance, I_OenComService.Reply.TYPE, comServiceListenerIdentifier.getServiceType());
         setString(replyInstance, I_OenComService.Reply.SUBTYPE, comServiceListenerIdentifier.getServiceSubType());

         setString(replyInstance, I_OenComService.Reply.SUBTYPE_DETAIL, replyContext.getSubTypeDetail());

         Sequence stringListSeq = replyInstance.getList(I_OenComService.Reply.STRING_LIST);
         Sequence longListSeq = replyInstance.getList(I_OenComService.Reply.LONG_LIST);
         Sequence doubleListSeq = replyInstance.getList(I_OenComService.Reply.DOUBLE_LIST);

         for (Map.Entry<String, Object> entry : replyContext.getMessageHeaders().entrySet())
         {
            if (entry.getValue() == null)
            {
               Instance stringListInst = stringListSeq.add();
               setString(stringListInst, I_OenComService.Reply.STRING_LIST_.NAME, entry.getKey());
            }
            else if (entry.getValue() instanceof String)
            {
               Instance stringListInst = stringListSeq.add();
               setString(stringListInst, I_OenComService.Reply.STRING_LIST_.NAME, entry.getKey());
               setString(stringListInst, I_OenComService.Reply.STRING_LIST_.VALUE, (String) entry.getValue());
            }
            else if (entry.getValue() instanceof Double)
            {
               Instance doubleListInst = doubleListSeq.add();
               setString(doubleListInst, I_OenComService.Reply.DOUBLE_LIST_.NAME, entry.getKey());
               doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, (Double) entry.getValue());
            }
            else if (entry.getValue() instanceof Number)
            {
               Instance longListInst = longListSeq.add();
               setString(longListInst, I_OenComService.Reply.LONG_LIST_.NAME, entry.getKey());

               if (entry.getValue() instanceof Integer)
               {
                  longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, (Integer) entry.getValue());
               }
               else if (entry.getValue() instanceof Long)
               {
                  longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, (Long) entry.getValue());
               }
            }
            else if (entry.getValue() instanceof Collection<?>)
            {
               for (Object value : (Collection<?>) entry.getValue())
               {
                  if (value instanceof String)
                  {
                     Instance stringListInst = stringListSeq.add();
                     setString(stringListInst, I_OenComService.Reply.STRING_LIST_.NAME, entry.getKey());
                     setString(stringListInst, I_OenComService.Reply.STRING_LIST_.VALUE, (String) value);
                  }
                  else if (value instanceof Double)
                  {
                     Instance doubleListInst = doubleListSeq.add();
                     setString(doubleListInst, I_OenComService.Reply.DOUBLE_LIST_.NAME, entry.getKey());
                     doubleListInst.setDouble(I_OenComService.Reply.DOUBLE_LIST_.VALUE, (Double) value);
                  }
                  else if (value instanceof Number)
                  {
                     Instance longListInst = longListSeq.add();
                     setString(longListInst, I_OenComService.Reply.LONG_LIST_.NAME, entry.getKey());

                     if (value instanceof Integer)
                     {
                        longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, (Integer) value);
                     }
                     else if (value instanceof Long)
                     {
                        longListInst.setLong(I_OenComService.Reply.LONG_LIST_.VALUE, (Long) value);
                     }
                  }
               }
            }
         }

         setString(replyInstance, I_OenComService.Reply.PAYLOAD_ENCODING, replyContext.getPayloadEncoding());

         if (replyContext.getPayload() != null)
         {
            replyInstance.setAsIs(I_OenComService.Reply.PAYLOAD, replyContext.getPayload());
         }
      }
      else
      {
         setString(replyInstance, I_OenComService.Reply.STATUS, ComServiceStatus.FAILURE.toString());

         Sequence subStatusesSeq = replyInstance.getList(I_OenComService.Reply.SUB_STATUSES);

         Instance subStatusInst = subStatusesSeq.add();

         String errorMessage = OenComServiceEjsI18n.get("oen.comservice1.ejs.err.general_failure");

         log.error(errorMessage);

         //TODO: Determine sub status code.
         setString(subStatusInst, I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT, errorMessage);
      }
   }
   
   public void mapErrorReply(Instance replyInstance, RequestContext requestContext, String errorMessage)
   {
      replyInstance.setString(I_OenComService.Reply.STATUS, ComServiceStatus.FAILURE.toString());
      replyInstance.setString(I_OenComService.Reply.MESSAGE_ID, requestContext.getMessageId());

      Sequence subStatusesSeq = replyInstance.getList(I_OenComService.Reply.SUB_STATUSES);
      Instance subStatusInst = subStatusesSeq.add();

      subStatusInst.setString(I_OenComService.Reply.SUB_STATUSES_.SUB_STATUS_TEXT, errorMessage);
   }

   /*
    * Set a non blank <code>String</code> on an <code>Instance</code> index. A non blank
    * <code>String</code> is considered not <code>null</code>, empty, or consisting of only
    * whitespace.
    * 
    * @param inst
    *           The <code>Instance</code>.
    * @param index
    *           The index where to set the non blank <code>String</code>.
    * @param value
    *           The <code>String</code> value that will be validated as non blank, before setting on
    *           the <code>Instance</code> index.
    */
   private void setString(Instance inst, int index, String value)
   {
      if (StringUtils.isNotBlank(value))
      {
         inst.setString(index, value);
      }
   }

}
