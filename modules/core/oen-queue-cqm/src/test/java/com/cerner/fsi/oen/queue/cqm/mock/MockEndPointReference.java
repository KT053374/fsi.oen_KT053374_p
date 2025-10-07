/**
 * 
 */
package com.cerner.fsi.oen.queue.cqm.mock;

import java.util.HashSet;
import java.util.Set;

import com.cerner.fsi.oen.model.comchannel.ComChannelReference;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.EndpointReference;

/**
 * @author SS6485
 *
 */
public class MockEndPointReference implements EndpointReference
{

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.common.state.Nameable#getName()
    */
   @Override
   public String getName()
   {
      // TODO Auto-generated method stub
      return "MyCqmEndpoint";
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
    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#getRegisteredComChannels()
    */
   @Override
   public Set<? extends ComChannelReference> getRegisteredComChannels()
   {
      HashSet<ComChannelReference> channelReferences = new HashSet<ComChannelReference>();
      channelReferences.add(new MockComChannelReference());
      // TODO Auto-generated method stub
      return channelReferences;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isSource()
    */
   @Override
   public boolean isSource()
   {
      // TODO Auto-generated method stub
      return true;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isDestination()
    */
   @Override
   public boolean isDestination()
   {
      // TODO Auto-generated method stub
      return false;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isDedicated()
    */
   @Override
   public boolean isDedicated()
   {
      // TODO Auto-generated method stub
      return true;
   }

   /* (non-Javadoc)
    * @see com.cerner.fsi.oen.model.endpoint.EndpointReference#isExclusionary()
    */
   @Override
   public boolean isExclusionary()
   {
      // TODO Auto-generated method stub
      return true;
   }

}
