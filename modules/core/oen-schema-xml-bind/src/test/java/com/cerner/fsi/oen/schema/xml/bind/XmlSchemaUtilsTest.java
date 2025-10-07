package com.cerner.fsi.oen.schema.xml.bind;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.xml.bind.JAXBException;

import org.junit.Assert;
import org.junit.Test;
import org.xml.sax.SAXException;

import com.cerner.fsi.oen.schema.xml.bind.config.DefaultSubscriptionsType;

public class XmlSchemaUtilsTest
{
   @Test
   public void test() throws IOException, JAXBException, SAXException
   {
      InputStream fileInput = new FileInputStream("./src/test/resources/test-data/test-default-config-input.xml");

      DefaultSubscriptionsType type = XmlSchemaUtils.loadConfigDefaultsXml(fileInput, false);

      // verify type is not null
      Assert.assertNotNull(type);
      
      // verify that the type loaded 2 steps as expected
      Assert.assertEquals(2, type.getSteps().getStep().size());

      // verify that the xxe in second step properties(confirmAck step) was ignored 
      Assert.assertEquals(0, type.getSteps().getStep().get(1).getStepProperties().getProperty().size());
   }
}
