package com.cerner.fsi.oen.webservice.client;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import javax.xml.namespace.QName;
import javax.xml.ws.Dispatch;
import javax.xml.ws.Response;

import org.apache.cxf.binding.soap.SoapFault;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.webservice.client.session.SessionData;

public class WebserviceClientRequest
{
   private final QName serviceName;

   private final QName portName;

   private final BindingConfig<?> bindingConfig;

   private final RequestParameters requestParameters;

   private final Map<String, Object> initialRequestContext;

   @SuppressWarnings("rawtypes")
   private final Dispatch dispatch;

   private final BaseWebserviceClient client;

   private Object object;

   private ByteArrayOutputStream cachedSentBytes;
   
   protected final Logger log = LoggerFactory.getLogger(getClass());

   public WebserviceClientRequest(QName serviceName, QName portName, BindingConfig<?> bindingConfig, Dispatch<?> dispatch,
         BaseWebserviceClient client)
   {
      this.serviceName = serviceName;
      this.portName = portName;
      this.bindingConfig = bindingConfig;
      this.dispatch = dispatch;
      this.client = client;

      initialRequestContext = new HashMap<String, Object>(dispatch.getRequestContext());
      requestParameters = bindingConfig.createRequestParameters();
   }

   public WebserviceClientResponse executeSync() throws WebserviceClientException
   {
      prepare();

      @SuppressWarnings("unchecked")
      Object responseObject = dispatch.invoke(object);

      handleSoapFault();

      return createResponse(responseObject, dispatch.getResponseContext());
   }

   @SuppressWarnings("unchecked")
   public Future<WebserviceClientResponse> execute() throws WebserviceClientException
   {
      prepare();

      @SuppressWarnings("rawtypes")
      final Response dispatchResponse = dispatch.invokeAsync(object);

      handleSoapFault();

      return new Future<WebserviceClientResponse>()
      {
         @Override
         public boolean cancel(boolean mayInterruptIfRunning)
         {
            return dispatchResponse.cancel(mayInterruptIfRunning);
         }

         @Override
         public boolean isCancelled()
         {
            return dispatchResponse.isCancelled();
         }

         @Override
         public boolean isDone()
         {
            return dispatchResponse.isDone();
         }

         @Override
         public WebserviceClientResponse get() throws InterruptedException, ExecutionException
         {
            Object responseObject = null;
            if (!dispatchResponse.isCancelled())
            {
               try
               {
                  responseObject = dispatchResponse.get();
               }
               catch (NullPointerException npe)
               {
                  // Due to CXF issue https://issues.apache.org/jira/browse/CXF-7653
                  if (log.isWarnEnabled())
                  {
                     log.warn("[NullPointerException thrown while handling response]");
                  }
                  throw new ExecutionException(
                        new SoapFault("Null pointer thrown while handling response", new QName("EmptyElement")));
               }
            }

            return createResponse(responseObject, dispatchResponse.getContext());
         }

         @Override
         public WebserviceClientResponse get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException,
               TimeoutException
         {
            Object responseObject = null;
            if (!dispatchResponse.isCancelled())
            {
               try
               {
                  responseObject = dispatchResponse.get(timeout, unit);
               }
               catch (NullPointerException npe)
               {
                  // Due to CXF issue https://issues.apache.org/jira/browse/CXF-7653
                  if (log.isWarnEnabled())
                  {
                     log.warn("[NullPointerException thrown while handling response]");
                  }
                  throw new ExecutionException(
                        new SoapFault("Null pointer thrown while handling response", new QName("EmptyElement")));
               }
            }

            return createResponse(responseObject, dispatchResponse.getContext());
         }
      };
   }

   private void prepare()
   {
      Map<String, Object> requestContext = dispatch.getRequestContext();
      requestContext.clear();
      requestContext.putAll(initialRequestContext);
      requestContext.putAll(client.createRequestContext(requestParameters));

      if (client.getServiceConfig().isCacheSentBytes())
      {
         cachedSentBytes = new ByteArrayOutputStream(512);
         requestContext.put(BaseWebserviceClient.OEN_CACHED_SENT_BYTES_PROPERTY, cachedSentBytes);
      }
   }

   private void handleSoapFault() throws WebserviceClientException
   {
      Exception fault = (Exception) dispatch.getRequestContext().remove(BaseWebserviceClient.OEN_SOAP_FAULT_PROPERTY);
      if (fault != null)
      {
         throw new WebserviceClientException(fault, client);
      }
   }

   private WebserviceClientResponse createResponse(Object object, Map<String, Object> responseContext)
   {
      Exception fault = null;
      SessionData<?> sessionData = null;

      if (responseContext != null)
      {
         fault = (Exception) responseContext.remove(BaseWebserviceClient.OEN_SOAP_FAULT_PROPERTY);
         sessionData = (SessionData<?>) responseContext.remove(BaseWebserviceClient.OEN_SESSION_DATA_PROPERTY);
      }

      return new WebserviceClientResponse(object, responseContext, sessionData, fault);
   }

   @SuppressWarnings("rawtypes")
   Dispatch getDispatch()
   {
      return dispatch;
   }

   public Object getObject()
   {
      return object;
   }

   public void setObject(Object object)
   {
      this.object = object;
   }

   public RequestParameters getParameters()
   {
      return requestParameters;
   }

   public QName getServiceName()
   {
      return serviceName;
   }

   public QName getPortName()
   {
      return portName;
   }

   public BindingConfig<?> getConfig()
   {
      return bindingConfig;
   }

   public ByteArrayOutputStream getCachedSentBytes()
   {
      return cachedSentBytes;
   }

}
