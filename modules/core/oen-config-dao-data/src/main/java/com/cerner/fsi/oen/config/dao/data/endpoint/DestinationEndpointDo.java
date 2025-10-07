
package com.cerner.fsi.oen.config.dao.data.endpoint;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

@Entity(name = "DestinationEndpoint")
@DiscriminatorValue("dest")
public class DestinationEndpointDo extends EndpointDo
{
   private static final long serialVersionUID = -5873245267990971751L;
   
   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof DestinationEndpointDo)
         {
            return true;
         }
      }
      
      return false;
   }
}
