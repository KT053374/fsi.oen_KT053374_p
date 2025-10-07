package com.cerner.fsi.oen.model.router;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.message.FlowMessageContext;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.routeexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.routeexception.description")
public class RouteException extends BaseProcessLevelException implements CascadingException<OpenEngineException>
{
   private static final long serialVersionUID = -7632895529879929852L;

   protected List<OpenEngineException> exceptionCascade = new LinkedList<OpenEngineException>();

   public RouteException(OenContext oenContext)
   {
      super(oenContext);
   }

   public RouteException(FlowMessageContext messageContext)
   {
      super(messageContext);
   }

   public RouteException(Exception parentException, FlowMessageContext messageContext)
   {
      super(parentException, messageContext);
   }

   public RouteException(String message, FlowMessageContext messageContext)
   {
      super(message, messageContext);
   }

   public Collection<OpenEngineException> getExceptionCascade()
   {
      return exceptionCascade;
   }
}
