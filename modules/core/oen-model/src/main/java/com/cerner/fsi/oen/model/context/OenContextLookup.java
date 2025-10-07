
package com.cerner.fsi.oen.model.context;


public interface OenContextLookup
{
   OenContext lookup(String name);
   
   OenContext[] lookupAll();
}
