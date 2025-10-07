package com.cerner.fsi.oen.plugin.connection.socket;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import javax.net.ServerSocketFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@RunWith(MockitoJUnitRunner.class)
public class ServerSocketConnectionAdapterTest
{
   @Mock
   private ServerSocketFactory mockSocketFactory;
   @Mock
   private ServerSocket mockServerSocket;
   @Mock
   private Socket mockSocket;
   private ServerSocketConnectionAdapter serverSocketConnectionAdapter;

   @Before
   public void setUp() throws IOException
   {
      serverSocketConnectionAdapter = new ServerSocketConnectionAdapter()
      {
         @Override
         public boolean isActive()
         {
            socketFactory = mockSocketFactory;
            return true;
         }
      };
      when(mockSocketFactory.createServerSocket()).thenReturn(mockServerSocket);
      when(mockServerSocket.accept()).thenReturn(mockSocket);
   }

   @Test
   public void testDoPrepareConnectionSocketClosed() throws Exception
   {
      doThrow(new SocketException()).when(mockSocket).setReuseAddress(false);
      try
      {
         serverSocketConnectionAdapter.doPrepareConnection();
      }
      catch (SocketException e)
      {
         verify(mockSocket, times(1)).close();
      }
   }

   @Test
   public void testDoPrepareConnectionSocketNotClosed() throws Exception
   {
      try
      {
         serverSocketConnectionAdapter.doPrepareConnection();
      }
      catch (NullPointerException e)
      {
         verify(mockSocket, times(0)).close();
      }
   }
}
