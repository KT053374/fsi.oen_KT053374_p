package com.cerner.fsi.oen.model.connection.transaction;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.rollbacktransactionexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.rollbacktransactionexception.description")
public class RollbackTransactionException extends TransactionException
{
   private static final long serialVersionUID = -2003931675405337238L;

   public RollbackTransactionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public RollbackTransactionException(Transaction transaction)
   {
      super(transaction);
   }

   public RollbackTransactionException(Exception parentException, Transaction transaction)
   {
      super(parentException, transaction);
   }

   public RollbackTransactionException(String message, Transaction transaction)
   {
      super(message, transaction);
   }
}
