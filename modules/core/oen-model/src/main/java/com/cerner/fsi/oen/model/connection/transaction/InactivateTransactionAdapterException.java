package com.cerner.fsi.oen.model.connection.transaction;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.InactivateConnectionAdapterException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.inactivatetransactionadapterexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.inactivatetransactionadapterexception.description")
public class InactivateTransactionAdapterException extends InactivateConnectionAdapterException
{
   private static final long serialVersionUID = 2490592135869717784L;

   public InactivateTransactionAdapterException(OenContext oenContext)
   {
      super(oenContext);
   }

   public InactivateTransactionAdapterException(Endpoint endpoint)
   {
      super(endpoint);
   }

   public InactivateTransactionAdapterException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public InactivateTransactionAdapterException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }
}
