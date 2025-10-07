package com.cerner.fsi.oen.config.comchannel;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;

import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.config.BaseSubscribableContextualConfigTest;
import com.cerner.fsi.oen.config.dao.comchannel.ComChannelDao;
import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;
import com.cerner.fsi.oen.config.endpoint.EndpointConfig;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelImpl;
import com.cerner.fsi.oen.model.comchannel.ComChannelProperties;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;
import com.cerner.fsi.oen.model.connection.test.StringListTestConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.BaseEndpoint;
import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.model.event.test.ChannelTestEvent;
import com.cerner.fsi.oen.model.event.test.MockEvent;
import com.cerner.fsi.oen.model.protocol.test.SimpleTestProtocol;
import com.cerner.fsi.oen.model.router.Router;
import com.cerner.fsi.oen.model.router.RouterProperties;
import com.cerner.fsi.oen.model.router.test.SimpleTestRouter;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.ComChannelType;

public class ComChannelConfigTest extends BaseSubscribableContextualConfigTest<ComChannel, ComChannelDo, ComChannelType>
{
   private static final String PROPERTY_NAME_MESSAGE_QUEUE_SIZE = "maxWaitingMessages";

   private static final String PROPERTY_NAME_MAX_ACTIVE_MESSAGES = "maxActiveMessages";

   private static final String PROPERTY_NAME_DEFAULT_ROUTE_SCRIPT = "defaultRouteScript";

   private static final String PROPERTY_NAME_TRANSACTION_TIMEOUT = "transactionTimeout";

   private static final String COMCHANNEL_NAME = "testComChannel";

   private static final String PROPERTY_VALUE_DESCRIPTION = "This is a test ComChannel.";

   private static final int PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE = 99;

   private static final int PROPERTY_VALUE_TRANSACTION_TIMEOUT = 999;

   private static final int PROPERTY_VALUE_MAX_ACTIVE_MESSAGES = 88;

   private static final String PROPERTY_VALUE_DEFAULT_ROUTE_SCRIPT = "testRouteScript";

   private ComChannelConfig comChannelConfig;

   private ComChannelDao comChannelDao;

   private EndpointConfig endpointConfig;

   @Override
   public void setUp()
   {
      super.setUp();

      endpointConfig.clear();
      endpointConfig.load(testContext);
   }

   @Override
   protected String getTestObjectName()
   {
      return COMCHANNEL_NAME;
   }

   @Override
   protected ComChannelConfig getNameableConfig()
   {
      return comChannelConfig;
   }

   @Override
   protected ComChannelDao getNameableDao()
   {
      return comChannelDao;
   }

   @Override
   protected ComChannel doSimpleCreate()
   {
      return comChannelConfig.create(COMCHANNEL_NAME, null, null, false, null, null, null, testContext);
   }

   @Override
   protected ComChannel newTestNameable()
   {
      ComChannelImpl comChannel = (ComChannelImpl) new ComChannelTestHelper.ComChannelBuilder().build();
      Router<?> router = new SimpleTestRouter(comChannel);

      comChannel.setDescription(PROPERTY_VALUE_DESCRIPTION);
      comChannel.setRouter(router);

      ComChannelProperties comChannelProperties = comChannel.getComChannelProperties();
      comChannelProperties.setMaxWaitingMessages(PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE);
      comChannel.setComChannelProperties(comChannelProperties);

      RouterProperties routerProperties = router.getRouterProperties();
      routerProperties.setDefaultRouteScript(PROPERTY_VALUE_DEFAULT_ROUTE_SCRIPT);
      router.setRouterProperties(routerProperties);

      return comChannel;
   }

   @Override
   protected MockEvent newTestEvent(String prop)
   {
      MockEvent event = new ChannelTestEvent(testContext);
      event.setProp(prop);
      return event;
   }

   @Override
   protected void assertToDataObject(ComChannel comChannel, ComChannelDo comChannelDo)
   {
      Assert.assertEquals(comChannel.getName(), comChannelDo.getName());
      Assert.assertEquals(comChannel.getDescription(), comChannelDo.getDescription());
      Assert.assertNotNull(comChannelDo.getComChannelProperties());
      Assert.assertEquals(
            comChannel.getComChannelProperties().getMaxWaitingMessages(),
            Integer.valueOf(comChannelDo.getComChannelProperties().getProperties().get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE).getValue())
                  .intValue());

