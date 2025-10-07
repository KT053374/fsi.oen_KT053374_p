package com.cerner.fsi.oen.comserver;

import java.util.Collections;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.cerner.fsi.oen.config.NameableRegistry;
import com.cerner.fsi.oen.config.OenConfig;
import com.cerner.fsi.oen.config.comchannel.ComChannelConfig;
import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;
import com.cerner.fsi.oen.kernel.OenKernel;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.context.OenContextTestHelper;
import com.cerner.fsi.oen.model.work.OenWorkManager;
import com.cerner.fsi.oen.remote.RemotingManager;
import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
import com.cerner.fsi.oen.schema.xml.bind.config.ComChannelType;

public class OenComserverTest
{
   private static final OenContext testContext = OenContextTestHelper.getOenContext();

   private OenComserver oenComserver;

   private OenWorkManager workManager;

   private OenKernel oenKernel;

   private RemotingManager remotingManager;

   private ComChannelConfig comChannelConfig;

   private NameableRegistry<ComChannel, ComChannelDo, ComChannelType> nameableRegistry;

   private OenConfig oenConfig;

   private OenDefaultConfig oenDefaultConfig;

   @Before
   @SuppressWarnings("unchecked")
   public void setUp()
   {
      workManager = Mockito.mock(OenWorkManager.class);

      oenKernel = Mockito.mock(OenKernel.class);
      Mockito.when(oenKernel.getOenContext()).thenReturn(testContext);
      Mockito.when(oenKernel.getOenWorkManager()).thenReturn(workManager);

      remotingManager = Mockito.mock(RemotingManager.class);

      nameableRegistry = Mockito.mock(NameableRegistry.class);
      Mockito.when(nameableRegistry.getAllRegistered()).thenReturn(Collections.EMPTY_LIST);

      comChannelConfig = Mockito.mock(ComChannelConfig.class);
      Mockito.when(comChannelConfig.get(testContext.getName())).thenReturn(nameableRegistry);

      oenConfig = Mockito.mock(OenConfig.class);
      Mockito.when(oenConfig.getComChannelConfig()).thenReturn(comChannelConfig);

      oenDefaultConfig = Mockito.mock(OenDefaultConfig.class);

      oenComserver = new OenComserverImpl(oenKernel, remotingManager, oenConfig, oenDefaultConfig);
   }

   @Test
   public void testLifecycle() throws Exception
   {
      Assert.assertTrue(!oenComserver.isLoaded());
      Assert.assertTrue(!oenComserver.isStarted());
      Assert.assertTrue(oenComserver.isStopped());

      oenComserver.load();
      Assert.assertTrue(oenComserver.isLoaded());
      Assert.assertTrue(!oenComserver.isStarted());
      Assert.assertTrue(oenComserver.isStopped());

      oenComserver.start();
      Assert.assertTrue(oenComserver.isLoaded());
      Assert.assertTrue(oenComserver.isStarted());
      Assert.assertTrue(!oenComserver.isStopped());

      oenComserver.stop();
      Assert.assertTrue(oenComserver.isLoaded());
      Assert.assertTrue(oenComserver.isStopped());
      Assert.assertTrue(!oenComserver.isStarted());

      oenComserver.clear();
      Assert.assertTrue(!oenComserver.isLoaded());
   }

   @Test
   public void testErrorInLoadWhenCallingLoad() throws Exception
   {
      // Simulate error when loading configuration.
      Mockito.doThrow(new RuntimeException()).when(oenConfig).load(testContext.getName());

      boolean exceptionCaught = false;
      try
      {
         oenComserver.load();
      }
      catch (RuntimeException e)
      {
         exceptionCaught = true;
      }

      Assert.assertTrue(exceptionCaught);
      Assert.assertTrue(oenComserver.isError());

      Assert.assertTrue(!oenComserver.isLoading());
      Assert.assertTrue(!oenComserver.isLoaded());
      Assert.assertTrue(oenComserver.isStopped());

      // Try again, remove the error.
      Mockito.doNothing().when(oenConfig).load(testContext.getName());

      oenComserver.load();
      Assert.assertTrue(oenComserver.isLoaded());
      Assert.assertTrue(!oenComserver.isStarted());
      Assert.assertTrue(oenComserver.isStopped());

      Assert.assertTrue(!oenComserver.isError());
   }

   @Test
   public void testErrorInLoadWhenCallingStart() throws Exception
   {
      // Simulate error when loading configuration.
      Mockito.doThrow(new RuntimeException()).when(oenConfig).load(testContext.getName());

      boolean exceptionCaught = false;
      try
      {
         oenComserver.start();
      }
      catch (RuntimeException e)
      {
         exceptionCaught = true;
      }

      Assert.assertTrue(exceptionCaught);
      Assert.assertTrue(oenComserver.isError());

      Assert.assertTrue(!oenComserver.isLoaded());
      Assert.assertTrue(!oenComserver.isLoading());
      Assert.assertTrue(!oenComserver.isStarted());
      Assert.assertTrue(!oenComserver.isStarting());
      Assert.assertTrue(oenComserver.isStopped());

      // Try again, remove the error.
      Mockito.doNothing().when(oenConfig).load(testContext.getName());

      oenComserver.start();
      Assert.assertTrue(oenComserver.isLoaded());
      Assert.assertTrue(oenComserver.isStarted());
      Assert.assertTrue(!oenComserver.isStopped());

      Assert.assertTrue(!oenComserver.isError());
   }

   @Test
   public void testErrorInStartWhenCallingStart() throws Exception
   {
      // Simulate error when starting kernel.
      Mockito.doThrow(new RuntimeException()).when(oenKernel).start();

      boolean exceptionCaught = false;
      try
      {
         oenComserver.start();
      }
      catch (RuntimeException e)
      {
         exceptionCaught = true;
      }

      Assert.assertTrue(exceptionCaught);
      Assert.assertTrue(oenComserver.isError());

      Assert.assertTrue(oenComserver.isLoaded());
      Assert.assertTrue(!oenComserver.isLoading());
      Assert.assertTrue(!oenComserver.isStarted());
      Assert.assertTrue(!oenComserver.isStarting());
      Assert.assertTrue(oenComserver.isStopped());

      // Try again, remove the error.
      Mockito.doNothing().when(oenKernel).start();

      oenComserver.start();
      Assert.assertTrue(oenComserver.isLoaded());
      Assert.assertTrue(oenComserver.isStarted());
      Assert.assertTrue(!oenComserver.isStopped());

      Assert.assertTrue(!oenComserver.isError());
   }
}
