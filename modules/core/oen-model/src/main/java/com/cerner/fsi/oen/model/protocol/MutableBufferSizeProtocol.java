package com.cerner.fsi.oen.model.protocol;

public interface MutableBufferSizeProtocol
{
   public void setReadBufferSize(int readBufferSize);
   
   public void setDecodeBufferSize(int decodeBufferSize);
}
