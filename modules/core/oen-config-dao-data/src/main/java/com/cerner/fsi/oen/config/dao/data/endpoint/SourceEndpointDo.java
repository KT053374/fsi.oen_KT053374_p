
package com.cerner.fsi.oen.config.dao.data.endpoint;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

@Entity(name = "SourceEndpoint")
@DiscriminatorValue("source")
public class SourceEndpointDo extends EndpointDo
{
   private static final long serialVersionUID = -3183617350886992936L;
   
   public boolean equals(Object obj)
   {
      if (super.equals(obj))
      {
         if (obj instanceof SourceEndpointDo)
         {
            return true;
         }
      }
      
      return false;
   }
}
