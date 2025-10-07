package com.cerner.fsi.oen.common.state;

import java.util.ArrayList;
import java.util.Collection;

public class NameableUtils
{
   public static Collection<String> toNames(Collection<? extends Nameable> nameables)
   {
      if (nameables == null)
      {
         return new ArrayList<String>(0);
      }

      Collection<String> names = new ArrayList<String>(nameables.size());

      for (Nameable nameable : nameables)
      {
         names.add(nameable.getName());
      }

      return names;
   }

   public static String listNames(Collection<? extends Nameable> nameables)
   {
      return toNames(nameables).toString();
   }

}
