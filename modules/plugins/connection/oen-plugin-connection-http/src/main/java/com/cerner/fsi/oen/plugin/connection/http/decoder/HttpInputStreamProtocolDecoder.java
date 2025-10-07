package com.cerner.fsi.oen.plugin.connection.http.decoder;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.model.protocol.Protocol;
import com.cerner.fsi.oen.model.protocol.decoder.ProtocolDecoder;
import com.cerner.fsi.oen.plugin.connection.http.i18n.OenHttpConnI18n;

public class HttpInputStreamProtocolDecoder<I extends InputStream> implements ProtocolDecoder<I>
{
   private static final Logger log = LoggerFactory.getLogger(HttpInputStreamProtocolDecoder.class);

   @SuppressWarnings("unused")
   private Protocol protocol;

   private long totalReadLength;

   private int lastReadLength;

   private boolean endOfFile;

   public HttpInputStreamProtocolDecoder()
   {
   }

   @Override
   public void init(Protocol protocol) throws UnsupportedEncodingException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.protocol_decoder.init.protocol_args", protocol));
      }

      this.protocol = protocol;
   }

   @Override
   public byte[] decode(I in) throws IOException
   {
      byte[] btyeArray = null;

      try
      {
         btyeArray = IOUtils.toByteArray(in);

         if (btyeArray != null)
         {
            totalReadLength = btyeArray.length;
         }

         endOfFile = true;

         log.debug("InputStream decoded successfully, with [" + totalReadLength + "] bytes read.");
      }
      catch (Exception e)
      {
         log.error(OenHttpConnI18n.get("oen.http_protocol_decoder.err.to_byte_array"), e);
      }

      return btyeArray;
   }

   @Override
   public int getLastReadLength()
   {
      return lastReadLength;
   }

   @Override
   public long getTotalReadLength()
   {
      return totalReadLength;
   }

   @Override
   public boolean isEof()
   {
      return endOfFile;
   }

}
