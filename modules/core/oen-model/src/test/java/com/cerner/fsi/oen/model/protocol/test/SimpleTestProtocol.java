package com.cerner.fsi.oen.model.protocol.test;

import com.cerner.fsi.oen.model.protocol.BaseProtocol;
import com.cerner.fsi.oen.model.protocol.MutableBufferSizeProtocol;

public class SimpleTestProtocol extends BaseProtocol implements MutableBufferSizeProtocol
{
   public static final String START_STRING = "\t";

   public static final String END_STRING = "\n";

   private static final String DEFAULT_ACK = "ACK";

   private static final String DEFAULT_NACK = "NACK";

   private static final byte[] START_BYTE_SEQUENCE = START_STRING.getBytes();

   private static final byte[] END_BYTE_SEQUENCE = END_STRING.getBytes();

   private int readBufferSize = DEFAULT_READ_BUFFER_SIZE;

   private int decodeBufferSize = DEFAULT_DECODE_BUFFER_SIZE;

   private byte[] startByteSequence = START_BYTE_SEQUENCE;

   private byte[] endByteSequence = END_BYTE_SEQUENCE;

   private boolean stripDelimiters = true;

   private boolean isWrapDelimiters = true;

   private String defaultAck = DEFAULT_ACK;

   private String defaultNack = DEFAULT_NACK;

   public SimpleTestProtocol()
   {
   }

   public SimpleTestProtocol(int readBufferSize, int decodeBufferSize, byte[] startByteSequence, byte[] endByteSequence,
         boolean stripDelimiters)
   {
      this.readBufferSize = readBufferSize;
      this.decodeBufferSize = decodeBufferSize;
      this.startByteSequence = startByteSequence;
      this.endByteSequence = endByteSequence;
      this.stripDelimiters = stripDelimiters;
   }

   @Override
   public int getReadBufferSize()
   {
      return readBufferSize;
   }

   @Override
   public void setReadBufferSize(int readBufferSize)
   {
      this.readBufferSize = readBufferSize;
   }

   @Override
   public int getDecodeBufferSize()
   {
      return decodeBufferSize;
   }

   @Override
   public void setDecodeBufferSize(int decodeBufferSize)
   {
      this.decodeBufferSize = decodeBufferSize;
   }

   @Override
   public byte[] getStartByteSequence()
   {
      return startByteSequence;
   }

   public void setStartByteSequence(byte[] startByteSequence)
   {
      this.startByteSequence = startByteSequence;
   }

   @Override
   public byte[] getEndByteSequence()
   {
      return endByteSequence;
   }

   public void setEndByteSequence(byte[] endByteSequence)
   {
      this.endByteSequence = endByteSequence;
   }

   @Override
   public boolean isStripDelimiters()
   {
      return stripDelimiters;
   }

   public void setStripDelimiters(boolean stripDelimiters)
   {
      this.stripDelimiters = stripDelimiters;
   }

   @Override
   public boolean isWrapDelimiters()
   {
      return isWrapDelimiters;
   }

   public void setWrapDelimiters(boolean isWrapDelimiters)
   {
      this.isWrapDelimiters = isWrapDelimiters;
   }

   @Override
   public String getDefaultAck()
   {
      return defaultAck;
   }

   public void setDefaultAck(String defaultAck)
   {
      this.defaultAck = defaultAck;
   }

   @Override
   public String getDefaultNack()
   {
      return defaultNack;
   }

   public void setDefaultNack(String defaultNack)
   {
      this.defaultNack = defaultNack;
   }

   @Override
   public String toString()
   {
      return "SimpleTestProtocol [" + getBaseToString() + "]";
   }

}
