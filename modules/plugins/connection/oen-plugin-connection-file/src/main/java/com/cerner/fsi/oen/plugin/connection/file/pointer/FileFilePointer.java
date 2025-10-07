package com.cerner.fsi.oen.plugin.connection.file.pointer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;

import org.apache.commons.io.IOUtils;

import com.cerner.fsi.oen.model.endpoint.Endpoint;

public class FileFilePointer extends BaseFilePointer
{
   private static final String POINTER_FILE_CHARSET = "UTF-8";

   private File pointerFile;

   private final File workingDir;

   public FileFilePointer(Endpoint endpoint, File workingDir)
   {
      super(endpoint);
      this.workingDir = workingDir;
      BufferedReader reader = null;

      try
      {
         File pointerFile = getPointerFile();
         reader = new BufferedReader(new FileReader(pointerFile));
         String filePointerInfo = IOUtils.toString(reader);

         // Parse the file pointer info string.
         String[] filePointerParts = filePointerInfo.split(BaseFilePointer.PART_DELIMITER);

         // Must consist of two parts, file and position.
         if (filePointerParts.length == 2)
         {
            String filePart = filePointerParts[0];
            String positionPart = filePointerParts[1];

            setCurrentPointer(filePart, Long.valueOf(positionPart));
         }
      }
      catch (IOException e)
      {
         throw new IllegalStateException(e);
      }
      finally
      {
         IOUtils.closeQuietly(reader);
      }
   }

   protected void doCommitPointer(File file, long position)
   {
      File pointerFile = getPointerFile();

      OutputStream out;
      try
      {
         out = new FileOutputStream(pointerFile);
      }
      catch (FileNotFoundException e)
      {
         throw new IllegalStateException(e);
      }

      try
      {
         String filePointerInfo = file.getAbsolutePath() + PART_DELIMITER + position;
         out.write(filePointerInfo.getBytes(POINTER_FILE_CHARSET));
         out.flush();
      }
      catch (Exception e)
      {
         throw new IllegalStateException(e);
      }
      finally
      {
         try
         {
            out.close();
         }
         catch(IOException e)
         {
            if (log.isWarnEnabled())
            {
               log.warn("", e);
            }
         }
      }
   }

   private File getPointerFile()
   {
      if (pointerFile != null)
      {
         return pointerFile;
      }

      for (File f : workingDir.listFiles())
      {
         if (f.getName().equals(FilePointerFactory.POINTER_FILE))
         {
            pointerFile = f;
            break;
         }
      }

      if (pointerFile == null)
      {
         pointerFile = new File(workingDir.getAbsolutePath() + File.separator + FilePointerFactory.POINTER_FILE);
         try
         {
            pointerFile.createNewFile();
         }
         catch (IOException e)
         {
            throw new IllegalStateException(e);
         }
      }

      return pointerFile;
   }
}
