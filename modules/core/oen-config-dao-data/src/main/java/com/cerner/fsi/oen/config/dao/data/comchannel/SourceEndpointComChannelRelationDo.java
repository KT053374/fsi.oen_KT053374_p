package com.cerner.fsi.oen.config.dao.data.comchannel;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

import com.cerner.fsi.oen.config.dao.data.endpoint.EndpointDo;

@Entity(name = "SourceEndpointComChannelRelation")
@DiscriminatorValue("source")
public class SourceEndpointComChannelRelationDo extends EndpointComChannelRelationDo
{
   private static final long serialVersionUID = 6921414476110077505L;

   public SourceEndpointComChannelRelationDo()
   {
   }

   public SourceEndpointComChannelRelationDo(ComChannelDo comChannel, EndpointDo endpoint)
   {
      super(comChannel, endpoint);
   }

   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof SourceEndpointComChannelRelationDo)
         {
            return true;
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + "source".hashCode();
   }
}
