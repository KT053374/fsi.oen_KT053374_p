package com.cerner.fsi.oen.http.client.apache;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpHead;
import org.apache.http.client.methods.HttpOptions;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpTrace;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.InputStreamEntity;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.http.client.HttpClientConfig;
import com.cerner.fsi.oen.http.client.HttpClientRequest;
import com.cerner.fsi.oen.http.client.HttpClientResponse;
import com.cerner.fsi.oen.http.client.HttpRequestEntity;
import com.cerner.fsi.oen.http.client.HttpRequestParameters;
import com.cerner.fsi.oen.http.i18n.OenHttpI18n;

public class ApacheHttpClientRequest implements HttpClientRequest
{
   private static final Logger log = LoggerFactory.getLogger(ApacheHttpClientRequest.class);

   private RequestMethod method;

   private final HttpRequestParameters parameters;

   private final HttpRequestEntity entity;

   private final HttpClientConfig config;

   private final HttpClient clientImpl;

   private final HttpContext context;

   public ApacheHttpClientRequest(HttpClientConfig config, HttpClient clientImpl)
   {
      this.config = config;
      this.clientImpl = clientImpl;
      this.context = new BasicHttpContext();

      this.parameters = new HttpRequestParameters();
      this.entity = new HttpRequestEntity();
   }

   @Override
   public HttpClientResponse execute() throws IOException
   {
      HttpUriRequest requestImpl = createRequestImpl();

      HttpResponse responseImpl = clientImpl.execute(requestImpl, context);

      ApacheHttpClientResponse response = new ApacheHttpClientResponse(responseImpl);

      return response;
   }

   private HttpUriRequest createRequestImpl()
   {
      final HttpUriRequest requestImpl;

      URI requestUri = parameters.getRequestUri();
      if (requestUri == null)
      {
         requestUri = config.getDefaultRequestParameters().getRequestUri();
         if (requestUri == null)
         {
            throw new IllegalStateException(OenHttpI18n.get("oen.http.err.request_uri_required"));
         }
      }

      switch (method)
      {
         case GET:
            requestImpl = new HttpGet(requestUri);
            break;
         case HEAD:
            requestImpl = new HttpHead(requestUri);
            break;
         case POST:
            requestImpl = new HttpPost(requestUri);
            break;
         case PUT:
            requestImpl = new HttpPut(requestUri);
            break;
         case DELETE:
            requestImpl = new HttpDelete(requestUri);
            break;
         case TRACE:
            requestImpl = new HttpTrace(requestUri);
            break;
         case OPTIONS:
            requestImpl = new HttpOptions(requestUri);
            break;
         default:
            throw new IllegalStateException(String.valueOf(method));
      }

      if (requestImpl instanceof HttpEntityEnclosingRequest && entity != null && entity.getContent() != null)
      {
         InputStreamEntity entityImpl = new InputStreamEntity(entity.getContent(), entity.getLength(), ContentType.create(
               entity.getMimeType(), entity.getCharset()));

         if (parameters.getChunked() != null)
         {
            entityImpl.setChunked(parameters.getChunked());
         }

         ((HttpEntityEnclosingRequest) requestImpl).setEntity(entityImpl);
      }

      if (requestImpl instanceof HttpEntityEnclosingRequest && entity != null && entity.getFormParameters() != null)
      {
         List<NameValuePair> nameValuePairs = null;

         if (HttpRequestEntity.MIME_TYPE_URL_ENCODED_FORM.equals(entity.getMimeType()) && entity.getFormParameters() != null)
         {
            Map<String, Object> formParameters = entity.getFormParameters();
            nameValuePairs = new ArrayList<NameValuePair>(formParameters.size());

            for (Map.Entry<String, Object> entry : formParameters.entrySet())
            {
               String value = entry.getValue() == null ? null : entry.getValue().toString();
               nameValuePairs.add(new BasicNameValuePair(entry.getKey(), value));
            }
         }
         else if (HttpRequestEntity.MIME_TYPE_MULTIPART_FORM_DATA.equals(entity.getMimeType()))
         {
            //TODO: Determine correct way to log error message.
            String errorMessage = OenHttpI18n.get("oen.apache_httpclient.err.request_form_content_type_unsupported");
            log.error(OenHttpI18n.get(errorMessage));
            throw new IllegalStateException(errorMessage);
         }

         try
         {
            if (HttpRequestEntity.MIME_TYPE_URL_ENCODED_FORM.equals(entity.getMimeType()) && nameValuePairs != null)
            {
               UrlEncodedFormEntity entityImpl = new UrlEncodedFormEntity(nameValuePairs, entity.getCharset());

               if (parameters.getChunked() != null)
               {
                  entityImpl.setChunked(parameters.getChunked());
               }

               ((HttpEntityEnclosingRequest) requestImpl).setEntity(entityImpl);
            }
         }
         catch (UnsupportedEncodingException e)
         {
            //TODO: Determine correct way to handle exception, and log message.
            String errorMessage = OenHttpI18n.get(OenHttpI18n.get("oen.apache_httpclient.err.request_encoding_unsupported",
                  entity.getCharset()));
            log.error(errorMessage, e);
            throw new IllegalStateException(errorMessage);
         }
      }

      requestImpl.setParams(ApacheHttpClientUtils.createHttpParams(parameters));

      return requestImpl;
   }

   @Override
   public RequestMethod getMethod()
   {
      return method;
   }

   @Override
   public void setMethod(RequestMethod method)
   {
      this.method = method;
   }

   @Override
   public HttpRequestParameters getParameters()
   {
      return parameters;
   }

   @Override
   public HttpRequestEntity getEntity()
   {
      return entity;
   }

   @Override
   public HttpClientConfig getConfig()
   {
      return config;
   }

}
