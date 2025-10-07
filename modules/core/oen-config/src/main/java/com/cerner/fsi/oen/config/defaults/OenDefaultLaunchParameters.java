package com.cerner.fsi.oen.config.defaults;

import java.io.IOException;
import java.net.URL;
import java.util.Collection;
import java.util.Map;

public interface OenDefaultLaunchParameters
{
   void load() throws IOException;

   void load(URL launchParametersURL) throws IOException;

   void clear();

   Map<String, String> get();

   Collection<String> getAll();
}