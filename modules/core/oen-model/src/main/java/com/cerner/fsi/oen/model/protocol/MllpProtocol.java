package com.cerner.fsi.oen.model.protocol;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.mllp.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.mllp.description")
public class MllpProtocol extends BaseProtocol implements MutableApplicationProtocolLayer, MutableDelimitersProtocol,
      MutableCharsetProtocol, MutableBufferSizeProtocol
{
   public static final String DEFAULT_APPLICATION_PROTOCOL_NAME = "HL7";

   public static final String[] DEFAULT_APPLICATION_PROTOCOL_VERSION = { "2", "5" };

   public static final String DEFAULT_ACK = "ACK";

   public static final String DEFAULT_NACK = "NACK";

   public static final byte[] DEFAULT_START_BYTE_SEQUENCE = new byte[] { 0x0b };

   public static final byte[] DEFAULT_END_BYTE_SEQUENCE = new byte[] { 0x1c, 0x0d };

   public static final boolean EOF_COMPLETES = false;

   public static final String DEFAULT_CHARSET = "US-ASCII";

   public MllpProtocol()
   {
      this(DEFAULT_STRIP_DELIMITERS, DEFAULT_WRAP_DELIMITERS);
   }

   public MllpProtocol(boolean stripDelimiters, boolean wrapDelimiters)
   {
      this(DEFAULT_READ_BUFFER_SIZE, DEFAULT_DECODE_BUFFER_SIZE, DEFAULT_START_BYTE_SEQUENCE, DEFAULT_END_BYTE_SEQUENCE,
            stripDelimiters, wrapDelimiters, DEFAULT_CHARSET, DEFAULT_APPLICATION_PROTOCOL_NAME,
            DEFAULT_APPLICATION_PROTOCOL_VERSION, DEFAULT_ACK, DEFAULT_NACK);
   }

   public MllpProtocol(int readBufferSize, int decodeBufferSize, byte[] startByteSequence, byte[] endByteSequence,
         boolean stripDelimiters, boolean wrapDelimiters, String charset, String applicationProtocolName,
         String[] applicationProtocolVersion, String defaultAck, String defaultNack)
   {
      this.readBufferSize = readBufferSize;
      this.decodeBufferSize = decodeBufferSize;
      this.startByteSequence = startByteSequence;
      this.endByteSequence = endByteSequence;
      this.stripDelimiters = stripDelimiters;
      this.wrapDelimiters = wrapDelimiters;
      this.charset = charset;
      this.applicationProtocolName = applicationProtocolName;
      this.applicationProtocolVersion = applicationProtocolVersion;
      this.defaultAck = defaultAck;
      this.defaultNack = defaultNack;
   }

   @Override
   public void setReadBufferSize(int readBufferSize)
   {
      this.readBufferSize = readBufferSize;
   }

   @Override
   public void setDecodeBufferSize(int decodeBufferSize)
   {
      this.decodeBufferSize = decodeBufferSize;
   }

   @Override
   public void setStartByteSequence(byte[] startByteSequence)
   {
      this.startByteSequence = startByteSequence;
   }

   @Override
   public void setEndByteSequence(byte[] endByteSequence)
   {
      this.endByteSequence = endByteSequence;
   }

   @Override
   public void setStripDelimiters(boolean stripDelimiters)
   {
      this.stripDelimiters = stripDelimiters;
   }

   @Override
   public void setWrapDelimiters(boolean wrapDelimiters)
   {
      this.wrapDelimiters = wrapDelimiters;
   }

   @Override
   public boolean isEofCompletes()
   {
      return EOF_COMPLETES;
   }

   @Override
   public void setCharset(String charset)
   {
      this.charset = charset;
   }

   @Override
   public void setApplicationProtocolName(String applicationProtocolName)
   {
      this.applicationProtocolName = applicationProtocolName;
   }

   @Override
   public void setApplicationProtocolVersion(String[] applicationProtocolVersion)
   {
      this.applicationProtocolVersion = applicationProtocolVersion;
   }

   @Override
   public void setDefaultAck(String defaultAck)
   {
      this.defaultAck = defaultAck;
   }

   @Override
   public void setDefaultNack(String defaultNack)
   {
      this.defaultNack = defaultNack;
   }

   @Override
   public String toString()
   {
      return "MllpProtocol [" + getBaseToString() + "]";
   }

}
