
package com.cerner.fsi.oen.model.protocol;

public interface MutableAcknowledgmentProtocol
{
   void setDefaultAck(String defaultAck);
   
   void setDefaultNack(String defaultNack);
}
