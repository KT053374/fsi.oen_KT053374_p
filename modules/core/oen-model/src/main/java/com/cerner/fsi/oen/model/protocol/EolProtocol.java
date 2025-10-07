package com.cerner.fsi.oen.model.protocol;

import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.eol.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.eol.description")
public class EolProtocol extends BaseProtocol implements MutableBufferSizeProtocol, MutableCharsetProtocol
{
   private static final String END_STRING = "\n";

   public EolProtocol()
   {
   }

   public EolProtocol(int readBufferSize, int decodeBufferSize)
   {
      this.readBufferSize = readBufferSize;
      this.decodeBufferSize = decodeBufferSize;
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
   public byte[] getEndByteSequence()
   {
      try
      {
         return END_STRING.getBytes(charset);
      }
      catch (UnsupportedEncodingException e)
      {
         return null;
      }
   }

   @Override
   public void setCharset(String charset)
   {
      this.charset = charset;
   }

   @Override
   public String toString()
   {
      return "EolProtocol [" + getBaseToString() + "]";
   }

}
