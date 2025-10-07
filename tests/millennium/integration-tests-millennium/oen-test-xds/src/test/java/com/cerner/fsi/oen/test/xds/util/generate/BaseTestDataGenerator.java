package com.cerner.fsi.oen.test.xds.util.generate;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Properties;

import javax.sql.DataSource;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.SimpleJdbcTemplate;

import com.cerner.fsi.oen.dao.OenIncrementerFactory;
import com.cerner.fsi.oen.dao.test.spring.JdbcUtils;

public abstract class BaseTestDataGenerator implements TestDataGenerator
{
   private static final String SYSTEM_PROPERTY_TEST_DATA_PROPERTY_FILE_NAME = "oen.test_data.filename";

   private static final String DEFAULT_TEST_DATA_PROPERTIES_FILE_NAME = "oen-test-data.properties";

   protected SessionFactory oenSessionFactory;

   protected OenIncrementerFactory oenIncrementerFactory;

   protected JdbcUtils jdbcUtils;

   protected Session session;

   private Properties testDataProperties;

   private boolean init;

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.test.xds.util.generate.TestDataGenerator#init()
    */
   @Override
   public void init()
   {
      testDataProperties = loadProperties();

      System.out.println("Loaded the following properties:");
      System.out.println(testDataProperties);

      doInit();

      init = true;
   }

   protected abstract void doInit();

   /*
    * (non-Javadoc)
    * 
    * @see com.cerner.fsi.oen.test.xds.util.generate.TestDataGenerator#generate()
    */
   @Override
   public void generate()
   {
      if (!init)
      {
         init();
      }

      session = oenSessionFactory.openSession();

      try
      {
         doGenerate();
      }
      catch (Exception e)
      {
         e.printStackTrace();
      }

      session.close();
   }

   protected abstract void doGenerate() throws Exception;

   protected String getProperty(String propertyName, Object defaultValue)
   {
      return testDataProperties.getProperty(propertyName, defaultValue != null ? String.valueOf(defaultValue) : null);
   }

   private static Properties loadProperties()
   {
      String testDataPropertiesFilename = System.getProperty(SYSTEM_PROPERTY_TEST_DATA_PROPERTY_FILE_NAME);
      if (testDataPropertiesFilename == null)
      {
         testDataPropertiesFilename = DEFAULT_TEST_DATA_PROPERTIES_FILE_NAME;
      }

      URL url = BaseTestDataGenerator.class.getClassLoader().getResource(DEFAULT_TEST_DATA_PROPERTIES_FILE_NAME);

      Properties properties = new Properties(System.getProperties());

      if (url != null)
      {
         InputStream input = null;
         try
         {
            input = url.openStream();
            if (input != null)
            {
               properties.load(input);
            }
         }
         catch (IOException e)
         {
            e.printStackTrace();
         }
         finally
         {
            if (input != null)
            {
               try
               {
                  input.close();
               }
               catch (IOException e)
               {
                  e.printStackTrace();
               }
            }
         }
      }

      return properties;
   }

   @Autowired
   public void setOenSessionFactory(SessionFactory oenSessionFactory)
   {
      this.oenSessionFactory = oenSessionFactory;
   }

   @Autowired
   public void setOenIncrementerFactory(OenIncrementerFactory oenIncrementerFactory)
   {
      this.oenIncrementerFactory = oenIncrementerFactory;
   }

   @Autowired
   public void setOenDataSource(DataSource oenDataSource)
   {
      this.jdbcUtils = new JdbcUtils(new SimpleJdbcTemplate(oenDataSource));
   }

}
