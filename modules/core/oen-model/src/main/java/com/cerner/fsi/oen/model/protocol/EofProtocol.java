package com.cerner.fsi.oen.model.protocol;

import java.io.UnsupportedEncodingException;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.eof.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.eof.description")
public class EofProtocol extends BaseProtocol implements MutableBufferSizeProtocol, MutableCharsetProtocol
{
   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.filternewlines.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.protocol.properties.filternewlines.description")
   @PropertyRequired(false)
   private boolean filterNewlines = false;

   public EofProtocol()
   {
      eofCompletes = true;
   }

   public EofProtocol(int readBufferSize, int decodeBufferSize)
   {
      this();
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
   public void setCharset(String charset)
   {
      this.charset = charset;
   }

   @Override
   public byte[][] getDecodeFilterByteSequences()
   {
      try
      {
         return filterNewlines ? new byte[][] { "\n".getBytes(charset) } : new byte[0][0];
      }
      catch (UnsupportedEncodingException e)
      {
         return null;
      }
   }

   public boolean isFilterNewlines()
   {
      return filterNewlines;
   }

   public void setFilterNewlines(boolean filterNewlines)
   {
      this.filterNewlines = filterNewlines;
   }

   @Override
   public String toString()
   {
      return "EofProtocol [filterNewlines=" + filterNewlines + ", " + getBaseToString() + "]";
   }

}
