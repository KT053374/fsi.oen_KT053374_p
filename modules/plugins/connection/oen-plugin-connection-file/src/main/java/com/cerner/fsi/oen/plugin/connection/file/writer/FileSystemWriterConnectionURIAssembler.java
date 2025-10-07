package com.cerner.fsi.oen.plugin.connection.file.writer;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class FileSystemWriterConnectionURIAssembler extends ConnectionURIAssembler<FileSystemWriterConnectionAdapterDescriptor>
{
   public static String SCHEME = "file";

   public FileSystemWriterConnectionURIAssembler(FileSystemWriterConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      return new URI(SCHEME + ":" + descriptor.getFilename());
   }

}
