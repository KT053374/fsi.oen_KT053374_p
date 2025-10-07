package com.cerner.fsi.oen.model.protocol;

import java.io.UnsupportedEncodingException;

public interface TransportProtocolLayer
{
   int DEFAULT_READ_BUFFER_SIZE = 2048;

   int DEFAULT_DECODE_BUFFER_SIZE = 2048;

   boolean DEFAULT_STRIP_DELIMITERS = true;

   boolean DEFAULT_WRAP_DELIMITERS = true;

   boolean DEFAULT_EOF_COMPLETES = true;

   String DEFAULT_CHARSET = "UTF-8";

   /**
    * Get the size in bytes of the read buffer used by protocol decoders.
    * 
    * @return the read buffer size
    */
   int getReadBufferSize();

   /**
    * Get the size in bytes of the decode buffer used by protocol decoders.
    * 
    * @return the decode buffer size
    */
   int getDecodeBufferSize();

   /**
    * Get the sequence of bytes that delimits the start of a payload.
    * 
    * @return the start byte sequence
    * @throws UnsupportedEncodingException
    *       if the utilized character set is not supported
    */
   byte[] getStartByteSequence() throws UnsupportedEncodingException;

   /**
    * Get the sequence of bytes that delimits the end of a payload.
    * 
    * @return the end byte sequence
    * @throws UnsupportedEncodingException
    *       if the utilized character set is not supported
    */
   byte[] getEndByteSequence() throws UnsupportedEncodingException;

   /**
    * Determine if the start and end byte sequences is stripped from the decoded message payload.
    * 
    * @return true if the byte sequence wrapper should be stripped when decoded
    */
   boolean isStripDelimiters();

   /**
    * Determine if the start and end byte sequences wrap the encoded message payload.
    * 
    * @return true if the byte sequence wrapper should be wrapped around the payload when encoded
    */
   boolean isWrapDelimiters();

   /**
    * Determine if an EOF completes the payload. This would be in addition to an end byte sequence.
    * 
    * @return true if an EOF completes the payload.
    */
   boolean isEofCompletes();

   /**
    * Get the decode filter byte sequences.
    * 
    * @throws UnsupportedEncodingException
    *       if the utilized character set is not supported
    * @return Byte sequences to skip when adding to payload while decoding.
    */
   byte[][] getDecodeFilterByteSequences() throws UnsupportedEncodingException;

   /**
    * Get the character encoding of the payload.
    * 
    * @return Character encoding of the payload.
    */
   String getCharset();
}