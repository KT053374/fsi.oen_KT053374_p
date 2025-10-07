package com.cerner.fsi.oen.model.connection.transaction;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.ActivateConnectionAdapterException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.activatetransactionadapterexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.activatetransactionadapterexception.description")
public class ActivateTransactionAdapterException extends ActivateConnectionAdapterException
{
   private static final long serialVersionUID = -6087604715276045584L;

   public ActivateTransactionAdapterException(OenContext oenContext)
   {
      super(oenContext);
   }

   public ActivateTransactionAdapterException(Endpoint endpoint)
   {
      super(endpoint);
   }

   public ActivateTransactionAdapterException(Exception parentException, Endpoint endpoint)
   {
      super(parentException, endpoint);
   }

   public ActivateTransactionAdapterException(String message, Endpoint endpoint)
   {
      super(message, endpoint);
   }
}
