package com.cerner.fsi.oen.webservice.client.impl.cxf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.io.CacheAndWriteOutputStream;
import org.apache.cxf.io.CachedOutputStream;
import org.apache.cxf.io.CachedOutputStreamCallback;
import org.apache.cxf.message.Message;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CxfCacheSentMessageInterceptor extends AbstractPhaseInterceptor<Message>
{
   private static Logger log = LoggerFactory.getLogger(CxfCacheSentMessageInterceptor.class);

   private final String cachedSentBytesProperty;

   public CxfCacheSentMessageInterceptor(String cachedSentBytesProperty)
   {
      super(Phase.PRE_STREAM);

      this.cachedSentBytesProperty = cachedSentBytesProperty;
   }

   public void handleMessage(final Message message) throws Fault
   {
      final OutputStream out = message.getContent(OutputStream.class);
      final ByteArrayOutputStream cachedSentBytes = (ByteArrayOutputStream) message.getContextualProperty(cachedSentBytesProperty);

      if (out == null || cachedSentBytes == null)
      {
         return;
      }

      CacheAndWriteOutputStream cachedOut = new CacheAndWriteOutputStream(out);

      // Switch out the output stream with the cached output stream holding the real one as a flow-through.
      message.setContent(OutputStream.class, cachedOut);

      cachedOut.registerCallback(new CachedOutputStreamCallback()
      {
         public void onFlush(CachedOutputStream cos)
         {

         }

         public void onClose(CachedOutputStream cos)
         {
            cachedSentBytes.reset();

            try
            {
               try
               {
                  cos.writeCacheTo(cachedSentBytes);
               }
               finally
               {
                  cos.lockOutputStream();
                  cos.resetOut(null, false);
               }
            }
            catch (IOException e)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("", e);
               }
            }

            // Switch back the original output stream.
            message.setContent(OutputStream.class, out);
         }
      });
   }
}
