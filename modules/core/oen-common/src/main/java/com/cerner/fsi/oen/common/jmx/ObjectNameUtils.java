package com.cerner.fsi.oen.common.jmx;

import javax.management.MalformedObjectNameException;
import javax.management.ObjectName;

public class ObjectNameUtils
{
   public static char[] RESTRICTED_CHARS = { ':', '=', ',', '*', '?', '$' };

   public static final String OEN_DOMAIN = "oen";

   public static String escapeName(String name)
   {
      return name.replaceAll("[:=,*?]", "\\$");
   }

   public static ObjectName createObjectName(String type, String name) throws MalformedObjectNameException
   {
      return createObjectName(OEN_DOMAIN, type, name);
   }

   public static ObjectName createObjectName(String domain, String type, String name) throws MalformedObjectNameException
   {
      // Escape special characters.
      name = ObjectNameUtils.escapeName(name);

      return new ObjectName(domain + ":name=" + name + "," + "type=" + type);
   }
}
