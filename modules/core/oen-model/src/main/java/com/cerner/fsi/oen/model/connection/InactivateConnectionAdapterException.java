package com.cerner.fsi.oen.model.connection;

import java.util.Collection;
import java.util.LinkedList;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.event.BaseEndpointLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.inactivateconnectionadapterexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.inactivateconnectionadapterexception.description")
public class InactivateConnectionAdapterException extends BaseEndpointLevelException implements
      CascadingException<OpenEngineException>
{
   private static final long serialVersionUID = -276399705718796896L;

   private final Collection<OpenEngineException> exceptionCascade = new LinkedList<OpenEngineException>();

   public InactivateConnectionAdapterException(OenContext oenContext)
   {
      super(oenContext);
   }

   public InactivateConnectionAdapterException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public InactivateConnectionAdapterException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }

   public InactivateConnectionAdapterException(Endpoint endpoint)
   {
      super(endpoint);
   }

   @Override
   public Collection<OpenEngineException> getExceptionCascade()
   {
      return exceptionCascade;
   }
}
