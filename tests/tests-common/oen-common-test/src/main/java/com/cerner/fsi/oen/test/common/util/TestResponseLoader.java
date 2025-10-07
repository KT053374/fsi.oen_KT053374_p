package com.cerner.fsi.oen.test.common.util;

import java.io.InputStream;
import java.io.StringReader;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.bind.JAXBContext;
import javax.xml.transform.sax.SAXSource;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.xml.sax.InputSource;

import com.cerner.fsi.oen.common.util.PropertiesUtil;

public class TestResponseLoader
{
   public interface ResponseType
   {
      public Class<?> getObjectFactoryClass();

      public String getName();
   }

   protected final String testName;

   protected final String domain;

   protected Map<String, String> uuidsForVariables = new LinkedHashMap<String, String>();

   protected Properties testProperties;

   public TestResponseLoader(Class<?> xdsTestClass, String domain)
   {
      testName = getTestName(xdsTestClass);
      this.domain = domain;

      try
      {
         testProperties = PropertiesUtil.loadProperties(TestResponseLoader.class.getClassLoader().getResource(
               "./spring/tests/common/properties/domain/" + domain + ".properties"));
      }
      catch (Exception e)
      {
         throw new RuntimeException("Property file for " + domain + " could not be loaded due to: " + e.getMessage(), e);
      }
   }

   private static String getTestName(Class<?> test)
   {
      String testName = StringUtils.substringBeforeLast(test.getSimpleName(), "Test");
      return testName;
   }

   protected Object createResponse(ResponseType responseType, String responseName)
   {
      try
      {
         String fileContents = loadResponse(responseType, responseName);

         String processedFile = replaceVariablesWithProperty(fileContents);
         SAXSource source = new SAXSource(new InputSource(new StringReader(processedFile)));

         return JAXBContext.newInstance(responseType.getObjectFactoryClass()).createUnmarshaller().unmarshal(source);
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }
   }

   private String loadResponse(ResponseType responseType, String responseName)
   {
      // Check for domain specific responses
      URL fileURL = TestResponseLoader.class.getClassLoader().getResource(
            "./spring/tests/" + testName + "/responses/" + domain + "/" + responseType.getName() + "/" + responseName + ".xml");

      if (fileURL == null)
      {
         // Check for test specific responses
         fileURL = TestResponseLoader.class.getClassLoader().getResource(
               "./spring/tests/" + testName + "/responses/" + responseType.getName() + "/" + responseName + ".xml");

         if (fileURL == null)
         {
            // Check for generic responses
            fileURL = TestResponseLoader.class.getClassLoader().getResource(
                  "./spring/tests/common/responses/" + responseType.getName() + "/" + responseName + ".xml");
         }
      }

      if (fileURL == null)
      {
         throw new IllegalArgumentException("The response file for \"" + responseName
               + "\" was not found in any expected directory.");
      }

      InputStream is = null;
      try
      {
         is = fileURL.openStream();
         return IOUtils.toString(is);
      }
      catch (Exception e)
      {
         throw new RuntimeException(e);
      }
      finally
      {
         IOUtils.closeQuietly(is);
      }
   }

   /**
    * Message parameter cannot be null
    * 
    * @param message
    * @return The original message with variables replaced with values from a property file
    */
   private String replaceVariablesWithProperty(String message)
   {
      // Pattern looking for ${<variable_name>}
      Pattern pattern = Pattern.compile("\\$\\{[^\\$]*\\}");
      Matcher matcher = pattern.matcher(message);

      while (matcher.find())
      {
         String variableName = message.substring(matcher.start() + 2, matcher.end() - 1);
         // Checks if the variable is for a UUID of some kind
         if (variableName.matches(".*UUID"))
         {
            // Only replace the first, since it could be looking for a new random UUID
            message = message.replaceFirst("\\$\\{" + variableName + "\\}", getUUID(variableName));
         }
         else
         {
            // Replace ${<variable_name>} with the property <variable_name> in the
            // <domain>.properties file
            message = message.replace("${" + variableName + "}", testProperties.getProperty(variableName));
         }

         matcher = pattern.matcher(message);
      }

      return message;
   }

   /**
    * Return a random uuid, or return the associated UUID from the map. If the map does not contain
    * a UUID for the variable, one will be created and put in the map.
    * 
    * @param variableName
    * @return The UUID associated with the variable name
    */
   public String getUUID(String variableName)
   {

      if (variableName.equals("RANDOM_UUID"))
      {
         return UUID.randomUUID().toString();
      }
      else if (uuidsForVariables.containsKey(variableName))
      {
         return uuidsForVariables.get(variableName);
      }

      String newUUID = UUID.randomUUID().toString();
      uuidsForVariables.put(variableName, newUUID);

      return newUUID;
   }
}
