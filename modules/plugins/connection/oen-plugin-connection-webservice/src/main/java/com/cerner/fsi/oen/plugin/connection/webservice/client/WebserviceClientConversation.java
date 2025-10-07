package com.cerner.fsi.oen.plugin.connection.webservice.client;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.http.util.VariablePathReplacer;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.message.WritableMessageContext;
import com.cerner.fsi.oen.model.message.payload.*;
import com.cerner.fsi.oen.model.protocol.decoder.NullProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.NullProtocolEncoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.webservice.SoapFaultReadException;
import com.cerner.fsi.oen.plugin.connection.webservice.WebserviceClientMessageHeadersConstants;
import com.cerner.fsi.oen.webservice.client.PortConfig;
import com.cerner.fsi.oen.webservice.client.RequestParameters;
import com.cerner.fsi.oen.webservice.client.WebserviceClientRequest;
import com.cerner.fsi.oen.webservice.client.WebserviceClientResponse;
import com.cerner.fsi.oen.webservice.client.http.HttpRequestParameters;
import com.cerner.fsi.oen.webservice.client.soap.SoapRequestParameters;
import com.cerner.fsi.oen.webservice.security.WsSecurityParameters;
import com.cerner.fsi.oen.xml.bind.JaxbUtils;
import com.cerner.fsi.oen.xml.message.payload.SourceToStringTypeConverter;
import com.cerner.fsi.oen.xml.message.payload.StringToSAXSourceTypeConverter;
import com.cerner.fsi.oen.xml.message.payload.XmlMessagePayloadBuilder;
import org.apache.commons.lang.StringUtils;
import org.apache.cxf.binding.soap.SoapFault;
import javax.xml.ws.soap.SOAPFaultException;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXSource;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class WebserviceClientConversation extends BaseConversation<WebserviceClientConnectionAdapter> implements
      WebserviceClientMessageHeadersConstants
{
   private final WebserviceClientRequest request;

   private final PortConfig portConfig;

   private final JAXBContext jaxbContext;

   private volatile Future<WebserviceClientResponse> response;

   private final NullProtocolDecoder protocolDecoder = new NullProtocolDecoder();

   private final NullProtocolEncoder protocolEncoder = new NullProtocolEncoder();

   public WebserviceClientConversation(WebserviceClientRequest request, WebserviceClientConnection connection,
         OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.request = request;
      this.portConfig = connection.getPortConfig();
      this.jaxbContext = connection.getJaxbContext();
   }

   @Override
   protected void doOpen() throws Exception
   {
   }

   @Override
   protected void doWrite(WritableMessageContext messageContext) throws Exception
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      Object payload;
      try
      {
         payload = messageContext.getMessagePayload().getContent(JAXBElement.class);
      }
      catch (UnsupportedTypeConversionException e)
      {
         payload = messageContext.getMessagePayload().getContent(Source.class, new StringToSAXSourceTypeConverter(),
               new ClassCastTypeConverter<SAXSource, Source>(SAXSource.class, Source.class));
      }

      RequestParameters params = request.getParameters();
      setRequestParameters(params, messageHeaders);

      request.setObject(payload);
      response = request.execute();

      // Webservice client will transform the payload upon sending, potentially wrapping it in a soap envelope.
      if (endpoint.isAuditSendsEnabled())
      {
         byte[] sentBytes = request.getCachedSentBytes().toByteArray();
         messageContext.setWrittenMessagePayload(MessagePayloadBuilder.createBytesPayload(sentBytes, protocol.getCharset()));
      }
   }

   protected void setRequestParameters(RequestParameters requestParameters, MessageHeaders messageHeaders)
         throws MalformedURLException
   {
      if (requestParameters instanceof HttpRequestParameters)
      {
         setHttpRequestParameters((HttpRequestParameters) requestParameters, messageHeaders);
      }
      else if (requestParameters instanceof SoapRequestParameters)
      {
         setSoapRequestParameters((SoapRequestParameters) requestParameters, messageHeaders);
      }
      else
      {
         throw new IllegalArgumentException(String.valueOf(requestParameters));
      }
   }

   private void setHttpRequestParameters(HttpRequestParameters params, MessageHeaders messageHeaders) throws MalformedURLException
   {
      WebserviceClientConnectionProperties properties = getConnectionAdapter().getConnectionProperties();
      String endpointAddressURLString = StringUtils.strip(properties.getEndpointAddress());
      URL endpointAddress = null;
      if(StringUtils.isNotBlank(endpointAddressURLString))
      {
         endpointAddress = new URL(endpointAddressURLString);
      }

      if (endpointAddress != null)
      {
         Map<String, Object> uriPathVars = messageHeaders.getAll(MESSAGE_HEADER_PREDICATE_SOAP_URI_PATH_VARS, false);
         Map<String, String> uriPathVarStrings = new HashMap<String, String>(uriPathVars.size());
         for (Entry<String, Object> uriPathVarsEntry : uriPathVars.entrySet())
         {
            String key = uriPathVarsEntry.getKey();
            Object value = uriPathVarsEntry.getValue();
            String valueString = String.valueOf(value);
            uriPathVarStrings.put(key, valueString);
         }

         String uriPath = endpointAddress.getPath();
         String replacedUriPath = new VariablePathReplacer(uriPath).replacePathVariables(uriPathVarStrings);

         if (log.isTraceEnabled())
         {
            log.trace("[uriPathVarStrings = " + uriPathVarStrings + "]");
            log.trace("[uriPath = " + uriPath + "], replacedUriPath = " + replacedUriPath + "]");
         }

         URL endpointAddressUrl = new URL(endpointAddress.getProtocol(), endpointAddress.getHost(), endpointAddress.getPort(),
               replacedUriPath);

         params.setEndpointAddress(endpointAddressUrl.toExternalForm());
         params.setRequestUriPath(replacedUriPath);
      }
   }

   private void setSoapRequestParameters(SoapRequestParameters params, MessageHeaders messageHeaders) throws MalformedURLException
   {
      if (params.getTransportRequestParameters() instanceof HttpRequestParameters)
      {
         setHttpRequestParameters((HttpRequestParameters) params.getTransportRequestParameters(), messageHeaders);
      }
      else
      {
         throw new IllegalArgumentException(String.valueOf(params.getTransportRequestParameters()));
      }

      SoapRequestParameters soapParams = params;
      soapParams.setAction((String) messageHeaders.get(MESSAGE_HEADER_SOAP_ACTION));

      WsSecurityParameters securityParams = soapParams.getWsSecurityParameters();
      if (securityParams != null)
      {
         securityParams.setSignatureUser(String.valueOf(messageHeaders.get(MESSAGE_HEADER_SOAP_SECURITY_SIGN_ALIAS)));

         Object userHeaderValue = messageHeaders.get(MESSAGE_HEADER_PREDICATE_SOAP_WS_SECURITY_USER);

         if (userHeaderValue != null)
         {
            securityParams.setUser(String.valueOf(userHeaderValue));
         }

         Object passwordHeaderValue = messageHeaders.get(MESSAGE_HEADER_PREDICATE_SOAP_WS_SECURITY_PASSWORD);

         if (passwordHeaderValue != null)
         {
            securityParams.setPassword(String.valueOf(passwordHeaderValue));
         }
      }
   }

   @Override
   protected MessagePayload<?> doRead(Map<String, Object> headers) throws Exception
   {
      MessagePayload<?> payload = null;

      try
      {
         WebserviceClientResponse response = this.response.get();
         Object object = response.getObject();

         if (object != null)
         {
            if (SAXSource.class.equals(portConfig.getObjectType().getDataBinding()))
            {
               //Create a String based message payload from the SAX source. The input source on the
               //SAXSource is a single read input source.
               String charset = protocol.getCharset();
               MessagePayload<SAXSource> saXSourcemessagePayload = XmlMessagePayloadBuilder.createSAXSourcePayload((SAXSource) object, charset);
               
               SourceToStringTypeConverter typeConverters = new SourceToStringTypeConverter(charset);
               String stringPayload = typeConverters.convert(saXSourcemessagePayload.getContent());
               
               payload = MessagePayloadBuilder.createStringPayload(stringPayload, new StringToBytesTypeConverter(protocol.getCharset()));
            }
            else if (DOMSource.class.equals(portConfig.getObjectType().getDataBinding()))
            {
               payload = XmlMessagePayloadBuilder.createDOMSourcePayload((DOMSource) object, protocol.getCharset());
            }
            else if (portConfig.getObjectType().getDataBinding() instanceof JAXBContext)
            {
               JAXBElement<?> jaxbResponse = object instanceof JAXBElement ? (JAXBElement<?>) object
                     : JaxbUtils.convertObjectToJaxbElement(object);

               payload = XmlMessagePayloadBuilder.createJAXBElementPayload(jaxbResponse, jaxbContext, protocol.getCharset());
            }
         }
      }
      catch (ExecutionException e)
      {
    	  //If the cause of the exception is a SoapFault, extract the SoapFault and 
    	  //create a more refined ReadException.
    	  if (e.getCause() instanceof SOAPFaultException)
    	  {
    		  SOAPFaultException fault = (SOAPFaultException) e.getCause();
    		  SoapFaultReadException soapFaultReadException = new SoapFaultReadException(fault.getMessage(), this);
    		  soapFaultReadException.setSoapFault(fault);
    		  throw soapFaultReadException;         
    	  }
    	  else
    	  {
    		  throw e;
    	  }
      }

      return payload;
   }

   @Override
   protected void doClose() throws Exception
   {
   }

   @Override
   public ProtocolDecoder<?> getProtocolDecoder()
   {
      return protocolDecoder;
   }

   @Override
   public ProtocolEncoder<?, ?> getProtocolEncoder()
   {
      return protocolEncoder;
   }

}
