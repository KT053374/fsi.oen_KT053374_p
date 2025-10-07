package com.cerner.fsi.oen.model.protocol.decoder;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.model.protocol.Protocol;

public class NullProtocolDecoder implements ProtocolDecoder<byte[]>
{
   private static final Logger log = LoggerFactory.getLogger(ProtocolDecoder.class);

   private int lastReadLength;

   private long totalReadLength;

   private boolean eof;

   public void init(Protocol protocol)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.protocol_decoder.init.protocol_args", protocol));
      }

      if (!(protocol instanceof NullProtocol))
      {
         throw new IllegalArgumentException();
      }
   }

   public byte[] decode(byte[] in) throws IOException
   {
      if (in == null)
      {
         eof = true;
         lastReadLength = -1;
      }
      else
      {
         lastReadLength = in.length;
         totalReadLength += in.length;
      }

      return in;
   }

   public boolean isEof()
   {
      return eof;
   }

   public int getLastReadLength()
   {
      return lastReadLength;
   }

   public long getTotalReadLength()
   {
      return totalReadLength;
   }
}
