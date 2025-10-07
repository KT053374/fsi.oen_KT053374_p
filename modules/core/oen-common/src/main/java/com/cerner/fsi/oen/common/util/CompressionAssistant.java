package com.cerner.fsi.oen.common.util;

/**
 * Created: Aug 11, 2009
 *
 * ==== Mod Block ====
 *
 * Mod   Date           Engineer Feature Description
 * ----  ------------   -------- ------- -------------------------------------------------------------------
 * 0000  Aug 11, 2009   CS016412 214145  Initial Creation
 * 0001  Nov 24, 2009   JS011247         Copied from si-common project and removed Tracer. Open Engine needs to be 
 *                                       Millennium Independent as much as possible.
 * 
 */

import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Assistant class containing useful compression routines.
 * 
 * @author [System Integration]
 * 
 */
public final class CompressionAssistant
{
   private static final Logger log = LoggerFactory.getLogger(CompressionAssistant.class);

   // 128KB is the default maximum amount of output we can generated per iteration
   public static final int DEFAULT_MAX_CHUNK_SIZE = 128 * 1024;

   /**
    * Reallocates a new byte array of the specified size containing up to the specified number of bytes of the previous array. This
    * is similar in behavior to the c function. This function does not validate that the parameters are valid.
    * 
    * @param buffer
    *           The array to copy into the new array of the specified size.
    * @param oldSize
    *           The size of the array to copy into the new array.
    * @param newSize
    *           The size of the new array.
    * @return The new array.
    */
   private static byte[] reallocate(byte[] buffer, int oldSize, int newSize)
   {
      final byte[] newBuffer = new byte[newSize];

      System.arraycopy(buffer, 0, newBuffer, 0, Math.min(oldSize, newSize));

      return newBuffer;
   }

   /**
    * Compress the raw data. This method doesn't validate whether the raw data passed to it is valid or not. The consumer must make
    * sure that the data passed to this is valid. The data is compressed in chunks using the default maximum chunk size.
    * 
    * @param rawData
    *           The raw stream of bytes to compress.
    * @return the compressed data.
    * 
    * @see java.util.zip.Deflater
    */
   public final static byte[] compress(byte[] rawData)
   {
      return CompressionAssistant.compress(rawData, DEFAULT_MAX_CHUNK_SIZE);
   }

   /**
    * Compress the raw data. This method doesn't validate whether the raw data passed to it is valid or not. The consumer must make
    * sure that the data passed to this is valid. The data is compressed in the specified chunks unless the size of the data
    * provided is less than the chunk size. In this case, the chunk size is the size of the raw data provided. Defaults to use the
    * {@link Deflater#BEST_SPEED} compression level.
    * 
    * @param rawData
    *           The raw stream of bytes to compress.
    * @param chunkSize
    *           The chunk size to use while compressing the raw data.
    * @return the compressed data.
    * 
    * @see java.util.zip.Deflater
    */
   public final static byte[] compress(byte[] rawData, int chunkSize)
   {
      return CompressionAssistant.compress(rawData, chunkSize, Deflater.BEST_SPEED);
   }

