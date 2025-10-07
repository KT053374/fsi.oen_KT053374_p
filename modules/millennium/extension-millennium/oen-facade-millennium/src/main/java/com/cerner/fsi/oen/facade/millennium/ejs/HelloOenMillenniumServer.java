package com.cerner.fsi.oen.facade.millennium.ejs;

import com.cerner.fsi.oen.facade.ServerFacadeDefinition;
import com.cerner.fsi.oen.facade.ServerFacadeDefinition.ChannelFacadeDefinition;

public class HelloOenMillenniumServer extends BaseOenMillenniumServer
{
   @Override
   public void onChannelOpen()
   {
      System.out.println("Hello");
   }

   @Override
   public void onChannelClose()
   {
      // TODO Auto-generated method stub

   }

}
