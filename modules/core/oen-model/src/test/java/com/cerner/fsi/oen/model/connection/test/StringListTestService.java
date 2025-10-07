package com.cerner.fsi.oen.model.connection.test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

import com.cerner.fsi.oen.common.state.Disposable;
import com.cerner.fsi.oen.common.util.ThreadPauser;

public class StringListTestService implements Disposable
{
   private final LinkedBlockingQueue<StringListTestPipe> testPipes = new LinkedBlockingQueue<StringListTestPipe>();

   private final ConcurrentHashMap<Integer, StringListTestPipe> allTestPipes = new ConcurrentHashMap<Integer, StringListTestPipe>();

   private volatile boolean disposed;

   private volatile Thread acceptThread;

   public StringListTestPipe createTestPipe(int connectionId)
   {
      StringListTestPipe newPipe = new StringListTestPipe(connectionId);

      if (null != allTestPipes.putIfAbsent(connectionId, newPipe))
      {
         throw new IllegalArgumentException("test pipe with id " + connectionId + " already exists.");
      }

      testPipes.add(newPipe);
      return newPipe;
   }

   public StringListTestPipe acceptTestPipe()
   {
      try
      {
         acceptThread = Thread.currentThread();

         return testPipes.take();
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         return null;
      }
      finally
      {
         acceptThread = null;
      }
   }

   @Override
   public void dispose() throws Exception
   {
      if (disposed)
         return;

      testPipes.clear();

      Thread acceptThread = this.acceptThread;
      if (acceptThread != null)
         acceptThread.interrupt();

      disposed = true;
   }

   @Override
   public boolean isDisposed()
   {
      return disposed;
   }

   public StringListTestPipe getTestPipe(int connectionId)
   {
      return allTestPipes.get(connectionId);
   }

   public static class StringListTestPipe
   {
      public final int id;

      public final ReaderPipe readerPipe = new ReaderPipe();
      public final WriterPipe writerPipe = new WriterPipe();

      public StringListTestPipe(int id)
      {
         this.id = id;
      }

      public void connect() throws IOException
      {
         readerPipe.connect();
         writerPipe.connect();
      }

      public void close() throws IOException
      {
         readerPipe.close();
         writerPipe.close();
      }

      public void closeExternal() throws IOException
      {
         readerPipe.closeExternal();
         writerPipe.closeExternal();
      }

      public boolean waitForConnection(long timeout) throws InterruptedException
      {
         return readerPipe.waitForConnection(timeout) && writerPipe.waitForConnection(timeout);
      }

      public static abstract class Pipe
      {
         protected PipedInputStream sink;
         protected PipedOutputStream source;

         private volatile boolean connected;

         public Pipe()
         {
            sink = new PipedInputStream();
            source = new PipedOutputStream();
         }

         public PipedInputStream getSink()
         {
            return sink;
         }

         public PipedOutputStream getSource()
         {
            return source;
         }

         public synchronized void connect() throws IOException
         {
            boolean connected = this.connected;
            if (!connected)
            {
               sink.connect(source);
               this.connected = true;
               notifyAll();
            }
         }

         public boolean waitForConnection(long timeout) throws InterruptedException
         {
            return new ThreadPauser.ObjectMonitorThreadPauser(this)
            {
               @Override
               protected boolean wakeupCondition()
               {
                  return connected;
               }
            }.pause(timeout);
         }

         public abstract void close() throws IOException;

         public abstract void closeExternal() throws IOException;
      }

      public static class ReaderPipe extends Pipe
      {
         @Override
         public void close() throws IOException
         {
            sink.close();
         }

         public OutputStream getExternalSource()
         {
            return source;
         }

         @Override
         public void closeExternal() throws IOException
         {
            source.close();
         }
      }

      public static class WriterPipe extends Pipe
      {
         @Override
         public void close() throws IOException
         {
            source.close();
         }

         public InputStream getExternalSink()
         {
            return sink;
         }

         @Override
         public void closeExternal() throws IOException
         {
            sink.close();
         }
      }

   }
}