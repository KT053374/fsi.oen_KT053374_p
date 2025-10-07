/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.stats.descriptor;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public abstract class Descriptor implements Serializable
{
   protected static final long serialVersionUID = -897310993436167158L;

   protected String name;

   protected String type;

   protected String display;

   protected String description;

   protected Map<String, String> customAttributes;

   /**
    * @return the name
    */
   public String getName()
   {
      return name;
   }

   /**
    * @param name
    *           the name to set
    */
   public void setName(String name)
   {
      this.name = name;
   }

   /**
    * @return the type
    */
   public String getType()
   {
      return type;
   }

   /**
    * @param type
    *           the type to set
    */
   public void setType(String type)
   {
      this.type = type;
   }

   /**
    * @return the display
    */
   public String getDisplay()
   {
      return display;
   }

   /**
    * @param display
    *           the display to set
    */
   public void setDisplay(String display)
   {
      this.display = display;
   }

   /**
    * @return the description
    */
   public String getDescription()
   {
      return description;
   }

   /**
    * @param description
    *           the description to set
    */
   public void setDescription(String description)
   {
      this.description = description;
   }

   /**
    * @return the customAttributes
    */
   public Map<String, String> getCustomAttributes()
   {
      if (customAttributes == null)
      {
         customAttributes = new HashMap<String, String>(0);
      }
      return customAttributes;
   }

   /**
    * @param customAttributes
    *           the customAttributes to set
    */
   public void setCustomAttributes(Map<String, String> customAttributes)
   {
      this.customAttributes = customAttributes;
   }

   protected StringBuilder getStringBuilder()
   {
      StringBuilder descriptorString = new StringBuilder();
      descriptorString.append("name=");
      descriptorString.append(name);
      descriptorString.append(",type=");
      descriptorString.append(type);
      descriptorString.append(",display=");
      descriptorString.append(display);
      descriptorString.append(",description=");
      descriptorString.append(description);
      descriptorString.append(",customAttributes=");
      descriptorString.append(customAttributes);

      return descriptorString;
   }
}
