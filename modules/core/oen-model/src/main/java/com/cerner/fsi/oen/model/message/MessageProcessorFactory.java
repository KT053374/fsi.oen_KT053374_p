
package com.cerner.fsi.oen.model.message;

import com.cerner.fsi.oen.model.comchannel.ComChannel;


public interface MessageProcessorFactory
{
   MessageProcessor create(ComChannel channel);
}
