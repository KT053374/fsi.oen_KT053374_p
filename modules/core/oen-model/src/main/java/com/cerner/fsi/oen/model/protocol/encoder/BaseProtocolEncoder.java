package com.cerner.fsi.oen.model.protocol.encoder;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.model.protocol.Protocol;

public abstract class BaseProtocolEncoder<O, P> implements ProtocolEncoder<O, P>
{
   protected static final Logger log = LoggerFactory.getLogger(ProtocolEncoder.class);

   protected boolean wrapDelimiters;

   protected byte[] startBytes;

   protected byte[] endBytes;

   protected int startBytesLength;

   protected int endBytesLength;

   private int payloadLength;

   // The position saved from previous calls to encode the current payload.
   protected int pos;

   public void init(Protocol protocol) throws UnsupportedEncodingException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.protocol_encoder.init.protocol_args", protocol));
      }

      wrapDelimiters = protocol.isWrapDelimiters();
      startBytes = protocol.getStartByteSequence();
      endBytes = protocol.getEndByteSequence();

      startBytesLength = startBytes != null ? startBytes.length : 0;
      endBytesLength = endBytes != null ? endBytes.length : 0;
   }

   public int encode(O out, P payload) throws IOException
   {
      int len = 0;
      int successPos = startBytesLength;

      if (wrapDelimiters && pos < successPos)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.protocol_encoder.encode.start_bytes", Arrays.toString(startBytes)));
         }

         len += writeStartBytes(out);

         if (len + pos < successPos)
         {
            pos += len;
            return len;
         }
      }

      if (payloadLength == 0)
      {
         payloadLength = getLength(payload);
      }

      successPos += payloadLength;

      if (len + pos < successPos)
      {
         len += write(out, payload);

         if (len + pos < successPos)
         {
            pos += len;
            return len;
         }
      }

      successPos += endBytesLength;

      if (wrapDelimiters && len + pos < successPos)
      {
         if (log.isTraceEnabled())
         {
            log.trace(OenCommonI18n.get("oen.protocol_encoder.encode.end_bytes", Arrays.toString(endBytes)));
         }

         len += writeEndBytes(out);

         if (len + pos < successPos)
         {
            pos += len;
            return len;
         }
      }

      payloadLength = 0;
      pos = 0;

      return len;
   }

   protected abstract int writeStartBytes(O out) throws IOException;

   protected abstract int write(O out, P payload) throws IOException;

   protected abstract int writeEndBytes(O out) throws IOException;

   protected abstract int getLength(P payload);
}
