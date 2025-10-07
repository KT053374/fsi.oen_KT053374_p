package com.cerner.fsi.oen.plugin.connection.socket;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import javax.net.SocketFactory;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@RunWith(MockitoJUnitRunner.class)
public class SocketConnectionAdapterTest extends SocketConnectionAdapter
{
   @Mock
   private SocketFactory mockSocketFactory;
   @Mock
   private Socket mockSocket;
   private SocketConnectionAdapter socketConnectionAdapter;

   @Before
   public void setUp() throws IOException
   {
      socketConnectionAdapter = new SocketConnectionAdapter()
      {
         @Override
         protected SocketFactory createDefaultFactory()
         {
            socketFactory = mockSocketFactory;
            return socketFactory;
         }

         @Override
         public boolean isActive()
         {
            return true;
         }
      };
      socketConnectionAdapter.createDefaultFactory();
      when(mockSocketFactory.createSocket()).thenReturn(mockSocket);
   }

   @Test
   public void testSocketExceptionSocketClose() throws Exception
   {
      doThrow(new SocketException()).when(mockSocket).setReuseAddress(false);
      try
      {
         socketConnectionAdapter.doPrepareConnection();
      }
      catch (SocketException e)
      {
         verify(mockSocket, times(1)).close();
      }
   }

   @Test
   public void testSocketNotClosed() throws Exception
   {
      try
      {
         socketConnectionAdapter.doPrepareConnection();
      }
      catch (NullPointerException e)
      {
         verify(mockSocket, times(0)).close();
      }
   }
}
