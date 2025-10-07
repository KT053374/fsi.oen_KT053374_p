package com.cerner.fsi.oen.model.protocol;

import com.cerner.fsi.oen.common.property.DescribedType.TypeHidden;

@TypeHidden
public class NullProtocol extends BaseProtocol
{
   public NullProtocol()
   {
   }

   @Override
   public final byte[] getStartByteSequence()
   {
      return null;
   }

   @Override
   public final byte[] getEndByteSequence()
   {
      return null;
   }

   @Override
   public final boolean isStripDelimiters()
   {
      return true;
   }

   @Override
   public boolean isWrapDelimiters()
   {
      return false;
   }

   @Override
   public int getReadBufferSize()
   {
      return 0;
   }

   @Override
   public int getDecodeBufferSize()
   {
      return 0;
   }

   @Override
   public String getCharset()
   {
      return null;
   }

   @Override
   public String toString()
   {
      return "NullProtocol [" + getBaseToString() + "]";
   }

}
