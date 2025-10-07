package com.cerner.fsi.oen.config.dao.data.comchannel;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;

@Entity(name = "DestinationEndpointComChannelRelation")
@DiscriminatorValue("destination")
@Cache(usage = CacheConcurrencyStrategy.NONSTRICT_READ_WRITE)
public class DestinationEndpointComChannelRelationDo extends EndpointComChannelRelationDo
{
   private static final long serialVersionUID = 6921414476110077505L;

   public DestinationEndpointComChannelRelationDo()
   {
   }

   public DestinationEndpointComChannelRelationDo(ComChannelDo comChannel, EndpointDo endpoint)
   {
      super(comChannel, endpoint);
   }

   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof DestinationEndpointComChannelRelationDo)
         {
            return true;
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + "destination".hashCode();
   }
}
