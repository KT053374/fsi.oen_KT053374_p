/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.stats.descriptor;

import java.util.Arrays;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */

public class PropertyDescriptor extends Descriptor
{
   private static final long serialVersionUID = 4649183599311666574L;

   private String displayType;

   private String defaultValue;

   private Integer rangeHigh;

   private Integer rangeLow;

   private boolean required;

   private boolean recommended;

   private String[] choice;

   private boolean choiceExclusive;

   private boolean readOnly;

   public void setDisplayType(String displayType)
   {
      this.displayType = displayType;
   }

   public String getDisplayType()
   {
      return displayType;
   }

   public String getDefaultValue()
   {
      return defaultValue;
   }

   public void setDefaultValue(String defaultValue)
   {
      this.defaultValue = defaultValue;
   }

   public Integer getRangeHigh()
   {
      return rangeHigh;
   }

   public void setRangeHigh(Integer rangeHigh)
   {
      this.rangeHigh = rangeHigh;
   }

   public Integer getRangeLow()
   {
      return rangeLow;
   }

   public void setRangeLow(Integer rangeLow)
   {
      this.rangeLow = rangeLow;
   }

   public boolean isRequired()
   {
      return required;
   }

   public void setRequired(boolean required)
   {
      this.required = required;
   }

   public boolean isRecommended()
   {
      return recommended;
   }

   public void setRecommended(boolean recommended)
   {
      this.recommended = recommended;
   }

   public String[] getChoice()
   {
      return choice;
   }

   public void setChoice(String[] choice)
   {
      this.choice = choice;
   }

   public boolean isChoiceExclusive()
   {
      return choiceExclusive;
   }

   public void setChoiceExclusive(boolean choiceExclusive)
   {
      this.choiceExclusive = choiceExclusive;
   }

   public boolean isReadOnly()
   {
      return readOnly;
   }

   public void setReadOnly(boolean readOnly)
   {
      this.readOnly = readOnly;
   }

   public int hashCode()
   {
      return 31 * name.hashCode();
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof PropertyDescriptor)
      {
         PropertyDescriptor that = (PropertyDescriptor) obj;

         if (this.name.equals(that.name))
         {
            return true;
         }
      }

      return false;
   }

   public String toString()
   {
      StringBuilder descriptorString = new StringBuilder();
      descriptorString.append("PropertyDescriptor[");
      descriptorString.append(getStringBuilder());
      descriptorString.append(",displayType=");
      descriptorString.append(displayType);
      descriptorString.append(",defaultValue=");
      descriptorString.append(defaultValue);
      descriptorString.append(",rangeHigh=");
      descriptorString.append(rangeHigh);
      descriptorString.append(",rangeLow=");
      descriptorString.append(rangeLow);
      descriptorString.append(",required=");
      descriptorString.append(required);
      descriptorString.append(",recommended=");
      descriptorString.append(recommended);
      descriptorString.append(",choice=");
      descriptorString.append(Arrays.toString(choice));
      descriptorString.append(",choiceExclusive=");
      descriptorString.append(choiceExclusive);
      descriptorString.append(",readOnly=");
      descriptorString.append(readOnly);      
      descriptorString.append("]");

      return descriptorString.toString();
   }
}