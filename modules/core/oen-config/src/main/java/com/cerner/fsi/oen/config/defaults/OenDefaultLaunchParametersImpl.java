package com.cerner.fsi.oen.config.defaults;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.cerner.fsi.oen.common.util.LaunchParametersUtil;

public class OenDefaultLaunchParametersImpl implements OenDefaultLaunchParameters
{
   public static final String DEFAULT_LAUNCH_PARAMETERS_FILENAME = "oen-launch-params.properties";

   public static final String PROPERTY_KEY_PREDICATE = "oen.launch";

   public static final String PROPERTY_KEY_LAUNCH_PLATFORM = PROPERTY_KEY_PREDICATE + ".platform";
   
   public static final String JVM_ARGS = "jvmargs";

   public static final String PROPERTY_KEY_JVM_ARGS = PROPERTY_KEY_PREDICATE + "." + JVM_ARGS;

   private static final Pattern UNESCAPED_DOT_PATTERN = Pattern.compile(".*[^\\\\](\\.).*?");

   private final Map<String, String> launchParams = new HashMap<String, String>();

   private String launchParametersFilename = DEFAULT_LAUNCH_PARAMETERS_FILENAME;

   public OenDefaultLaunchParametersImpl()
   {
   }

   public void load() throws IOException
   {
      load(getClass().getClassLoader().getResource(launchParametersFilename));
   }

   public void load(URL launchParametersURL) throws IOException
   {
      if (launchParametersURL == null)
      {
         return;
      }

      // Load the default launch parameters
      Properties properties = loadProperties(launchParametersURL);

      // Remove the special platform property if it exists and save the value.
      String platform = (String) properties.remove(PROPERTY_KEY_LAUNCH_PLATFORM);
      if (platform == null)
      {
         // Alternatively, try getting the platform from the system properties, but don't remove it.
         platform = System.getProperty(PROPERTY_KEY_LAUNCH_PLATFORM);
      }

      // If the platform property is not found or set to "auto", then determine the platform from Java.
      if (platform == null || "auto".equalsIgnoreCase(platform))
      {
         platform = determinePlatform();
      }

      // Load the param map from the properties that begin with the property key predicate and have no specific platform.
      loadParams(properties, PROPERTY_KEY_PREDICATE);

      // Merge them with any system properties with the predicate and no platform, which override the previous.
      loadParams(System.getProperties(), PROPERTY_KEY_PREDICATE);

      // Override the param map with platform-specific values from the loaded and system properties, with system properties once
      // again overriding loaded properties.
      String platformKeyPredicate = PROPERTY_KEY_PREDICATE + "." + platform;
      loadParams(properties, platformKeyPredicate);
      loadParams(System.getProperties(), platformKeyPredicate);
   }

   private void loadParams(Properties properties, String propKeyPredicate)
   {
      for (Entry<Object, Object> propEntry : properties.entrySet())
      {
         String propKey = (String) propEntry.getKey();

         if (!PROPERTY_KEY_LAUNCH_PLATFORM.equals(propKey) && propKey.startsWith(propKeyPredicate))
         {
            Matcher unescapedDotMatcher = UNESCAPED_DOT_PATTERN.matcher(propKey);
            if (unescapedDotMatcher.matches())
            {
               // index of the last unescaped dot
               int idx = unescapedDotMatcher.start(unescapedDotMatcher.groupCount());

               // If the property key predicate is to the left of the last occurrence of the ".", then it is a launch parameter.
               if (propKeyPredicate.equalsIgnoreCase(propKey.substring(0, idx)))
               {
                  // Set the launch param if there is a launch entry name to the right of the predicate in the key.
                  if (propKey.length() > idx + 1)
                  {
                     String launchEntryName = propKey.substring(idx + 1);

                     if (JVM_ARGS.equals(launchEntryName))
                     {
                        launchParams.put(launchEntryName,
                              LaunchParametersUtil.mergeJvmArgs(launchParams.get(launchEntryName), (String) propEntry.getValue()));
                     }
                     else
                     {
                        // Unescape the launch entry name ... all \'s will be removed, even if they are "escaped" themselves.
                        launchEntryName = launchEntryName.replace("\\", "");
                        launchParams.put(launchEntryName, (String) propEntry.getValue());
                     }
                  }
               }
            }
         }
      }
   }

   private String determinePlatform()
   {
      String os = System.getProperty("os.name");

      // Windows OS of any kind will just be "windows".
      if (os.toLowerCase().contains("windows"))
      {
         return "windows";
      }

      // Other OS's use a couple of simple rules: no whitespace, and lowercase. Thus AIX will be "aix" and HP-UX will be "hpux",
      // etc.

      // Remove spaces, special characters.
      os = os.replaceAll("[\\s\\-\\*_]", "");

      // Lowercase
      os = os.toLowerCase();

      return os;
   }

   public void clear()
   {
      launchParams.clear();
   }

   public Map<String, String> get()
   {
      return new HashMap<String, String>(launchParams);
   }

   public Collection<String> getAll()
   {
      return launchParams.values();
   }

   public void setLaunchParametersFilename(String launchParametersFilename)
   {
      this.launchParametersFilename = launchParametersFilename;
   }

   private Properties loadProperties(URL url) throws IOException
   {
      Properties properties = new Properties();

      InputStream input = url.openStream();

      if (input == null)
      {
         throw new IllegalStateException();
      }

      properties.load(input);
      input.close();

      return properties;
   }
}
