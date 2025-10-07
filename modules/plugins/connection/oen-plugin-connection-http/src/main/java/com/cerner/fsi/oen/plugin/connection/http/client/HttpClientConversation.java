package com.cerner.fsi.oen.plugin.connection.http.client;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

import com.cerner.fsi.oen.model.message.*;
import com.cerner.fsi.oen.plugin.connection.http.HttpProtocol;
import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.http.client.HttpClient;
import com.cerner.fsi.oen.http.client.HttpClientRequest;
import com.cerner.fsi.oen.http.client.HttpClientResponse;
import com.cerner.fsi.oen.http.client.HttpEntity;
import com.cerner.fsi.oen.http.client.HttpRequestEntity;
import com.cerner.fsi.oen.http.client.HttpRequestParameters;
import com.cerner.fsi.oen.http.client.HttpClientRequest.RequestMethod;
import com.cerner.fsi.oen.http.client.HttpClientResponse.NameValuePair;
import com.cerner.fsi.oen.model.connection.conversation.BaseConversation;
import com.cerner.fsi.oen.model.connection.conversation.CloseConversationException;
import com.cerner.fsi.oen.model.connection.conversation.OpenConversationException;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.message.payload.MessagePayload;
import com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder;
import com.cerner.fsi.oen.model.message.payload.StringToBytesTypeConverter;
import com.cerner.fsi.oen.model.message.payload.UnsupportedTypeConversionException;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.model.protocol.encoder.ProtocolEncoder;
import com.cerner.fsi.oen.plugin.connection.http.decoder.HttpInputStreamProtocolDecoder;
import com.cerner.fsi.oen.plugin.connection.http.i18n.OenHttpConnI18n;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

