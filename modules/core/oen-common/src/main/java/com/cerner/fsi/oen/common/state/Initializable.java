
package com.cerner.fsi.oen.common.state;

public interface Initializable
{
   void init() throws Exception;
   
   boolean isInit();
}
