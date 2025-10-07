package com.cerner.fsi.oen.plugin.step.xds.transform;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextTemplate;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQuery;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQueryIdentifier;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQueryParam;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQueryParamName;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsRegistryQueryTransformer extends BaseXdsQueryTransformer<XDSRegistryQuery>
{
   public XdsRegistryQueryTransformer(XDSRegistryQuery query)
   {
      super(query);
   }

   @Override
   @SuppressWarnings("unchecked")
   protected void setQueryHeaders(MessageContextTemplate messageContextTemplate, XDSRegistryQuery query)
         throws XdsTransformException
   {
      XDSRegistryQueryIdentifier queryIdentifier = query.getQueryIdentifier();
      if (queryIdentifier == null)
      {
         throw new IllegalArgumentException(OenXdsStepI18n.get("oen.step.xdsquery.err.no_query_identifier", query));
      }

      final MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      messageHeaders.set(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_NAME, queryIdentifier.getName());
      messageHeaders.set(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_URN, queryIdentifier.getUrn());
      messageHeaders.set(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_RETURN_TYPE,
            query.isReferencesOnly() ? "ObjectRef" : "LeafClass");

      if (query.getQueryParams() == null)
      {
         messageHeaders.clearAll(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM);

         return;
      }

      // Header query parameters will be used if the query parameter was passed with a null value.
      Map<String, Object> headerQueryParameters = messageHeaders.getAll(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM);

      messageHeaders.clearAll(false, XdsQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM);

      for (Entry<XDSRegistryQueryParamName, Object> param : registryQueryParamsToMap(query.getQueryParams()).entrySet())
      {
         XDSRegistryQueryParamName key = param.getKey();
         Object value = param.getValue();

         String header = XdsQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM + key.getName();

         if (value == null)
         {
            Object headerValue = headerQueryParameters.get(header);
            if (headerValue == null)
            {
               throw new XdsTransformException(XdsTransformException.ERROR_MNEMONIC_QRY_INCMPLT_PARAMS, OenXdsStepI18n.get(
                     "oen.step.xds.err.required_query_header_undefined", header, queryIdentifier.getName()),
                     messageContextTemplate.getMessageContext(), valueObject);
            }
            else
            {
               boolean multiValue = headerValue instanceof Collection || headerValue.getClass().isArray();

               // If the query param support multiples, add a single value to the headers as an
               // array of size 1 to
               // preserve multi-value syntax in EBXML queries.
               if (key.isMultiple())
               {
                  if (multiValue)
                  {
                     messageHeaders.set(header, headerValue);
                  }
                  else
                  {
                     messageHeaders.set(header, new String[] { String.valueOf(headerValue) });
                  }
               }
               else
               {
                  if (multiValue)
                  {
                     throw new IllegalArgumentException();
                  }

                  messageHeaders.set(header, headerValue);
               }
            }
         }
         else
         {
            messageHeaders.set(header, value instanceof List ? ((List<String>) value).toArray(new String[0]) : value);
         }
      }
   }

   @Override
   protected List<FlowMessageContext> doSplits(MessageContextTemplate messageContextTemplate) throws XdsTransformException
   {
      MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      if (messageHeaders.isHeaderSet(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOME))
      {
         return super.doSplits(messageContextTemplate);
      }

      String[] homes = (String[]) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOMES);
      if (homes == null)
      {
         return super.doSplits(messageContextTemplate);
      }
      if (homes.length == 1)
      {
         messageHeaders.set(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOME, homes[0]);
         return super.doSplits(messageContextTemplate);
      }

      // DocumentEntry UUID params must be divided by home community if they exist.
      Map<String, List<String>> documentEntryUuidsByHome = sortEbxmlParamsByHome(
            XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_ENTRY_UUID, messageContextTemplate);

      return splitMessageContextsByHome(XDSRegistryQueryParamName.XDS_DOCUMENT_ENTRY_ENTRY_UUID, documentEntryUuidsByHome,
            messageContextTemplate);
   }

   private Map<String, List<String>> sortEbxmlParamsByHome(XDSRegistryQueryParamName paramName,
         MessageContextTemplate messageContextTemplate) throws XdsTransformException
   {
      MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      String[] params = (String[]) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM
            + paramName.getName());

      if (params == null)
      {
         return null;
      }

      String[] homes = (String[]) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOMES);
      assert homes != null;

      if (params.length != homes.length)
      {
         throw new XdsTransformException(XdsTransformException.ERROR_MNEMONIC_QRY_INVLD_PARAMS,
               messageContextTemplate.getMessageContext(), valueObject);
      }

      Map<String, List<String>> paramsByHome = new HashMap<String, List<String>>(homes.length);

      for (int i = 0; i < homes.length; i++)
      {
         List<String> sortedParams = paramsByHome.get(homes[i]);
         if (sortedParams == null)
         {
            sortedParams = new LinkedList<String>();
            paramsByHome.put(homes[i], sortedParams);
         }
         sortedParams.add(params[i]);
      }

      return paramsByHome;
   }

   private List<FlowMessageContext> splitMessageContextsByHome(XDSRegistryQueryParamName paramName,
         Map<String, List<String>> paramsByHome, MessageContextTemplate messageContextTemplate)
   {
      assert (paramName != null) == (paramsByHome != null);

      MessageHeaders messageHeaders = messageContextTemplate.getMessageHeaders();

      String[] homes = (String[]) messageHeaders.get(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOMES);
      assert homes != null;

      messageHeaders.clear(true, XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOMES);

      if (paramsByHome != null)
      {
         // Clear params that must be divided by home community.
         messageHeaders.clear(true, XdsQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM + paramName.getName());
      }

      List<FlowMessageContext> splitMessageContexts = new ArrayList<FlowMessageContext>(homes.length);

      // Place homes into a set to get all unique homes.
      Set<String> homeSet = new HashSet<String>(Arrays.asList(homes));

      for (String home : homeSet)
      {
         FlowMessageContext splitMessageContext = messageContextTemplate.split();

         splitMessageContext.getMessageHeaders().set(XdsQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOME, home);

         if (paramsByHome != null)
         {
            List<String> params = paramsByHome.get(home);

            splitMessageContext.getMessageHeaders().set(
                  XdsQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM + paramName.getName(),
                  params.toArray(new String[0]));
         }

         splitMessageContexts.add(splitMessageContext);
      }

      return splitMessageContexts;
   }

   @SuppressWarnings("unchecked")
   private Map<XDSRegistryQueryParamName, Object> registryQueryParamsToMap(Set<XDSRegistryQueryParam> queryParams)
   {
      Map<XDSRegistryQueryParamName, Object> paramMap = new HashMap<XDSRegistryQueryParamName, Object>();

      for (XDSRegistryQueryParam param : queryParams)
      {
         XDSRegistryQueryParamName key = param.getName();
         String value = param.getValue();

         if (value != null)
         {
            if (param.getName().isMultiple())
            {
               List<String> existingValues = (List<String>) paramMap.get(key);
               if (existingValues == null)
               {
                  existingValues = new LinkedList<String>();
                  paramMap.put(key, existingValues);
               }

               existingValues.add(value);
            }
            else
            {
               paramMap.put(key, value);
            }
         }
         else
         {
            paramMap.put(key, null);
         }
      }

      return paramMap;
   }
}
