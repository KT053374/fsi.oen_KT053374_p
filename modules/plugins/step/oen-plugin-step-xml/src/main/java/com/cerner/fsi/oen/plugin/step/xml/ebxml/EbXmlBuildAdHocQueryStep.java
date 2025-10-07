package com.cerner.fsi.oen.plugin.step.xml.ebxml;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.namespace.QName;

import oasis.names.tc.ebxml_regrep.xsd.query._3.AdhocQueryRequest;
import oasis.names.tc.ebxml_regrep.xsd.query._3.ResponseOptionType;
import oasis.names.tc.ebxml_regrep.xsd.rim._3.AdhocQueryType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineEvent;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.step.xml.i18n.OenXmlStepI18n;
import com.cerner.fsi.oen.xml.bind.JaxbContextCache;
import com.cerner.fsi.oen.xml.message.payload.XmlMessagePayloadBuilder;
import com.cerner.fsi.oen.external.schema.common.util.RimSchemaUtils;

@HandledEventTypes(ProcessLevelEvent.class)
@TypeDisplay(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.buildebxmlquery.display")
@TypeDescription(i18nClass = OenXmlStepI18n.class, i18nKey = "oen.step.buildebxmlquery.description")
public class EbXmlBuildAdHocQueryStep extends BaseStep implements EbXmlMessageHeaderConstants
{
   private static final Logger log = LoggerFactory.getLogger(EbXmlBuildAdHocQueryStep.class);

   public static final String DEFAULT_RETURN_TYPE = "LeafClass";

   public static final QName QNAME_ADHOC_QUERY_REQUEST = new QName("urn:oasis:names:tc:ebxml-regrep:xsd:query:3.0",
         "AdhocQueryRequest");

   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      buildEbXmlQuery(event, event.getMessageContext());
   }

   private void buildEbXmlQuery(OpenEngineEvent event, FlowMessageContext messageContext) throws GeneralProcessLevelException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final String queryName = (String) messageHeaders.get(EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_NAME);

      if (log.isTraceEnabled())
      {
         log.trace("[queryName = " + queryName + "]");
      }

      final String queryUrn = (String) messageHeaders.get(EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_URN);
      if (queryUrn == null)
      {
         throw new IllegalArgumentException();
      }

      String returnType = (String) messageHeaders.get(EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_RETURN_TYPE);
      if (returnType == null)
      {
         returnType = DEFAULT_RETURN_TYPE;
         messageHeaders.set(EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_RETURN_TYPE, returnType);
      }

      AdhocQueryRequest request = new AdhocQueryRequest();

      ResponseOptionType responseOption = new ResponseOptionType();
      responseOption.setReturnComposedObjects(true);
      responseOption.setReturnType(returnType);
      request.setResponseOption(responseOption);

      AdhocQueryType query = new AdhocQueryType();
      query.setId(queryUrn);

      String home = (String) messageHeaders.get(EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_EBXML_QUERY_HOME);
      if (home != null)
      {
         query.setHome(home);
      }

      for (Entry<String, Object> queryParam : messageHeaders.getAll(
            EbXmlQueryMessageHeaderConstants.MESSAGE_HEADER_PREDICATE_EBXML_QUERY_PARAM, false).entrySet())
      {
         final String paramName = "$" + queryParam.getKey();

         final List<String> paramValues;
         try
         {
            paramValues = buildParamValues(queryParam.getValue());
         }
         catch (IllegalArgumentException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn("", e);
            }

            continue;
         }

         if (paramValues == null)
         {
            continue;
         }

         query.getSlot().add(RimSchemaUtils.createSlot(paramName, paramValues));
      }

      request.setAdhocQuery(query);

      JAXBElement<AdhocQueryRequest> ebXml = new JAXBElement<AdhocQueryRequest>(QNAME_ADHOC_QUERY_REQUEST, AdhocQueryRequest.class,
            request);

      try
      {
         messageContext.transformMessagePayload(XmlMessagePayloadBuilder.createJAXBElementPayload(ebXml, JaxbContextCache.get()
               .getOrCreateJaxbContext(Arrays.asList(EbXmlSchemaConstants.JAXB_CONTEXT_PATH), getClass().getClassLoader(), true),
               "UTF-8"));
      }
      catch (JAXBException e)
      {
         throw new GeneralProcessLevelException(e, messageContext);
      }
   }

   private List<String> buildParamValues(Object value)
   {
      if (value == null)
      {
         return null;
      }

      List<String> paramValues = new LinkedList<String>();

      if (value instanceof String[] || value instanceof List)
      {
         String[] values = value instanceof List ? ((List<?>) value).toArray(new String[0]) : (String[]) value;
         for (String v : values)
         {
            paramValues.add("('" + v + "')");
         }
      }
      else if (value instanceof String)
      {
         paramValues.add(String.valueOf(value));
      }
      else
      {
         throw new IllegalArgumentException(value.getClass().getName());
      }

      return paramValues;
   }
}
