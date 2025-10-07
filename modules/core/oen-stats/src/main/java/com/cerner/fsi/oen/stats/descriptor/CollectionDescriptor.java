/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.stats.descriptor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class CollectionDescriptor extends Descriptor
{
   private static final long serialVersionUID = -2185053208572329443L;

   private List<CollectionDescriptorElement> elements;

   /**
    * @return the elements
    */
   public List<CollectionDescriptorElement> getElements()
   {
      if (elements == null)
      {
         elements = new ArrayList<CollectionDescriptorElement>(0);
      }
      return elements;
   }

   /**
    * @param elements
    *           the elements to set
    */
   public void setElements(List<CollectionDescriptorElement> elements)
   {
      this.elements = elements;
   }

   /**
    * @see java.lang.Object#toString()
    */
   @Override
   public String toString()
   {
      StringBuilder descriptorString = new StringBuilder();

      descriptorString.append("CollectionDescriptor[");
      descriptorString.append(getStringBuilder());
      descriptorString.append(",elements=");
      descriptorString.append(elements);
      descriptorString.append("]");

      return descriptorString.toString();
   }

   public static class CollectionDescriptorElement implements Serializable
   {
      private static final long serialVersionUID = -8828668641686206611L;

      private List<Descriptor> children;

      /**
       * @return the children
       */
      public List<Descriptor> getChildren()
      {
         if (children == null)
         {
            children = new ArrayList<Descriptor>(0);
         }
         return children;
      }

      /**
       * @param children
       *           the children to set
       */
      public void setChildren(List<Descriptor> children)
      {
         this.children = children;
      }

      /**
       * @see java.lang.Object#toString()
       */
      @Override
      public String toString()
      {
         StringBuilder descriptorString = new StringBuilder();

         descriptorString.append("CollectionDescriptorElement[");
         descriptorString.append("children=");
         descriptorString.append(children);
         descriptorString.append("]");

         return descriptorString.toString();
      }
   }
}
