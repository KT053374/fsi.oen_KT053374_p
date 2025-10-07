package com.cerner.fsi.oen.plugin.connection.file.poller;

import java.net.URI;
import java.net.URISyntaxException;

import com.cerner.fsi.oen.model.connection.ConnectionURIAssembler;

public class FileSystemPollerConnectionURIAssembler extends ConnectionURIAssembler<FileSystemPollerConnectionAdapterDescriptor>
{
   public static String SCHEME = "file";

   public FileSystemPollerConnectionURIAssembler(FileSystemPollerConnectionAdapterDescriptor descriptor)
   {
      super(descriptor);
   }

   @Override
   public URI assembleConnectionURI() throws URISyntaxException
   {
      return new URI(SCHEME + ":" + descriptor.getFilename());
   }

}
