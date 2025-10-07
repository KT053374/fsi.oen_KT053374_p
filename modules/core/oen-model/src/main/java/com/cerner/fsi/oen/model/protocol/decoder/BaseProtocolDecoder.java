package com.cerner.fsi.oen.model.protocol.decoder;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.i18n.OenCommonI18n;
import com.cerner.fsi.oen.model.protocol.Protocol;

public abstract class BaseProtocolDecoder<I> implements ProtocolDecoder<I>
{
   protected static final Logger log = LoggerFactory.getLogger(ProtocolDecoder.class);

   private boolean isEof;

   private int lastReadLength;

   private long totalReadLength;

   private long totalDecodedLength;

   protected int readBufferSize;

   private byte[] decodeBuffer;

   private int decodeBufferSize;

   private int decodePos;

   private byte[] startBytes;

   private int sbPos;

   private byte[] endBytes;

   private int ebPos;

   private boolean stripDelimiters;

   private boolean eofCompletes;

   private boolean isEofCompleted;

   private byte[][] filterByteSequences;

   private int[] fbPos;

   private boolean start;

   public BaseProtocolDecoder()
   {
   }

   public void init(Protocol protocol) throws UnsupportedEncodingException
   {
      if (log.isDebugEnabled())
      {
         log.debug(OenCommonI18n.get("oen.protocol_decoder.init.protocol_args", protocol));
      }

      readBufferSize = Math.max(1, protocol.getReadBufferSize());
      decodeBufferSize = Math.max(1, protocol.getDecodeBufferSize());
      decodeBuffer = new byte[decodeBufferSize];
      isEof = false;
      lastReadLength = 0;
      totalReadLength = 0;
      totalDecodedLength = 0;
      sbPos = 0;
      ebPos = 0;
      start = true;
      stripDelimiters = protocol.isStripDelimiters();
      startBytes = protocol.getStartByteSequence();
      endBytes = protocol.getEndByteSequence();
      eofCompletes = protocol.isEofCompletes();
      filterByteSequences = protocol.getDecodeFilterByteSequences();
      fbPos = filterByteSequences != null ? new int[filterByteSequences.length] : null;
   }

   public final byte[] decode(I input) throws IOException
   {
      if (log.isTraceEnabled())
      {
         log.trace("[input = " + input + "]");
      }

      if (input == null || (isEof && (!eofCompletes || isEofCompleted)))
      {
         return null;
      }

      ByteBuffer buf = doRead(input);

      if (buf == null)
      {
         if(!isEof || start)
         {
            return null;
         }
         else if (!eofCompletes || isEofCompleted)
         {
            throw new IOException("Unable to read from the input to the buffer correctly.");
         }
      }

      byte[] payloadBytes = null;
      byte b;

      // If we left off in the middle of reading end bytes, check to see whether
      // we can finish reading them and complete the current payload.
      if (ebPos > 0)
      {
         b = buf.get();
         payloadBytes = readEndBytes(b, buf);

         if (payloadBytes != null)
         {
            return payloadBytes;
         }
      }

      if (start)
      {
         if (startBytes == null)
         {
            start = false;
         }
         else
         {
            // Have start bytes to read through
            while (buf.hasRemaining())
            {
               b = buf.get();

               if (b == startBytes[sbPos])
               {
                  ++sbPos;

                  if (sbPos == startBytes.length)
                  {
                     if (!stripDelimiters)
                     {
                        writePayload(startBytes, 0, startBytes.length);
                     }
                     else
                     {
                        if (log.isTraceEnabled())
                        {
                           log.trace(OenCommonI18n.get("oen.protocol_decoder.decode.strip_start_bytes", startBytes));
                        }

                        totalDecodedLength += startBytes.length;
                     }

                     start = false;
                     sbPos = 0;
                     break;
                  }
               }
               else
               {
                  throw new IOException(OenCommonI18n.get("oen.protocol_decoder.err.decode.start_bytes", startBytes[sbPos], b));
               }
            }
         }
      }

      if (!start)
      {
         if (isEof)
         {
            if (eofCompletes)
            {
               payloadBytes = completePayload();

               if (isSuppressEof())
               {
                  isEof = false;
               }
               else
               {
                  isEofCompleted = true;
               }

               return payloadBytes;
            }
            else
            {
               return null;
            }
         }
         else if (endBytes == null)
         {
            writePayload(buf);
         }
         else
         {
            while (buf.hasRemaining())
            {
               b = buf.get();

               if (b == endBytes[ebPos])
               {
                  payloadBytes = readEndBytes(b, buf);

                  if (payloadBytes != null)
                  {
                     return payloadBytes;
                  }
               }
               else
               {
                  writePayload(b);
               }
            }
         }

         if (isEndPayload(input))
         {
            payloadBytes = completePayload();
            return payloadBytes;
         }
      }

      return null;
   }

