package com.cerner.fsi.oen.common.jmx;

import java.io.IOException;

public interface NameableMBean
{
   String getName() throws IOException;

   String getDescription() throws IOException;

   void setDescription(String description) throws IOException;
}
