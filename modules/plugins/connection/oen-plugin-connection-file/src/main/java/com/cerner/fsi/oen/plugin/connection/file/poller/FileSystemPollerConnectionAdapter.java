package com.cerner.fsi.oen.plugin.connection.file.poller;

import java.io.File;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.protocol.EofProtocol;
import com.cerner.fsi.oen.model.protocol.EolProtocol;
import com.cerner.fsi.oen.model.protocol.MllpProtocol;
import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionAdapter;
import com.cerner.fsi.oen.plugin.connection.file.FileSystemIterator;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

@TypeDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.poller.display")
@TypeDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.poller.description")
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, endpointTypes = SourceEndpoint.class, defaultProtocol = EofProtocol.class, protocolTypes = {
      EolProtocol.class, EofProtocol.class, MllpProtocol.class }, acknowledgable = false, writable = false)
public class FileSystemPollerConnectionAdapter extends BaseFileSystemConnectionAdapter<FileSystemPollerConnectionProperties>
      implements FileSystemPollerConnectionAdapterDescriptor
{
   public FileSystemPollerConnectionAdapter()
   {
   }

   public FileSystemPollerConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected FileSystemPollerConnectionProperties initConnectionProperties()
   {
      return new FileSystemPollerConnectionProperties();
   }

   @Override
   protected FileSystemPollerConnectionURIAssembler initConnectionURIAssembler()
   {
      return new FileSystemPollerConnectionURIAssembler(this);
   }

   @Override
   protected TransactionAdapter<?> initTransactionAdapter(OenLock connectionAdapterLock)
   {
      return new FileSystemPollerTransactionAdapter(this, connectionAdapterLock);
   }

   @Override
   protected void doActivate(FileSystemPollerConnectionProperties activeConnectionProperties) throws Exception
   {
      super.doActivate(activeConnectionProperties);

      final FileSystemPoller fileSystemPoller = (FileSystemPoller) fileSystemIterator;
      fileSystemPoller.setSleepTime(getSleepTime());
      fileSystemPoller.setWaitForFiles(isWaitForFiles());

      fileSystemPoller.init();
   }

   @Override
   protected FileSystemIterator createFileSystemIterator()
   {
      return new FileSystemPoller(endpoint);
   }

   @Override
   protected boolean isUseDaoFilePointerIfPossible()
   {
      return true;
   }

   @Override
   protected FileSystemPollerConnection createConnection(File file, long startPos)
   {
      return new FileSystemPollerConnection(file, startPos, filePointer, fileSystemIterator, this);
   }

   @Override
   public boolean isDeleteOnClose()
   {
      return getDescriptor().isDeleteOnClose();
   }

   @Override
   public long getSleepTime()
   {
      return getDescriptor().getSleepTime();
   }

   @Override
   public boolean isWaitForFiles()
   {
      return getDescriptor().isWaitForFiles();
   }

   @Override
   protected FileSystemPollerConnectionAdapterDescriptor getDescriptor()
   {
      return (FileSystemPollerConnectionAdapterDescriptor) super.getDescriptor();
   }
}
