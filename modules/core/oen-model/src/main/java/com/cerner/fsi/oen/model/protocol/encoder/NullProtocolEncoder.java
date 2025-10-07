package com.cerner.fsi.oen.model.protocol.encoder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.model.protocol.Protocol;

public class NullProtocolEncoder implements ProtocolEncoder<ByteArrayOutputStream, byte[]>
{
   private static final Logger log = LoggerFactory.getLogger(ProtocolEncoder.class);

   public void init(Protocol protocol)
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.protocol_encoder.init.protocol_args", protocol));
      }

      if (!(protocol instanceof NullProtocol))
      {
         throw new IllegalArgumentException();
      }
   }

   public int encode(ByteArrayOutputStream out, byte[] payload) throws IOException
   {
      if (out != null && payload != null)
      {
         out.write(payload);
      }

      return payload == null ? 0 : payload.length;
   }
}
