package com.cerner.fsi.oen.osgi.compat.util;

import java.net.URL;

import org.eclipse.core.runtime.Platform;
import org.eclipse.osgi.service.datalocation.Location;

import com.cerner.fsi.oen.common.util.ResourceDiscoverer;

public class OsgiResourceDiscoverer implements ResourceDiscoverer
{
   @Override
   public URL getWorkDirLocation()
   {
      Location location = Platform.getInstanceLocation();
      if (location == null)
      {
         return null;
      }

      URL locationURL = null;
      if (location.isSet())
      {
         locationURL = location.getURL();
      }
      else if (location.allowsDefault())
      {
         locationURL = location.getDefault();
      }

      return locationURL;
   }
}
