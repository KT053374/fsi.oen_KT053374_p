package com.cerner.fsi.oen.model.protocol;

public interface MutableDelimitersProtocol extends TransportProtocolLayer
{
   void setStartByteSequence(byte[] startByteSequence);
   
   void setEndByteSequence(byte[] endByteSequence);
   
   void setStripDelimiters(boolean stripDelimiters);
   
   void setWrapDelimiters(boolean wrapDelimiters);
}
