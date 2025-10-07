package com.cerner.fsi.oen.test.recovery;

import org.junit.Before;

import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.connection.BaseConnectionAdapter;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;

public abstract class BaseErrorRecoveryTest
{
   protected OenContext oenContext;

   protected ComChannel comChannel;

   protected SourceEndpoint sourceEndpoint;

   protected BaseConnectionAdapter sourceConnectionAdapter;

   protected DestinationEndpoint destinationEndpoint;

   protected BaseConnectionAdapter destinationConnectionAdapter;

   @Before
   public void setUp() throws Exception
   {
      oenContext = OenContextTestHelper.getOenContext();

      sourceEndpoint = createSourceEndpoint();
      sourceConnectionAdapter = createSourceConnectionAdapter();

      comChannel = new ComChannelTestHelper.ComChannelBuilder().build();

      comChannel.addEndpoint(sourceEndpoint);
      comChannel.addEndpoint(destinationEndpoint);

      doSetUp();
   }

   protected abstract void doSetUp() throws Exception;

   protected abstract SourceEndpoint createSourceEndpoint();

   protected abstract BaseConnectionAdapter createSourceConnectionAdapter();

   protected abstract SourceEndpoint createDestinationEndpoint();

   protected abstract BaseConnectionAdapter createDestinationConnectionAdapter();
}
