package com.cerner.fsi.oen.model.endpoint;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
import com.cerner.fsi.oen.model.connection.Connection;
import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.noop.NoOpConnectionAdapter;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.context.TestOenContext;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.protocol.Protocol;

public class EndpointTestHelper
{
   public static String DEFAULT_TEST_ENDPOINT_NAME = "testEndpoint";

   public static int createCount = 1;

   private abstract static class BaseEndpointBuilder<B extends BaseEndpointBuilder<B>>
   {
      protected OenContext oenContext;

      protected String contextName;

      protected String endpointName;

      protected Protocol protocol;

      protected ConnectionAdapter<?> connectionAdapter;

      protected boolean mockConnector = true;

      public B contextName(String contextName)
      {
         this.contextName = contextName;
         return self();
      }

      public B endpointName(String endpointName)
      {
         this.endpointName = endpointName;
         return self();
      }

      public B protocol(Protocol protocol)
      {
         this.protocol = protocol;
         return self();
      }

      public B connectionAdapter(ConnectionAdapter<?> connectionAdapter)
      {
         this.connectionAdapter = connectionAdapter;
         return self();
      }

      public B mockConnector(boolean mockConnector)
      {
         this.mockConnector = mockConnector;
         return self();
      }

      public B oenContext(OenContext oenContext)
      {
         this.oenContext = oenContext;
         return self();
      }

      protected abstract B self();

      public Endpoint build()
      {
         if (oenContext == null)
         {
            final String contextName = this.contextName != null ? this.contextName : TestOenContext.DEFAULT_TEST_CONTEXT_NAME;
            oenContext = OenContextTestHelper.getOenContext(contextName);
         }

         BaseEndpoint endpoint = createEndpoint(oenContext);

         final String endpointName = this.endpointName != null ? this.endpointName : DEFAULT_TEST_ENDPOINT_NAME + createCount;
         endpoint.setName(endpointName);

         // Spy the endpoint so that mock shims (such as a mock Connector) can be attached.
         endpoint = Mockito.spy(endpoint);

         if (mockConnector)
         {
            // Use a mock connector so that endpoint activation does not actually start a connector
            // with real threads.
            final BaseEndpoint finalEndpoint = endpoint;
            Mockito.when(endpoint.initConnector()).thenAnswer(new Answer<Connector>()
            {
               @Override
               public Connector answer(InvocationOnMock invocation) throws Throwable
               {
                  Connector connector = finalEndpoint.isSource() ? new SourceConnector((SourceEndpoint) finalEndpoint)
                        : new DestinationConnector(finalEndpoint);

                  connector = Mockito.spy(connector);
                  Mockito.doNothing().when(connector).activate();
                  Mockito.doNothing().when(connector).inactivate();
                  Mockito.doNothing().when(connector).run();

                  return connector;
               }
            });
         }

         final ConnectionAdapter<?> connectionAdapter;
         if (this.connectionAdapter != null)
         {
            connectionAdapter = this.connectionAdapter;
         }
         else
         {
            connectionAdapter = createTestConnectionAdapter(endpoint);
         }

         connectionAdapter.setEndpoint(endpoint);
         endpoint.setConnectionAdapter(connectionAdapter);

         endpoint.setProtocol(protocol);

         try
         {
            endpoint.init();
         }
         catch (Exception e)
         {
            throw new RuntimeException(e);
         }

         createCount++;

         return endpoint;
      }

      protected abstract BaseEndpoint createEndpoint(OenContext testContext);
   }

   public static class SourceEndpointBuilder extends BaseEndpointBuilder<SourceEndpointBuilder>
   {
      @Override
      protected SourceEndpointBuilder self()
      {
         return this;
      }

      @Override
      public SourceEndpoint build()
      {
         return (SourceEndpoint) super.build();
      }

      @Override
      protected SourceEndpointImpl createEndpoint(OenContext testContext)
      {
         return new SourceEndpointImpl(testContext);
      }
   }

   public static class DestinationEndpointBuilder extends BaseEndpointBuilder<DestinationEndpointBuilder>
   {
      @Override
      protected DestinationEndpointBuilder self()
      {
         return this;
      }

      @Override
      public DestinationEndpoint build()
      {
         return (DestinationEndpoint) super.build();
      }

      @Override
      protected DestinationEndpointImpl createEndpoint(OenContext testContext)
      {
         return new DestinationEndpointImpl(testContext);
      }
   }

   private static ConnectionAdapter<?> createTestConnectionAdapter(Endpoint endpoint)
   {
      ConnectionAdapter<?> connectionAdapter = Mockito.spy(new NoOpConnectionAdapter(endpoint));
      Mockito.doReturn(NoOpConnectionAdapter.class).when(connectionAdapter).getType();
      return connectionAdapter;
   }

   public static void register(Endpoint endpoint, ComChannel comChannel)
   {
      comChannel.addEndpoint(endpoint);

      if (!endpoint.getRegisteredComChannels().contains(comChannel))
      {
         endpoint.register(comChannel);
      }
   }

   public static void activate(Endpoint endpoint)
   {
      try
      {
         endpoint.activate();

         if (endpoint.getConnectionAdapter() != null)
         {
            try
            {
               endpoint.getConnectionAdapter().activate();
            }
            catch (ActivateConnectionAdapterException e)
            {
               throw new RuntimeException(e);
            }
         }
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         throw new RuntimeException(e);
      }
   }

   public static Conversation<?> connect(ConnectionAdapter<?> connectionAdapter)
   {
      Conversation<?> conversation;
      try
      {
         Connection<?> connection = connectionAdapter.acquireConnection();
         conversation = connection.connect();

         conversation.open();
      }
      catch (InterruptedException e)
      {
         Thread.currentThread().interrupt();
         throw new RuntimeException(e);
      }
      catch (BaseEndpointLevelException e)
      {
         throw new RuntimeException(e);
      }

      return conversation;
   }
}
