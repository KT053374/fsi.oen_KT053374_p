package com.cerner.fsi.oen.config.util;

import com.cerner.fsi.oen.config.dao.data.comchannel.ComChannelDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertyEntryDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.model.comchannel.ComChannel;
import com.cerner.fsi.oen.model.comchannel.ComChannelImpl;
import com.cerner.fsi.oen.model.comchannel.ComChannelProperties;
import com.cerner.fsi.oen.model.comchannel.ComChannelTestHelper;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

public class PropertyUtilsTest
{
   private static final String PROPERTY_NAME_MESSAGE_QUEUE_SIZE = "maxWaitingMessages";

   private static final int PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE = 99;
 
   private ComChannelDo comChannelDo;
   private ComChannel comChannel;
   private PropertySetDo propertySetDo;
   private PropertyEntryDo propertyEntryDo;

   /**
    * Project Identifier : FSIDEV-21925
    * File Changes : oen/config/util/PropertyUtilsTest.java
    * Test Objective : Verify dirty properties
    */
   @Before
   public void setup()
   {
      comChannelDo = new ComChannelDo();
      propertySetDo = new PropertySetDo();
      propertyEntryDo = new PropertyEntryDo();
   }

   /**
    * @TestScenario : Verify a new property entry if dirty (non-default value)
    */
   @Test
   public void testNewPropertyEntry()
   {
      BuildComChannel buildComChannel = new BuildComChannel()
      {

         @Override
         ComChannel buildingComChannel()
         {
            ComChannelImpl comChannel = (ComChannelImpl) new ComChannelTestHelper.ComChannelBuilder().build();
            ComChannelProperties comChannelProperties = comChannel.getComChannelProperties();
            comChannelProperties.setMaxWaitingMessages(PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE);
            comChannel.setComChannelProperties(comChannelProperties);

            return comChannel;
         }
      };

      comChannel = buildComChannel.buildingComChannel();
      propertySetDo = comChannelDo.getComChannelProperties();
      if (propertySetDo == null)
      {
         propertySetDo = new PropertySetDo();
         comChannelDo.setComChannelProperties(propertySetDo);
      }

      assertNull(propertySetDo.getProperties());
      PropertyUtils.mapPropertySetDo(propertySetDo, comChannel.getComChannelProperties());

      assertTrue(propertySetDo.getProperties()
            .get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE)
            .getName()
            .equalsIgnoreCase(PROPERTY_NAME_MESSAGE_QUEUE_SIZE));
      assertTrue(propertySetDo.getProperties()
            .get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE)
            .getValue()
            .equals(PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE + ""));
   }

   /**
    * @TestScenario : This test verifies that 'Value' in PropertySetDo's properties is updated when
    *               an existing property entry is found.
    */
   @Test
   public void testPropertiesWhenPropertyEntryDoIsNotNull()
   {
      BuildComChannel buildComChannel = new BuildComChannel()
      {

         @Override
         ComChannel buildingComChannel()
         {
            ComChannelImpl comChannel = (ComChannelImpl) new ComChannelTestHelper.ComChannelBuilder().build();
            ComChannelProperties comChannelProperties = comChannel.getComChannelProperties();
            comChannelProperties.setMaxWaitingMessages(PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE);
            comChannel.setComChannelProperties(comChannelProperties);

            return comChannel;
         }
      };

      comChannel = buildComChannel.buildingComChannel();
      propertySetDo = comChannelDo.getComChannelProperties();
      if (propertySetDo == null)
      {
         propertySetDo = new PropertySetDo();
         comChannelDo.setComChannelProperties(propertySetDo);
      }

      Map<String, PropertyEntryDo> properties = new HashMap<String, PropertyEntryDo>();
      properties.put(PROPERTY_NAME_MESSAGE_QUEUE_SIZE, propertyEntryDo);
      propertySetDo.setProperties(properties);

      assertNull(propertySetDo.getProperties().get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE).getName());
      assertNull(propertySetDo.getProperties().get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE).getValue());

      PropertyUtils.mapPropertySetDo(propertySetDo, comChannel.getComChannelProperties());

      /*
       * When PropertyEntryDo != null, only VALUE should be updated in PropertySetDo's properties.
       */

      assertNull(propertySetDo.getProperties().get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE).getName());
      assertTrue(propertySetDo.getProperties()
            .get(PROPERTY_NAME_MESSAGE_QUEUE_SIZE)
            .getValue()
            .equals(PROPERTY_VALUE_MAX_MESSAGE_QUEUE_SIZE + ""));
   }

   /**
    * @TestScenario : Verify the PropertySetDo properties not updated when IllegalArgumentException
    *               occurred.
    * @NOTE: Due to presence of a catch block in PropertyMapper.java, the thrown
    *        IllegalArgumentException in PropertyUtils.java not tracked in below test case. Hence
    *        IllegalArgumentException and the exception message not verified here.
    */
   @Test
   public void testIllegalArgumentExceptionWhenPropertyNameNotMatched()
   {
      BuildComChannel buildComChannel = new BuildComChannel()
      {

         @Override
         ComChannel buildingComChannel()
         {
            ComChannelImpl comChannel = (ComChannelImpl) new ComChannelTestHelper.ComChannelBuilder().build();
            ComChannelProperties comChannelProperties = comChannel.getComChannelProperties();
            comChannel.setComChannelProperties(comChannelProperties);

            return comChannel;
         }
      };

      comChannel = buildComChannel.buildingComChannel();
      propertySetDo = comChannelDo.getComChannelProperties();
      if (propertySetDo == null)
      {
         propertySetDo = new PropertySetDo();
         comChannelDo.setComChannelProperties(propertySetDo);
      }

      assertNull(propertySetDo.getProperties());
      PropertyUtils.mapPropertySetDo(propertySetDo, comChannel.getComChannelProperties());

      assertTrue("Dirty property set does not contain property name & value", propertySetDo.getProperties().isEmpty());
   }

   /**
    * Helper sub class to build a comChannel for each Test Case according to required input TestData.
    */
   private abstract class BuildComChannel
   {
      abstract ComChannel buildingComChannel();
   }
}