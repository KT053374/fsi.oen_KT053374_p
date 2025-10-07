/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.schema.xml;

import com.cerner.fsi.oen.model.endpoint.DestinationEndpoint;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.endpoint.SourceEndpoint;
import com.cerner.fsi.oen.schema.xml.bind.config.EndpointType;
import com.cerner.fsi.oen.schema.xml.bind.template.BaseEndpointTemplateType;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class EndpointTypeUtils
{
   public static Class<? extends Endpoint> convertEndpointTypeEnumToClass(EndpointType.EndpointTypes endpointType)
   {
      final Class<? extends Endpoint> endpointClass;

      switch (endpointType)
      {
         case SOURCE:
            endpointClass = SourceEndpoint.class;
            break;

         case DESTINATION:
            endpointClass = DestinationEndpoint.class;
            break;

         default:
            endpointClass = null;
      }

      return endpointClass;
   }

   public static Class<? extends Endpoint> convertEndpointTypeEnumToClass(BaseEndpointTemplateType.EndpointTypes endpointType)
   {
      Class<? extends Endpoint> endpointClass = null;

      if (endpointType != null)
      {
         switch (endpointType)
         {
            case SOURCE:
               endpointClass = SourceEndpoint.class;
               break;

            case DESTINATION:
               endpointClass = DestinationEndpoint.class;
               break;

            default:
         }
      }

      return endpointClass;
   }

}
