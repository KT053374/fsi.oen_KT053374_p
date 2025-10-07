package com.cerner.fsi.oen.model.protocol;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import org.apache.commons.codec.binary.Hex;

import com.cerner.fsi.oen.common.property.DescribedProperties.PropertyDisplayType.ValidDisplayType;
import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public abstract class BaseProtocol implements Protocol
{
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.readbuffersize.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.readbuffersize.description")
   @PropertyRequired(false)
   protected int readBufferSize = DEFAULT_READ_BUFFER_SIZE;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.decodebuffersize.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.decodebuffersize.description")
   @PropertyRequired(false)
   protected int decodeBufferSize = DEFAULT_DECODE_BUFFER_SIZE;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.startbytesequence.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.startbytesequence.description")
   @PropertyRequired(false)
   protected byte[] startByteSequence;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.endbytesequence.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.endbytesequence.description")
   @PropertyRequired(false)
   protected byte[] endByteSequence;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.stripdelimiters.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.stripdelimiters.description")
   @PropertyRequired(false)
   protected boolean stripDelimiters = DEFAULT_STRIP_DELIMITERS;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.wrapdelimiters.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.wrapdelimiters.description")
   @PropertyRequired(false)
   protected boolean wrapDelimiters = DEFAULT_WRAP_DELIMITERS;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.eofcompletes.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.eofcompletes.description")
   @PropertyRequired(false)
   protected boolean eofCompletes = DEFAULT_EOF_COMPLETES;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.decodefilterbytesequences.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.decodefilterbytesequences.description")
   @PropertyRequired(false)
   protected byte[][] decodeFilterByteSequences;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.charset.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.charset.description")
   @PropertyRequired(false)
   @PropertyDisplayType(ValidDisplayType.CHARSET)
   protected String charset = DEFAULT_CHARSET;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.applicationprotocolname.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.applicationprotocolname.description")
   @PropertyRequired(false)
   protected String applicationProtocolName = DEFAULT_APPLICATION_PROTOCOL_NAME;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.applicationprotocolversion.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.applicationprotocolversion.description")
   @PropertyRequired(false)
   protected String[] applicationProtocolVersion = DEFAULT_APPLICATION_PROTOCOL_VERSION;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.defaultack.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.defaultack.description")
   @PropertyRequired(false)
   protected String defaultAck = DEFAULT_ACK;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.defaultnack.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.defaultnack.description")
   @PropertyRequired(false)
   protected String defaultNack = DEFAULT_NACK;

   public BaseProtocol()
   {
   }

   @Override
   public boolean isPayloadWellDefined()
   {
      final byte[] endBytes = getEndByteSequence();
      return endBytes != null && endBytes.length > 0;
   }

   @Override
   public int getReadBufferSize()
   {
      return readBufferSize;
   }

   @Override
   public int getDecodeBufferSize()
   {
      return decodeBufferSize;
   }

   @Override
   public byte[] getStartByteSequence()
   {
      return startByteSequence;
   }

   @Override
   public byte[] getEndByteSequence()
   {
      return endByteSequence;
   }

   @Override
   public boolean isStripDelimiters()
   {
      return stripDelimiters;
   }

   @Override
   public boolean isWrapDelimiters()
   {
      return wrapDelimiters;
   }

   @Override
   public boolean isEofCompletes()
   {
      return eofCompletes;
   }

   @Override
   public byte[][] getDecodeFilterByteSequences()
   {
      return decodeFilterByteSequences;
   }

   @Override
   public String getCharset()
   {
      return charset;
   }

   @Override
   public String getApplicationProtocolName()
   {
      return applicationProtocolName;
   }

   @Override
   public String[] getApplicationProtocolVersion()
   {
      return applicationProtocolVersion;
   }

   @Override
   public String getDefaultAck()
   {
      return defaultAck;
   }

   @Override
   public String getDefaultNack()
   {
      return defaultNack;
   }

   protected static String toHex(byte[] bytes)
   {
      return bytes == null ? null : "x" + String.valueOf(Hex.encodeHex(bytes));
   }

   protected static String toHex(byte[][] bytes)
   {
      if (bytes == null)
         return null;
      String hex = "[";
      for (int i = 0; i < bytes.length; i++)
         hex += toHex(bytes[i]) + " ";
      hex += "]";
      return hex;
   }

   @Override
   public Protocol clone()
   {
      // TODO
      return this;
   }

   @Override
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public Set<String> getDirtyProperties(MappingRule... mappingRules)
   {
      return DirtyPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public Class<? extends Protocol> getType()
   {
      return getClass();
   }

   public StringBuilder getBaseToString()
   {
      return new StringBuilder("isPayloadWellDefined()=" + isPayloadWellDefined() + ", getReadBufferSize()=" + getReadBufferSize()
            + ", getDecodeBufferSize()=" + getDecodeBufferSize() + ", getStartByteSequence()=" + toHex(getStartByteSequence())
            + ", getEndByteSequence()=" + toHex(getEndByteSequence()) + ", isStripDelimiters()=" + isStripDelimiters()
            + ", isWrapDelimiters()=" + isWrapDelimiters() + ", isEofCompletes()=" + isEofCompletes()
            + ", getDecodeFilterByteSequences()=" + toHex(getDecodeFilterByteSequences()) + ", getCharset()=" + getCharset()
            + ", getApplicationProtocolName()=" + getApplicationProtocolName() + ", getApplicationProtocolVersion()="
            + Arrays.toString(getApplicationProtocolVersion()) + ", getDefaultAck()=" + getDefaultAck() + ", getDefaultNack()="
            + getDefaultNack());
   }
}