   protected abstract ByteBuffer doRead(I input) throws IOException;

   protected boolean isEndPayload(I input)
   {
      return false;
   }

   protected boolean isSuppressEof()
   {
      return false;
   }

   private byte[] readEndBytes(byte b, ByteBuffer buf) throws IOException
   {
      if (log.isTraceEnabled())
      {
         log.trace("ProtocolDecoder::readEndBytes [b = " + b + "], [buf = " + buf + "]");
      }

      byte[] payloadBytes = null;
      boolean more;
      do
      {
         if (b == endBytes[ebPos])
         {
            ++ebPos;

            if (ebPos == endBytes.length)
            {
               if (!stripDelimiters)
               {
                  writePayload(endBytes, 0, endBytes.length);
               }
               else
               {
                  if (log.isTraceEnabled())
                  {
                     log.trace(OenCommonI18n.get("oen.protocol_decoder.decode.strip_end_bytes", Arrays.toString(endBytes)));
                  }

                  totalDecodedLength += endBytes.length;
               }

               // Complete payload
               payloadBytes = completePayload();
               ebPos = 0;
               break;
            }
         }
         else
         {
            // These weren't actually a full end-byte sequence, so keep them do not add one to ebPos since that will get the next
            // end of message byte that we did not actually read in.
            writePayload(endBytes, 0, ebPos);

            // Write the last byte read in since it did not match the end of message byte
            writePayload(b);

            // But no full end-byte sequence means it wasn't a complete payload
            ebPos = 0;
            payloadBytes = null;
            break;
         }

         more = buf.hasRemaining();

         if (more)
         {
            b = buf.get();
         }
      } while (more);

      return payloadBytes;
   }

   private void writePayload(byte b)
   {
      decodeBuffer[decodePos++] = b;

      ++totalDecodedLength;

      int len = decodeBuffer.length;
      if (decodePos == len)
      {
         byte[] oldPayload = decodeBuffer;
         decodeBuffer = new byte[len << 1];
         System.arraycopy(oldPayload, 0, decodeBuffer, 0, len);

         if (log.isDebugEnabled())
         {
            log.debug(OenCommonI18n.get("oen.protocol_decoder.write_payload.resize_payload_buffer", decodeBuffer.length));
         }
      }
   }

   private void writePayload(byte[] b, int off, int len)
   {
      if (log.isTraceEnabled())
      {
         log.trace("ProtocolDecoder::writePayload [b = " + b + "], [off = " + off + "], [len = " + len + "]");
      }

      for (int i = off; i < len; ++i)
      {
         writePayload(b[i]);
      }
   }

   private void writePayload(ByteBuffer buf)
   {
      if (log.isTraceEnabled())
      {
         log.trace("ProtocolDecoder::writePayload [buf = " + buf + "]");
      }

      while (buf.hasRemaining())
      {
         int len = Math.min(decodeBuffer.length, buf.remaining());

         buf.get(decodeBuffer, decodePos, len);

         decodePos += len;

         totalDecodedLength += len;

         // TODO max decode buffer size

         if (decodePos == decodeBuffer.length)
         {
            byte[] oldPayload = decodeBuffer;
            decodeBuffer = new byte[decodePos << 1];
            System.arraycopy(oldPayload, 0, decodeBuffer, 0, decodePos);

            if (log.isDebugEnabled())
            {
               log.debug(OenCommonI18n.get("oen.protocol_decoder.write_payload.resize_payload_buffer", decodeBuffer.length));
            }
         }
      }
   }

