package com.cerner.fsi.oen.plugin.connection.file.writer;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.io.FilenameUtils;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemIterator;
import com.cerner.fsi.oen.plugin.connection.file.CreateFileException;
import com.cerner.fsi.oen.plugin.connection.file.FileContensionException;
import com.cerner.fsi.oen.plugin.connection.file.NoFileException;
import com.cerner.fsi.oen.plugin.connection.file.StartFileNotFoundException;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

public class FileSystemWriter extends BaseFileSystemIterator
{
   private static final Pattern numberPattern = Pattern.compile(".*?(#+).*");

   private boolean createOnNonexistence;

   private int numberRegionStartPos;

   private int numberRegionEndPosOffset;

   private int fileIterationCount;

   public FileSystemWriter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   public void init() throws StartFileNotFoundException
   {
      super.init();

      Matcher filePatternMatcher = numberPattern.matcher(filename);
      if (filePatternMatcher.matches())
      {
         int groupCount = filePatternMatcher.groupCount();

         // There should be only two groups (one group in addition to the "0 group" which denotes the entire match).
         if (groupCount > 1)
         {
            if (log.isWarnEnabled())
            {
               log.warn("oen.connection.file_system.err.multiple_number_pattern_groups", endpoint, filename);
            }
         }

         // Get the start and end positions of the last group containing the number pattern.
         numberRegionStartPos = filePatternMatcher.start(groupCount);
         numberRegionEndPosOffset = filePatternMatcher.end(groupCount);
      }
   }

   @Override
   protected void initStartFile(File startFile) throws StartFileNotFoundException
   {
      if (startFile == null)
      {
         return;
      }

      if (!startFile.exists())
      {
         throw new StartFileNotFoundException(OenFileConnI18n.get("oen.connection.file_system.err.start_file_not_found", endpoint,
               startFile), endpoint);
      }

      Matcher filePatternMatcher = numberPattern.matcher(name);
      if (filePatternMatcher.matches())
      {
         int groupCount = filePatternMatcher.groupCount();

         // There should be only two groups (one group in addition to the "0 group" which denotes the entire match).
         if (groupCount > 1)
         {
            if (log.isWarnEnabled())
            {
               log.warn("oen.connection.file_system.err.multiple_number_pattern_groups", endpoint, filename);
            }
         }

         StringBuilder filenameBuilder = new StringBuilder(name.length());

         int numberRegionStartPos = filePatternMatcher.start(groupCount);
         int numberRegionEndPosOffset = filePatternMatcher.end(groupCount);

         if (numberRegionStartPos > 0)
         {
            filenameBuilder.append(Pattern.quote(name.substring(0, numberRegionStartPos)));
         }

         int minPaddingWidth = numberRegionEndPosOffset - numberRegionStartPos;
         for (int i = 0; i < minPaddingWidth; i++)
         {
            if (i == 0)
               filenameBuilder.append("(");

            filenameBuilder.append("\\d");

            if (i == minPaddingWidth - 1)
               filenameBuilder.append(")");
         }

         filenameBuilder.append(Pattern.quote(name.substring(numberRegionEndPosOffset)));

         Pattern fileNumberPattern = Pattern.compile(filenameBuilder.toString());

         String startFileName = FilenameUtils.getName(startFile.getAbsolutePath());

         // If the start file name matches the name pattern, derive the current file iteration count from the start file name
         // using the name pattern as a template.
         Matcher startFilePathMatcher = fileNumberPattern.matcher(startFileName);
         if (startFilePathMatcher.matches())
         {
            groupCount = startFilePathMatcher.groupCount();

            // There should be only two groups (one group in addition to the "0 group" which denotes the entire match).
            if (groupCount > 1)
            {
               if (log.isWarnEnabled())
               {
                  log.warn("oen.connection.file_system.err.multiple_number_pattern_groups", endpoint, filename);
               }
            }

            fileIterationCount = Integer.valueOf(startFilePathMatcher.group(groupCount));
         }
      }
   }

   @Override
   public File nextFile() throws FileContensionException, NoFileException, CreateFileException, InterruptedException
   {
      fileIterationCount++;

      final String filename = applyFilenamePattern();

      File file = new File(filename);

      if (!acquireFile(file, createOnNonexistence))
      {
         throw new NoFileException(OenFileConnI18n.get("oen.connection.file_system.err.do_connect.no_file", endpoint, filename),
               endpoint);
      }

      return file;
   }

   private String applyFilenamePattern()
   {
      if (numberRegionEndPosOffset == 0)
      {
         return filename;
      }

      StringBuilder filenameBuilder = new StringBuilder(filename.length());

      if (numberRegionStartPos > 0)
      {
         filenameBuilder.append(filename.substring(0, numberRegionStartPos));
      }

      int minPaddingWidth = numberRegionEndPosOffset - numberRegionStartPos;

      filenameBuilder.append(String.format("%0" + minPaddingWidth + "d", fileIterationCount));
      filenameBuilder.append(filename.substring(numberRegionEndPosOffset));

      return filenameBuilder.toString();
   }

   public boolean isCreateOnNonexistence()
   {
      return createOnNonexistence;
   }

   public void setCreateOnNonexistence(boolean createOnNonexistence)
   {
      this.createOnNonexistence = createOnNonexistence;
   }

   protected static void clearUseEntries()
   {
      BaseFileSystemIterator.clearUseEntries();
   }
}
