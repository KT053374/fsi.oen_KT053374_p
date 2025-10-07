package com.cerner.fsi.oen.config.subscription;

import java.io.IOException;

import javax.xml.bind.JAXBException;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.config.BaseConfigTest;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.context.OenContextConfigTest;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
import com.cerner.fsi.oen.schema.config.OenDefaultConfig;
import com.cerner.fsi.oen.subscription.EventSubscriptionException;

public class OenDefaultSubscriptionsTest extends BaseConfigTest
{
   private OenDefaultConfig oenDefaultConfig;

   private OenContextConfig oenContextConfig;

   @Test
   public void testLoad() throws IOException, SAXException, JAXBException, EventSubscriptionException
   {
      OenContext oenContext = oenContextConfig.get(OenContextConfigTest.CONTEXT_NAME);

      oenDefaultConfig.load(oenContext);

      Assert.assertEquals(3, oenContext.getWorkManager().getAllWorkPools().size());

      OenEventSubscriptionRegistry subscriptionRegistry = oenDefaultConfig.getSubscriptionRegistry(oenContext.getName());
      Assert.assertEquals(1, subscriptionRegistry.getAllSubscriptions(true).size());
   }

   @Autowired
   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   @Autowired
   public void setOenDefaultSubscriptions(OenDefaultConfig oenDefaultSubscriptions)
   {
      this.oenDefaultConfig = oenDefaultSubscriptions;
   }
}
