package com.cerner.fsi.oen.test.core.util;

import java.util.Collection;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.WriteException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.message.WritableMessageContext;

public class OenCoreTestUtils
{
   private final OenContext oenContext;

   private final OenConfig oenConfig;

   public OenCoreTestUtils(OenContext oenContext, OenConfig oenConfig)
   {
      this.oenContext = oenContext;
      this.oenConfig = oenConfig;
   }

   public void mockWriteException(String endpointName) throws Exception
   {
      mockWriteException(endpointName, null, null);
   }

   @SuppressWarnings({ "unchecked", "rawtypes" })
   public void mockWriteException(String endpointName, Boolean asSource, Boolean asDestination) throws Exception
   {
      Endpoint endpoint = oenConfig.getEndpointConfig().get(oenContext.getName()).get(endpointName);

      final ConnectionAdapter<?> connAdapterSpy = Mockito.spy(endpoint.getConnectionAdapter());

      // First connection created will have a conversation that throws a write exception.
      Mockito.when(connAdapterSpy.prepareConnection()).thenAnswer(new Answer<Connection<?>>()
      {
         @Override
         public Connection<?> answer(InvocationOnMock invocation) throws Throwable
         {
            Connection<?> connection = (Connection<?>) invocation.callRealMethod();

            final Connection<?> connSpy = Mockito.spy(connection);
            Mockito.when(connSpy.connect()).thenAnswer(new Answer<Conversation<?>>()
            {
               @Override
               public Conversation<?> answer(InvocationOnMock invocation) throws Throwable
               {
                  Conversation<?> conversation = (Conversation<?>) invocation.callRealMethod();
                  Conversation<?> convSpy = Mockito.spy(conversation);
                  Mockito.doThrow(new WriteException(conversation)).when(convSpy).write(Mockito.any(WritableMessageContext.class));
                  return convSpy;
               }
            });
            return connSpy;
         }
         // But subsequent connections will not.
      }).thenCallRealMethod();

      // Be sure to return the mocked class rather than the proxy class of the mock itself.
      Mockito.doReturn(endpoint.getConnectionAdapter().getClass()).when(connAdapterSpy).getType();

      // Spy the endpoint and mock it so that it returns the connection spy.
      Endpoint endpointSpy = Mockito.spy(endpoint);
      Mockito.when(endpointSpy.getConnectionAdapter()).thenReturn((ConnectionAdapter) connAdapterSpy);

      // Set the spied endpoint on the connection spy.
      Mockito.when(connAdapterSpy.getEndpoint()).thenReturn(endpointSpy);

      // Replace the real endpoint with the spied endpoint.
      Collection<ComChannel> comChannels = endpoint.getRegisteredComChannels();
      for (ComChannel comChannel : comChannels)
      {
         if (asSource != null && asSource.equals(Boolean.TRUE))
         {
            comChannel.removeEndpoint((SourceEndpoint) endpoint);
            comChannel.addEndpoint((SourceEndpoint) endpointSpy);
         }
         if (asDestination != null && asDestination.equals(Boolean.TRUE))
         {
            comChannel.removeEndpoint((DestinationEndpoint) endpoint);
            comChannel.addEndpoint((DestinationEndpoint) endpointSpy);
         }
         if (asSource == null && asDestination == null)
         {
            if (endpoint instanceof SourceEndpoint)
            {
               comChannel.removeEndpoint((SourceEndpoint) endpoint);
               comChannel.addEndpoint((SourceEndpoint) endpointSpy);
            }
            if (endpoint instanceof DestinationEndpoint)
            {
               comChannel.removeEndpoint((DestinationEndpoint) endpoint);
               comChannel.addEndpoint((DestinationEndpoint) endpointSpy);
            }
         }
      }
   }
}
