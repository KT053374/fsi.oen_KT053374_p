package com.cerner.fsi.oen.kernel;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/internal/oen-kernel-test.xml")
public class OenKernelTest
{
   private OenKernel oenKernel;

   @Test
   public void testStartAndStop() throws Exception
   {
      oenKernel.addComChannel(new ComChannelTestHelper.ComChannelBuilder().build());
      oenKernel.addComChannel(new ComChannelTestHelper.ComChannelBuilder().build());

      oenKernel.start();
      Assert.assertTrue(oenKernel.isStarted());

      oenKernel.stop();
      Assert.assertTrue(!oenKernel.isStarted());

      oenKernel.clearComChannels();
   }

   @Autowired
   public void setOenKernel(OenKernel oenKernel)
   {
      this.oenKernel = oenKernel;
   }
}
