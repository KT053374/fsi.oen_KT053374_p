
package com.cerner.fsi.oen.config.dao.data.endpoint;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

@Entity(name = "BidirectionalEndpoint")
@DiscriminatorValue("bidirect")
public class BidirectionalEndpointDo extends EndpointDo
{
   private static final long serialVersionUID = -7900003485224400416L;
   
   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof BidirectionalEndpointDo)
         {
            return true;
         }
      }
      
      return false;
   }
}
