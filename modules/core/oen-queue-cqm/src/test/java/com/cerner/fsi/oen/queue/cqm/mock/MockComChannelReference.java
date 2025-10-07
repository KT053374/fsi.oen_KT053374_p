/**
 * 
 */
package com.cerner.fsi.oen.queue.cqm.mock;

import java.util.Set;

import com.cerner.fsi.oen.model.comchannel.ComChannelReference;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;

/**
 * @author SS6485
 */
public class MockComChannelReference implements ComChannelReference
{

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.common.state.Nameable#getName()
    */
   @Override
   public String getName()
   {
      // TODO Auto-generated method stub
      return "MyCqmChannel";
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.context.OenContextual#getOenContext()
    */
   @Override
   public OenContext getOenContext()
   {
      // TODO Auto-generated method stub
      return null;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.comchannel.ComChannelReference#getSourceEndpoints()
    */
   @Override
   public Set<? extends EndpointReference> getSourceEndpoints()
   {
      // TODO Auto-generated method stub
      return null;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.comchannel.ComChannelReference#getDestinationEndpoints()
    */
   @Override
   public Set<? extends EndpointReference> getDestinationEndpoints()
   {
      // TODO Auto-generated method stub
      return null;
   }

}
