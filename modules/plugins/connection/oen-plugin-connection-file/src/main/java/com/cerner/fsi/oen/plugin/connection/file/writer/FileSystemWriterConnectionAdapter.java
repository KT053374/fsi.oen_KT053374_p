package com.cerner.fsi.oen.plugin.connection.file.writer;

import java.io.File;

import com.cerner.fsi.oen.common.lock.OenLock;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter.ConnectionAdapterProfile.ConnectType;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionAdapter;
import com.cerner.fsi.oen.model.connection.transaction.TransactionAdapter;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.protocol.EofProtocol;
import com.cerner.fsi.oen.model.protocol.EolProtocol;
import com.cerner.fsi.oen.model.protocol.MllpProtocol;
import com.cerner.fsi.oen.plugin.connection.file.BaseFileSystemConnectionAdapter;
import com.cerner.fsi.oen.plugin.connection.file.FileSystemIterator;
import com.cerner.fsi.oen.plugin.connection.file.i18n.OenFileConnI18n;

@TypeDisplay(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.writer.display")
@TypeDescription(i18nClass = OenFileConnI18n.class, i18nKey = "oen.connection.properties.writer.description")
@ConnectionAdapterProfile(connectType = ConnectType.INITIATING, endpointTypes = DestinationEndpoint.class, defaultProtocol = EofProtocol.class, protocolTypes = {
      EolProtocol.class, EofProtocol.class, MllpProtocol.class }, acknowledgable = false, readable = false)
public class FileSystemWriterConnectionAdapter extends BaseFileSystemConnectionAdapter<FileSystemWriterConnectionProperties>
      implements TransactionalConnectionAdapter<FileSystemWriterConnectionProperties>, FileSystemWriterConnectionAdapterDescriptor
{
   public FileSystemWriterConnectionAdapter()
   {
   }

   public FileSystemWriterConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   protected FileSystemWriterConnectionProperties initConnectionProperties()
   {
      return new FileSystemWriterConnectionProperties();
   }

   @Override
   protected FileSystemWriterConnectionURIAssembler initConnectionURIAssembler()
   {
      return new FileSystemWriterConnectionURIAssembler(this);
   }

   @Override
   protected TransactionAdapter<?> initTransactionAdapter(OenLock connectionAdapterLock)
   {
      return new FileSystemWriterTransactionAdapter(this, connectionAdapterLock);
   }

   @Override
   protected void doActivate(FileSystemWriterConnectionProperties activeConnectionProperties) throws Exception
   {
      super.doActivate(activeConnectionProperties);

      final FileSystemWriter fileSystemWriter = (FileSystemWriter) fileSystemIterator;
      fileSystemWriter.setCreateOnNonexistence(isCreateOnNonexistence());
      fileSystemWriter.setIgnoreFileContension(isIgnoreFileContension());

      fileSystemIterator.init();
   }

   @Override
   protected FileSystemIterator createFileSystemIterator()
   {
      return new FileSystemWriter(endpoint);
   }

   @Override
   protected boolean isUseDaoFilePointerIfPossible()
   {
      return false;
   }

   @Override
   protected FileSystemWriterConnection createConnection(File file, long startPos)
   {
      return new FileSystemWriterConnection(file, startPos, filePointer, fileSystemIterator, this);
   }

   @Override
   public boolean isCreateOnNonexistence()
   {
      return getDescriptor().isCreateOnNonexistence();
   }

   @Override
   public boolean isAppend()
   {
      return getDescriptor().isAppend();
   }

   @Override
   public boolean isIgnoreFileContension()
   {
      return getDescriptor().isIgnoreFileContension();
   }

   @Override
   protected FileSystemWriterConnectionAdapterDescriptor getDescriptor()
   {
      return (FileSystemWriterConnectionAdapterDescriptor) super.getDescriptor();
   }
}
