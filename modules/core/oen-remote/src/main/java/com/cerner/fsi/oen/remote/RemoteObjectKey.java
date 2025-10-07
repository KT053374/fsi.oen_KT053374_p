package com.cerner.fsi.oen.remote;

import java.io.Serializable;

public class RemoteObjectKey implements Serializable
{
   private static final long serialVersionUID = -4812397978517786387L;

   static final String DELIMITER = "#";

   String name;

   String type;

   public RemoteObjectKey(String name, Class<?> type)
   {
      if (name.contains(DELIMITER))
      {
         throw new IllegalArgumentException();
      }

      this.name = name;
      this.type = type.getName();
   }
   
   RemoteObjectKey(String combinedKey)
   {
      String[] keyParts = combinedKey.split(DELIMITER);
      if (keyParts.length != 2)
      {
         throw new IllegalArgumentException();
      }

      name = keyParts[0];
      type = keyParts[1];
   }

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof RemoteObjectKey)
      {
         RemoteObjectKey that = (RemoteObjectKey) obj;

         if (this.name.equals(that.name) && this.type.equals(that.type))
         {
            return true;
         }
      }

      return false;
   }

   public int hashCode()
   {
      return name.hashCode() + type.hashCode();
   }

   public String toBindName()
   {
      return new StringBuilder(name.length() + type.length() + 1).append(name).append(DELIMITER).append(type).toString();
   }

   public String toString()
   {
      return "{bind name = " + toBindName() + "}";
   }
}