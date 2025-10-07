package com.cerner.fsi.oen.test.xds.util.generate;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class TestDataGeneratorRunner
{
   private static final String SPRING_CONFIG_XML = "/spring/oen-test-xds-autogen.xml";

   private static final int ARG_TEST_DATA_GENERATOR_CLASS_NAME = 0;

   /**
    * @param args
    * @throws ClassNotFoundException
    */
   public static void main(String[] args)
   {
      ClassPathXmlApplicationContext applicationContext = new ClassPathXmlApplicationContext(SPRING_CONFIG_XML);

      String testDataGeneratorClassName = args.length > ARG_TEST_DATA_GENERATOR_CLASS_NAME ? args[ARG_TEST_DATA_GENERATOR_CLASS_NAME]
            : null;

      TestDataGenerator testDataGenerator = null;
      try
      {
         testDataGenerator = (TestDataGenerator) applicationContext.getAutowireCapableBeanFactory().autowire(
               Class.forName(testDataGeneratorClassName), AutowireCapableBeanFactory.AUTOWIRE_AUTODETECT, true);
      }
      catch (BeansException e)
      {
         e.printStackTrace();
      }
      catch (ClassNotFoundException e)
      {
         e.printStackTrace();
      }

      if (testDataGenerator != null)
      {
         testDataGenerator.init();
         testDataGenerator.generate();
      }

      System.exit(0);
   }
}