      Assert.assertEquals(classMappings.get(SimpleTestRouter.class), comChannelDo.getRouterType());
      Assert.assertNotNull(comChannelDo.getRouterProperties());
      Assert.assertEquals(comChannel.getRouter().getRouterProperties().getDefaultRouteScript(), comChannelDo.getRouterProperties()
            .getProperties()
            .get(PROPERTY_NAME_DEFAULT_ROUTE_SCRIPT)
            .getValue());
   }

   @Override
   protected void assertToXmlObject(ComChannel comChannel, ComChannelType comChannelType)
   {
      Assert.assertEquals(comChannel.getName(), comChannelType.getName());
      Assert.assertEquals(comChannel.getDescription(), comChannelType.getDescription());
      Assert.assertNotNull(comChannelType.getComChannelProperties());
      Assert.assertEquals(
            comChannel.getComChannelProperties().getMaxWaitingMessages(),
            Integer.valueOf(
                  XmlSchemaUtils.propertiesToMap(comChannelType.getComChannelProperties()).get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE))
                  .intValue());

      Assert.assertNotNull(comChannelType.getRouter());
      Assert.assertEquals(classMappings.get(SimpleTestRouter.class), comChannelType.getRouter().getType());
      Assert.assertNotNull(comChannelType.getRouter().getRouterProperties());
      Assert.assertEquals(comChannel.getRouter().getRouterProperties().getDefaultRouteScript(),
            XmlSchemaUtils.propertiesToMap(comChannelType.getRouter().getRouterProperties())
                  .get(PROPERTY_NAME_DEFAULT_ROUTE_SCRIPT));
   }

   @Override
   protected void doSave(ComChannel comChannel)
   {
      final Map<String, String> emptyProps = new HashMap<String, String>(0);

      SourceEndpoint sourceEndpoint1 = (SourceEndpoint) endpointConfig.create("sourceEndpoint1", SimpleTestProtocol.class,
            emptyProps, StringListTestConnectionAdapter.class, emptyProps, true, false, emptyProps, testContext);

      endpointConfig.get(testContext).registerNew(sourceEndpoint1);

      DestinationEndpoint destinationEndpoint1 = (DestinationEndpoint) endpointConfig.create("destinationEndpoint1",
            SimpleTestProtocol.class, emptyProps, StringListTestConnectionAdapter.class, emptyProps, false, true, emptyProps,
            testContext);
      endpointConfig.get(testContext).registerNew(destinationEndpoint1);

      // Non-dedicated endpoint.
      DestinationEndpoint destinationEndpoint2 = (DestinationEndpoint) endpointConfig.create("destinationEndpoint2",
            SimpleTestProtocol.class, emptyProps, StringListTestConnectionAdapter.class, emptyProps, false, true, emptyProps,
            testContext);
      ((BaseEndpoint) destinationEndpoint2).setDedicated(false);
      endpointConfig.get(testContext).registerNew(destinationEndpoint2);

      comChannel.addEndpoint(sourceEndpoint1);
      comChannel.addEndpoint(destinationEndpoint1);
      comChannel.addEndpoint(destinationEndpoint2);

      ComChannelProperties comChannelProperties = comChannel.getComChannelProperties();
      comChannelProperties.setTransactionTimeout(PROPERTY_VALUE_TRANSACTION_TIMEOUT);
      comChannelProperties.setMaxActiveMessages(PROPERTY_VALUE_MAX_ACTIVE_MESSAGES);
      comChannel.setComChannelProperties(comChannelProperties);
      incrementChangedPropertiesCount(2);

      super.doSave(comChannel);
   }

   @Override
   protected void assertSave(ComChannel savedComChannel, ComChannel loadedComChannel)
   {
      int count;

      count = jdbcCount("select * from si_oen_comchannel");
      Assert.assertEquals(1, count);

      count = jdbcCount("select * from si_oen_chann_endpoint_r");
      Assert.assertEquals(3, count);

      // Description is unvalued.
      Assert.assertEquals(
            null,
            jdbcQuery("select * from si_oen_comchannel where si_oen_comchannel_id = ?", savedComChannel.getId()).get(0).get(
                  "DESCRIPTION"));

      // Property was not saved because it was a default value.
      count = jdbcCount("select * from si_oen_property where property_name = ?", PROPERTY_NAME_MESSAGE_QUEUE_SIZE);
      Assert.assertEquals(0, count);

      // Properties were saved because they were changed from default.
      Assert.assertEquals(
            PROPERTY_VALUE_TRANSACTION_TIMEOUT,
            Integer.valueOf(
                  (String) jdbcQuery("select property_value_txt from si_oen_property where property_name = ?",
                        PROPERTY_NAME_TRANSACTION_TIMEOUT).get(0).get("PROPERTY_VALUE_TXT")).intValue());
      Assert.assertEquals(
            PROPERTY_VALUE_MAX_ACTIVE_MESSAGES,
            Integer.valueOf(
                  (String) jdbcQuery("select property_value_txt from si_oen_property where property_name = ?",
                        PROPERTY_NAME_MAX_ACTIVE_MESSAGES).get(0).get("PROPERTY_VALUE_TXT")).intValue());

      super.assertSave(savedComChannel, loadedComChannel);
   }

   @Override
   protected void doUpdate(ComChannel comChannel)
   {
      final Map<String, String> emptyProps = new HashMap<String, String>(0);

      // And a fourth endpoint.
      SourceEndpoint sourceEndpoint2 = (SourceEndpoint) endpointConfig.create("sourceEndpoint2", SimpleTestProtocol.class,
            emptyProps, StringListTestConnectionAdapter.class, emptyProps, true, false, emptyProps, testContext);
      endpointConfig.get(testContext).registerNew(sourceEndpoint2);
      endpointConfig.get(testContext).save(sourceEndpoint2);
      comChannel.addEndpoint(sourceEndpoint2);

      // Set description.
      ((ComChannelImpl) comChannel).setDescription(PROPERTY_VALUE_DESCRIPTION);

      // Change a property that was not saved before because it was a default value.
      ComChannelProperties comChannelProperties = comChannel.getComChannelProperties();
      comChannelProperties.setMaxWaitingMessages(PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE);
      incrementChangedPropertiesCount(1);

      // Change a property that was saved before because it was not defaulted.
      comChannelProperties.setTransactionTimeout(1 + PROPERTY_VALUE_TRANSACTION_TIMEOUT);

      // Change a property that was saved before back to the default.
      comChannelProperties.setMaxActiveMessages(ComChannelProperties.DEFAULT_MAX_ACTIVE_MESSAGES);

      // Set modified properties.
      comChannel.setComChannelProperties(comChannelProperties);

      // Associate a router.
      final Router<?> router = new SimpleTestRouter(comChannel);
      ((ComChannelImpl) comChannel).setRouter(router);

      super.doUpdate(comChannel);
   }

   @Override
   protected void assertUpdate(ComChannel updatedComChannel, ComChannel loadedComChannel)
   {
      int count;

      // The existing comchannel was modified so a new channel was not inserted.
      count = jdbcCount("select * from si_oen_comchannel");
      Assert.assertEquals(1, count);

      count = jdbcCount("select * from si_oen_chann_endpoint_r");
      Assert.assertEquals(4, count);

      // Description was updated.
      Assert.assertEquals(
            PROPERTY_VALUE_DESCRIPTION,
            jdbcQuery("select * from si_oen_comchannel where si_oen_comchannel_id = ?", updatedComChannel.getId()).get(0).get(
                  "DESCRIPTION"));

      // Properties were updated.
      // New property.
      Assert.assertEquals(
            PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE,
            Integer.valueOf(
                  (String) jdbcQuery("select property_value_txt from si_oen_property where property_name = ?",
                        PROPERTY_NAME_MESSAGE_QUEUE_SIZE).get(0).get("PROPERTY_VALUE_TXT")).intValue());
      // Changed property (back to default).
      Assert.assertEquals(
            ComChannelProperties.DEFAULT_MAX_ACTIVE_MESSAGES,
            Integer.valueOf(
                  (String) jdbcQuery("select property_value_txt from si_oen_property where property_name = ?",
                        PROPERTY_NAME_MAX_ACTIVE_MESSAGES).get(0).get("PROPERTY_VALUE_TXT")).intValue());
      // Changed property.
      Assert.assertEquals(
            1 + PROPERTY_VALUE_TRANSACTION_TIMEOUT,
            Integer.valueOf(
                  (String) jdbcQuery("select property_value_txt from si_oen_property where property_name = ?",
                        PROPERTY_NAME_TRANSACTION_TIMEOUT).get(0).get("PROPERTY_VALUE_TXT")).intValue());

      super.assertUpdate(updatedComChannel, loadedComChannel);
   }

   @Override
   protected void assertDelete()
   {
      Assert.assertEquals(0, jdbcCount("select * from si_oen_comchannel"));

      // Deleting the comchannel deletes all of its associations to the endpoints.
      Assert.assertEquals(0, jdbcCount("select * from si_oen_chann_endpoint_r"));

      // It also deletes the dedicated endpoints.
      Assert.assertEquals(1, jdbcCount("select * from si_oen_endpoint"));

      super.assertDelete();
   }

   @Autowired
   public void setComChannelConfig(ComChannelConfig comChannelConfig)
   {
      this.comChannelConfig = comChannelConfig;
   }

   @Autowired
   public void setComChannelDao(ComChannelDao comChannelDao)
   {
      this.comChannelDao = comChannelDao;
   }

   @Autowired
   public void setEndpointConfig(EndpointConfig endpointConfig)
   {
      this.endpointConfig = endpointConfig;
   }
}
