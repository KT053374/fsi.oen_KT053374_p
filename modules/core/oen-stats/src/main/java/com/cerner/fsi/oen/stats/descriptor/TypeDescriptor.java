package com.cerner.fsi.oen.stats.descriptor;

import java.util.ArrayList;
import java.util.List;

public class TypeDescriptor extends Descriptor
{
   private static final long serialVersionUID = 3445107453676299551L;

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

      descriptorString.append("TypeDescriptor[");
      descriptorString.append(getStringBuilder());
      descriptorString.append(",children=");
      descriptorString.append(children);
      descriptorString.append("]");

      return descriptorString.toString();
   }
}