   private byte[] completePayload()
   {
      if (log.isTraceEnabled())
      {
         log.trace("ProtocolDecoder::completePayload [payloadPos = " + decodePos + "]");
      }

      byte[] filterBytes = new byte[decodePos];
      int filterLen = getFilteredDecodedBytes(filterBytes);

      byte[] payloadBytes;

      if (filterLen == decodePos)
      {
         payloadBytes = filterBytes;
      }
      else
      {
         payloadBytes = new byte[filterLen];
         System.arraycopy(filterBytes, 0, payloadBytes, 0, filterLen);
      }

      if (decodePos >= decodeBufferSize)
      {
         if (log.isDebugEnabled())
         {
            log.debug(OenCommonI18n.get("oen.protocol_decoder.write_payload.resize_payload_buffer", decodeBufferSize));
         }

         decodeBuffer = new byte[decodeBufferSize];
      }

      decodePos = 0;

      start = true;

      return payloadBytes;
   }

   private int getFilteredDecodedBytes(byte[] filterBuffer)
   {
      if (filterByteSequences == null)
      {
         System.arraycopy(decodeBuffer, 0, filterBuffer, 0, decodePos);
         return decodePos;
      }

      int filterPos = 0;

      byte[] potentialFilterBuffer = new byte[decodePos];
      int potentialFilterPos = 0;

      for (int i = 0; i < decodePos; i++)
      {
         byte b = decodeBuffer[i];
         boolean potentialFilterByte = false;
         boolean filtered = false;

         for (int fbIndex = 0; fbIndex < filterByteSequences.length; fbIndex++)
         {
            byte[] filterBytes = filterByteSequences[fbIndex];

            if (b == filterBytes[fbPos[fbIndex]])
            {
               ++fbPos[fbIndex];

               if (fbPos[fbIndex] == filterBytes.length)
               {
                  if (log.isTraceEnabled())
                  {
                     log.trace(OenCommonI18n.get("oen.protocol_decoder.decode.filter_bytes", Arrays.toString(filterBytes)));
                  }

                  fbPos[fbIndex] = 0;
                  potentialFilterPos = 0;
                  filtered = true;
               }
               else
               {
                  // Save the byte once to the potential filtering buffer if the byte wasn't filtered.
                  if (!potentialFilterByte && !filtered)
                  {
                     potentialFilterBuffer[potentialFilterPos++] = b;
                  }

                  potentialFilterByte = true;
               }
            }
            else
            {
               fbPos[fbIndex] = 0;
            }
         }

         if (!potentialFilterByte)
         {
            // Copy any potentially filtered bytes into the filter buffer as these bytes were not part of a complete filter
            // sequence.
            if (potentialFilterPos > 0)
            {
               System.arraycopy(potentialFilterBuffer, 0, filterBuffer, filterPos, potentialFilterPos);
               filterPos += potentialFilterPos;
               potentialFilterPos = 0;
            }

            // Copy the byte if it wasn't filtered.
            if (!filtered)
            {
               filterBuffer[filterPos++] = b;
            }
         }
      }

      return filterPos;
   }

   protected void setEof(boolean isEof)
   {
      if (log.isTraceEnabled())
      {
         log.trace("isEof = " + isEof);
      }

      this.isEof = isEof;
   }

   public boolean isEof()
   {
      return isEof;// && !isSuppressEof();
   }

   public int getLastReadLength()
   {
      return lastReadLength;
   }

   public long getTotalReadLength()
   {
      return totalReadLength;
   }

   public long getTotalDecodedLength()
   {
      return totalDecodedLength;
   }

   protected void setLastReadLength(int lastReadLength)
   {
      this.lastReadLength = lastReadLength;

      if (lastReadLength > 0)
      {
         totalReadLength += lastReadLength;
      }
   }
}
