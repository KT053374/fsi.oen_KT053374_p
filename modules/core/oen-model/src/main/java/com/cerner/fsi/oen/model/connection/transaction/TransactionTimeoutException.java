package com.cerner.fsi.oen.model.connection.transaction;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.transactiontimeoutexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.transactiontimeoutexception.description")
public class TransactionTimeoutException extends TransactionException
{
   private static final long serialVersionUID = -3159269845653296856L;

   public TransactionTimeoutException(OenContext oenContext)
   {
      super(oenContext);
   }

   public TransactionTimeoutException(Exception parentException, Transaction transaction)
   {
      super(parentException, transaction);
   }

   public TransactionTimeoutException(String message, Transaction transaction)
   {
      super(message, transaction);
   }

   public TransactionTimeoutException(Transaction transaction)
   {
      super(transaction);
   }
}
