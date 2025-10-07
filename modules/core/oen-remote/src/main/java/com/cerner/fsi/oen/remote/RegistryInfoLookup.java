package com.cerner.fsi.oen.remote;

import java.util.Collection;


public interface RegistryInfoLookup<R extends RemoteRegistryReference>
{
   Class<? extends R>[] getRegistryTypes();

   Collection<RegistryInfo> lookupRegistryInfo();

   public class RegistryInfo
   {
      public final String host;

      public final int port;

      public RegistryInfo(String host, int port)
      {
         this.host = host;
         this.port = port;
      }

      @Override
      public String toString()
      {
         return "RegistryInfo [host=" + host + ", port=" + port + "]";
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((host == null) ? 0 : host.hashCode());
         result = prime * result + port;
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
         RegistryInfo other = (RegistryInfo) obj;
         if (host == null)
         {
            if (other.host != null)
               return false;
         }
         else if (!host.equals(other.host))
            return false;
         if (port != other.port)
            return false;
         return true;
      }
   }
}
