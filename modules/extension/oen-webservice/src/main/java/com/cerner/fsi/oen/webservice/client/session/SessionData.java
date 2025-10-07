package com.cerner.fsi.oen.webservice.client.session;

import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.webservice.client.session.SessionData.SessionDataEntry;

public abstract class SessionData<E extends SessionDataEntry>
{
   private final Map<String, E> entries;

   public SessionData(Map<String, E> entries)
   {
      this.entries = entries;
   }

   public Map<String, E> getEntries()
   {
      return new HashMap<String, E>(entries);
   }

   public static abstract class SessionDataEntry
   {
      protected String name;

      protected String value;

      public String getName()
      {
         return name;
      }

      public void setName(String name)
      {
         this.name = name;
      }

      public String getValue()
      {
         return value;
      }

      public void setValue(String value)
      {
         this.value = value;
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((name == null) ? 0 : name.hashCode());
         result = prime * result + ((value == null) ? 0 : value.hashCode());
         return result;
      }

      @Override
      public boolean equals(Object obj)
      {
         if (this == obj)
            return true;
         if (obj == null)
            return false;
         if (getClass() != obj.getClass())
            return false;
         SessionDataEntry other = (SessionDataEntry) obj;
         if (name == null)
         {
            if (other.name != null)
               return false;
         }
         else if (!name.equals(other.name))
            return false;
         if (value == null)
         {
            if (other.value != null)
               return false;
         }
         else if (!value.equals(other.value))
            return false;
         return true;
      }

      @Override
      public String toString()
      {
         return "SessionDataEntry [name=" + name + ", value=" + value + "]";
      }

   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((entries == null) ? 0 : entries.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;
      SessionData<?> other = (SessionData<?>) obj;
      if (entries == null)
      {
         if (other.entries != null)
            return false;
      }
      else if (!entries.equals(other.entries))
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "SessionData [entries=" + entries + "]";
   }

}
