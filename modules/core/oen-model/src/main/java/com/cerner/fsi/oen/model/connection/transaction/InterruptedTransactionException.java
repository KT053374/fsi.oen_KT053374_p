package com.cerner.fsi.oen.model.connection.transaction;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.interruptedtransactionexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.interruptedtransactionexception.description")
public class InterruptedTransactionException extends TransactionException
{
   private static final long serialVersionUID = -1831676505029271665L;

   public InterruptedTransactionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public InterruptedTransactionException(Transaction transaction)
   {
      super(transaction);
   }

   public InterruptedTransactionException(Exception parentException, Transaction transaction)
   {
      super(parentException, transaction);
   }

   public InterruptedTransactionException(String message, Transaction transaction)
   {
      super(message, transaction);
   }
}
