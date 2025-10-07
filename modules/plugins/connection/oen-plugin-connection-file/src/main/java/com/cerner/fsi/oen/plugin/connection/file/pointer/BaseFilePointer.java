package com.cerner.fsi.oen.plugin.connection.file.pointer;

import java.io.File;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.endpoint.Endpoint;

public abstract class BaseFilePointer implements FilePointer
{
   public static final String PART_DELIMITER = new String(new char[] { 1 }); // carriage return

   protected static final Logger log = LoggerFactory.getLogger(FilePointer.class);

   private final MultipleChannelContextsSupport<ChannelContext> channelContextsSupport;

   private final List<PointerChange> pointerChanges = new LinkedList<PointerChange>();

   private final Endpoint endpoint;

   private int totalChannelContexts;

   private File currentFile;

   private long currentPosition;

   public BaseFilePointer(Endpoint endpoint)
   {
      channelContextsSupport = new MultipleChannelContextsSupport<ChannelContext>(endpoint)
      {
         protected ChannelContext createChannelContext()
         {
            return new ChannelContext();
         }
      };
      this.endpoint = endpoint;
   }

   public void setPointer(File file, long pos)
   {
      pointerChanges.add(new PointerChange(file, pos));
   }

   public void commitPointer()
   {
      for (String channelName : channelContextsSupport.getChannelContextNames())
      {
         commitPointer(channelName);
      }
   }

   public void commitPointer(String channelName)
   {
      if (!channelContextsSupport.isChannelContextOpen(channelName))
      {
         throw new IllegalArgumentException();
      }

      // Get the first instance of a pointer change that hasn't been committed by the given channel.
      PointerChange pointerChange = null;
      Iterator<PointerChange> pointerChangeIt = pointerChanges.iterator();
      while (pointerChangeIt.hasNext())
      {
         PointerChange pc = pointerChangeIt.next();

         if (!pc.committedChannels.contains(channelName))
         {
            pointerChange = pc;
            break;
         }
      }

      if (pointerChange == null)
      {
         throw new IllegalStateException();
      }

      // Commit the given channel with the pointer.
      pointerChange.committedChannels.add(channelName);

      // If all channels have been committed with the pointer, then the pointer is fully committed.
      if (pointerChange.committedChannels.size() == totalChannelContexts)
      {
         if (log.isTraceEnabled())
         {
            log.trace("[file = " + pointerChange.file.getAbsolutePath() + ", position = " + pointerChange.pos + "]");
         }

         doCommitPointer(pointerChange.file, pointerChange.pos);
         setCurrentPointer(pointerChange.file, pointerChange.pos);

         // Remove the pointer change from the list.
         pointerChangeIt.remove();
      }
   }

   protected abstract void doCommitPointer(File file, long position);

   public void openChannelContexts()
   {
      channelContextsSupport.openChannelContexts();
      totalChannelContexts = channelContextsSupport.getChannelContextNames().size();
   }

   public void closeChannelContexts()
   {
      channelContextsSupport.closeChannelContexts();
   }

   public ChannelContext getContext(String channelName)
   {
      return channelContextsSupport.getContext(channelName);
   }

   public boolean isChannelContextOpen(String channelName)
   {
      return channelContextsSupport.isChannelContextOpen(channelName);
   }

   public Collection<String> getChannelContextNames()
   {
      return channelContextsSupport.getChannelContextNames();
   }

   public Collection<? extends ChannelContext> getChannelContexts()
   {
      return channelContextsSupport.getChannelContexts();
   }

   public File getFile()
   {
      return currentFile;
   }

   public long getPosition()
   {
      return currentPosition;
   }

   protected void setCurrentPointer(String file, long position)
   {
      setCurrentPointer(file != null ? new File(file) : null, position);
   }

   protected void setCurrentPointer(File file, long position)
   {
      this.currentFile = file;
      this.currentPosition = position;

      if (log.isDebugEnabled())
      {
         log.debug("[filePointer = " + this + "]");
      }
   }

   public Endpoint getEndpoint()
   {
      return endpoint;
   }

   private class PointerChange
   {
      File file;

      long pos;

      Set<String> committedChannels;

      PointerChange(File file, long pos)
      {
         this.file = file;
         this.pos = pos;
         committedChannels = new HashSet<String>(totalChannelContexts);
      }
   }

   public String toString()
   {
      return "[currentFile = " + currentFile + ", currentPosition = " + currentPosition + "]";
   }
}