   /**
    * Compress the raw data. This method doesn't validate whether the raw data passed to it is valid or not. The consumer must make
    * sure that the data passed to this is valid. The data is compressed in the specified chunks unless the size of the data
    * provided is less than the chunk size. In this case, the chunk size is the size of the raw data provided.
    * 
    * @param rawData
    *           The raw stream of bytes to compress.
    * @param chunkSize
    *           The chunk size to use while compressing the raw data.
    * @param compressionLevel
    *           The compression level to use as defined by {@link Deflater}.
    * @return the compressed data.
    * 
    * @see java.util.zip.Deflater
    */
   public final static byte[] compress(byte[] rawData, int chunkSize, int compressionLevel)
   {
      final Deflater deflater = new Deflater();
      byte[] buffer = new byte[Math.min(chunkSize, rawData.length)];
      boolean compress = true;
      int count = 0;

      // configure the deflater
      deflater.setLevel(compressionLevel);
      deflater.setInput(rawData, 0, rawData.length);
      deflater.finish();

      // is tracing for this class enabled?
      if (log.isTraceEnabled())
      {
         log.trace("Compressing raw data... The size of the raw data is {0} bytes.", Long.toString(rawData.length));
      }

      while (compress)
      {
         count += deflater.deflate(buffer, count, buffer.length - count);

         // are we finished compressing the input buffer?
         if (deflater.finished())
         {
            // yes, so quit processing
            compress = false;
         }
         // no, so do we need to allocate some more space?
         else if (count >= buffer.length)
         {
            buffer = CompressionAssistant.reallocate(buffer, buffer.length, buffer.length << 1);
         }
      }

      // do we need to trim the buffer?
      if (count < buffer.length)
      {
         buffer = CompressionAssistant.reallocate(buffer, buffer.length, count);
      }

      // is tracing for this class enabled?
      if (log.isTraceEnabled())
      {
         log.trace("Compressing raw data finished. The size of raw data after compression is {0} bytes.", Long.toString(count));
      }

      // clean up any resources allocated by the deflator
      deflater.end();

      return buffer;
   }

   /**
    * Decompress the raw data. This method doesn't validate whether the raw data passed to it is valid or not. The consumer must
    * make sure that the data passed to this is valid. The data is decompressed in chunks using the default maximum chunk size.
    * 
    * @param rawData
    *           The stream of raw bytes to decompress.
    * @return The decompressed data.
    * 
    * @throws DataFormatException
    *            If an error occurred while decompressing the data.
    * 
    * @see java.util.zip.Inflater
    */
   public final static byte[] decompress(byte[] rawData) throws DataFormatException
   {
      return CompressionAssistant.decompress(rawData, DEFAULT_MAX_CHUNK_SIZE);
   }

   /**
    * Decompress the raw data. This method doesn't validate whether the raw data passed to it is valid or not. The consumer must
    * make sure that the data passed to this is valid. The data is decompressed in chunks. The data is decompressed in the specified
    * chunks unless the size greater than the size of the data provided multiplied by four. In this case, the chunk size is four
    * times the the size of the raw data provided.
    * 
    * @param rawData
    *           The stream of raw bytes to decompress.
    * @param chunkSize
    *           The chunk size to use while decompressing the raw data.
    * @return The decompressed data.
    * 
    * @throws DataFormatException
    *            If an error occurred while decompressing the data.
    * 
    * @see java.util.zip.Inflater
    */
   public final static byte[] decompress(byte[] rawData, int chunkSize) throws DataFormatException
   {
      final Inflater inflater = new Inflater();
      byte[] buffer = new byte[Math.min(chunkSize, rawData.length << 2)];

      // point the inflater to the input provided
      inflater.setInput(rawData, 0, rawData.length);

      // is tracing for this class enabled?
      if (log.isTraceEnabled())
      {
         log.trace("Decompressing raw data... The size of the raw data is {0} bytes.", Long.toString(rawData.length));
      }

      // decompress the input
      try
      {
         boolean decompress = true;
         int count = 0;

         while (decompress)
         {
            count += inflater.inflate(buffer, count, buffer.length - count);

            // are we finished decompressing the input buffer?
            if (inflater.finished())
            {
               // yes, so quit processing
               decompress = false;
            }
            // no, so do we need to allocate some more space?
            else if (count >= buffer.length)
            {
               buffer = CompressionAssistant.reallocate(buffer, buffer.length, buffer.length << 1);
            }
         }

         // do we need to trim the buffer?
         if (count < buffer.length)
         {
            // trim the buffer to the actual size of the decompressed data
            buffer = CompressionAssistant.reallocate(buffer, buffer.length, count);
         }

         // is tracing for this class enabled?
         if (log.isTraceEnabled())
         {
            log
                  .trace("Decompressing raw data finished. The size of raw data after compression is {0} bytes.", Long
                        .toString(count));
         }
      }
      catch (DataFormatException ex)
      {
         log.trace("Failed to decompress input provided. The data maybe corrupt.");
         throw ex;
      }

      // clean up any resources allocated by the inflater
      inflater.end();

      return buffer;
   }
}