public class HttpClientConversation extends BaseConversation<HttpClientConnectionAdapter> implements
      HttpClientMessageHeaderConstants
{
   private final HttpClient httpClient;

   private final boolean wildcardHost;

   private final boolean wildcardPath;

   private final URI baseRequestUri;

   private volatile HttpClientResponse response;

   private final HttpInputStreamProtocolDecoder<InputStream> protocolDecoder;


   public HttpClientConversation(HttpClientConnection connection, OenLock connectionLock)
   {
      super(connection, connectionLock);

      this.httpClient = connection.getHttpClient();
      this.wildcardHost = connection.isWildcardHost();
      this.wildcardPath = connection.isWildcardPath();
      this.baseRequestUri = connection.getRequestUri();

      this.protocolDecoder = new HttpInputStreamProtocolDecoder<InputStream>();
   }

   @Override
   protected void doOpen() throws IOException, OpenConversationException
   {
   }

   @Override
   protected void doWrite(final WritableMessageContext messageContext) throws IOException, UnsupportedTypeConversionException,
         WriteException, InterruptedException
   {
      final MessageHeaders messageHeaders = messageContext.getMessageHeaders();

      final HttpClientRequest request = httpClient.createRequest();
      request.setMethod(getMethod(messageHeaders));

      setEntity(request.getEntity(), messageHeaders, messageContext.getMessagePayload());

      try
      {
         setParams(request.getParameters(), messageHeaders);
      }
      catch (URISyntaxException e)
      {
         WriteException exception = new WriteException(e, this);
         exception.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_FATAL);
         throw exception;
      }

      response = request.execute();
   }

   private void setEntity(HttpRequestEntity entity, MessageHeaders messageHeaders, MessagePayload<?> payload)
         throws UnsupportedTypeConversionException
   {
      String connFormParameters = connection.getConnectionAdapter().getFormParameters();

      String[] connParameters = StringUtils.split(connFormParameters, ",");

      boolean isContentFormParamter = false;

      //Default character encoding to UTF-8.
      String charset = "UTF-8";

      //TODO: Add header check for encoding: 1. HTTPEntity, 2. Request Header(not implemented), 3. Protocol, 4. UTF-8.
      //First check the destination protocol character encoding, and if that is not
      //specified check to see if the source character encoding is specified.
      if (entity.getCharset() != null)
      {
         charset = entity.getCharset();
      }
      else if (protocol.getCharset() != null)
      {
         charset = protocol.getCharset();
      }

       if(protocol instanceof HttpProtocol)
       {
          entity.setMimeType(StringUtils.trimToNull(((HttpProtocol)protocol).getMimeType()));
       }

      //Iterate over the comma separated list of form parameters.
      if(connParameters != null)
      {
         for (String connParameter : connParameters)
         {
            //Verify the parameter has a value, which can be empty.
            if (StringUtils.contains(connParameter, "="))
            {
               //Split the name value pair.
               String[] nameValuePairs = StringUtils.split(connParameter, "=", 2);

               String paramName = StringUtils.trimToNull(nameValuePairs[0]);

               //If the parameter name is not valued, ignore the name value pair.
               if (paramName != null)
               {
                  //If pair contains a name and value, use both, otherwise set an empty string for
                  //the value.
                  if (nameValuePairs.length == 2)
                  {
                     String value = StringUtils.trimToEmpty(nameValuePairs[1]);

                     //If the value is content move or copy, set the payload content as a form parameter.
                     if (StringUtils.equalsIgnoreCase(value, "{CONTENT-MOVE}") || StringUtils.equalsIgnoreCase(value,
                           "{CONTENT-COPY}"))
                     {
                        isContentFormParamter = true;

                        final byte[] byteContent = payload.getContent(byte[].class, new StringToBytesTypeConverter(charset));

                        entity.addFormParameter(StringUtils.trimToEmpty(nameValuePairs[0]), new String(byteContent));

                        //If the payload content should be copied, add the content to the entity as well.
                        if (StringUtils.equalsIgnoreCase(value, "{CONTENT-COPY}"))
                        {
                           entity.setLength(byteContent.length);
                           entity.setContent(new ByteArrayInputStream(byteContent));
                           entity.setCharset(charset);
                        }
                     }
                     else
                     {
                        entity.addFormParameter(StringUtils.trimToEmpty(nameValuePairs[0]), StringUtils.trimToEmpty(nameValuePairs[1]));
                     }
                  }
                  else
                  {
                     entity.addFormParameter(StringUtils.trimToEmpty(nameValuePairs[0]), StringUtils.EMPTY);
                  }
               }
            }
            else
            {
               String paramName = StringUtils.trimToNull(connParameter);

               //If the parameter name does not contain a value, set an empty string.
               if (paramName != null)
               {
                  entity.addFormParameter(paramName, StringUtils.EMPTY);
               }
            }
         }
      }

      //If the content was not added as a form parameters, add the payload content to the entity.
      if (!isContentFormParamter)
      {
         final byte[] content = payload.getContent(byte[].class, new StringToBytesTypeConverter(protocol.getCharset()));
         entity.setLength(content.length);
         entity.setContent(new ByteArrayInputStream(content));
         entity.setCharset(protocol.getCharset());
      }
   }

   private RequestMethod getMethod(MessageHeaders messageHeaders)
   {
      String method = (String) messageHeaders.get(MESSAGE_HEADER_HTTP_CLIENT_REQUEST_METHOD);
      if (method == null)
      {
         method = connectionAdapter.getRequestMethod();
      }
      return method != null ? RequestMethod.valueOf(method.toUpperCase()) : RequestMethod.POST;
   }

   private HttpRequestParameters setParams(HttpRequestParameters params, MessageHeaders messageHeaders) throws URISyntaxException
   {
      String host = (String) messageHeaders.get(MESSAGE_HEADER_HTTP_CLIENT_REQUEST_HOST);
      if (!wildcardHost && host != null)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenHttpConnI18n.get("oen.connection.httpclient.not_wildcard_host", getName(), host));
         }
         host = baseRequestUri.getHost();
      }

      String path = (String) messageHeaders.get(MESSAGE_HEADER_HTTP_CLIENT_REQUEST_PATH);
      if (!wildcardPath && path != null)
      {
         if (log.isWarnEnabled())
         {
            log.warn(OenHttpConnI18n.get("oen.connection.httpclient.not_wildcard_path", getName(), path));
         }
         path = baseRequestUri.getPath();
      }

      final URI requestUri = wildcardHost || wildcardPath ? constructRequestUri(baseRequestUri, host, path) : null;
      params.setRequestUri(requestUri);

      return params;
   }

   private URI constructRequestUri(final URI baseRequestUri, String host, String path) throws URISyntaxException
   {
      String hostName = null;
      int port = -1;

      String[] hostParts = host.split(":");
      if (hostParts.length > 0)
      {
         hostName = hostParts[0];
         hostName = hostName != null ? hostName.trim() : null;
         if (hostName == null || hostName.length() == 0)
         {
            hostName = HttpClientConnectionAdapterDescriptor.WILDCARD_ADDRESS;
         }
      }
      try
      {
         if (hostParts.length > 1)
            port = Integer.valueOf(hostParts[1]);
      }
      catch (NumberFormatException e)
      {
      }
      if (port <= 0)
         port = baseRequestUri.getPort();
      if (port <= 0)
         port = HttpClientConnectionAdapterDescriptor.DEFAULT_HTTP_PORT;

      return new URI(baseRequestUri.getScheme(), baseRequestUri.getUserInfo(), hostName, port, path, baseRequestUri.getQuery(),
            baseRequestUri.getFragment());
   }

   @Override
   protected void doFlush() throws Exception
   {
      // Doesn't support flushing.
   }

   @Override
   protected MessagePayload<?> doRead(final Map<String, Object> headers) throws IOException, ReadException
   {
      connectionLock.lock();
      try
      {
         if (response == null)
         {
            return null;
         }

         byte[] payload = null;

         HttpEntity entity = response.getEntity();

         if (entity != null)
         {
            payload = protocolDecoder.decode(entity.getContent());
         }

         // Create an empty payload if none was read and EoF.
         if (payload == null && protocolDecoder.isEof())
         {
            payload = new byte[0];
         }
         else if (payload == null && !protocolDecoder.isEof())
         {
            return null;
         }

         for (NameValuePair nvPair : response.getHeaders())
         {
            headers.put(MESSAGE_HEADER_PREDICATE_HTTP_CLIENT_RESPONSE_HEADERS + nvPair.name, nvPair.value);
         }

         headers.put(MESSAGE_HEADER_HTTP_CLIENT_RESPONSE_STATUS, response.getStatusCode());

         //Default character encoding to UTF-8.
         String charset = "UTF-8";

         //TODO: Add header check for encoding: 1. HTTPEntity, 2. Response Header(not implemented), 3. Protocol, 4. UTF-8.
         //First check the destination protocol character encoding, and if that is not
         //specified check to see if the source character encoding is specified.
         if (entity != null && entity.getCharset() != null)
         {
            charset = entity.getCharset();
         }
         else if (protocol.getCharset() != null)
         {
            charset = protocol.getCharset();
         }

         return MessagePayloadBuilder.createBytesPayload(payload, charset);
      }
      finally
      {
         connectionLock.unlock();
      }
   }

   @Override
   protected boolean doNacked() throws ReadException
   {
      HttpClientResponse response = this.response;
      if (response != null)
      {
         return response.getStatusCode() >= 300;
      }

      return false;
   }

   @Override
   protected void doClose() throws IOException, CloseConversationException, InterruptedException
   {
      HttpClientResponse response = this.response;
      this.response = null;

      if (response != null)
      {
         response.dispose();
      }
   }

   @Override
   public ProtocolEncoder<?, ?> getProtocolEncoder()
   {
      return null;
   }

   @Override
   public ProtocolDecoder<?> getProtocolDecoder()
   {
      return protocolDecoder;
   }
}
