package com.cerner.fsi.oen.osgi.launcher;

import org.osgi.framework.Bundle;

public interface BundleEventListener
{
   int getBundleEventType();

   void onBundleEvent(Bundle bundle);
}
