package com.cerner.fsi.oen.model.connection.transaction;

import java.util.Collection;
import java.util.LinkedList;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.event.framework.CascadingException;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.event.transactionexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.event.transactionexception.description")
public class TransactionException extends BaseProcessLevelException implements CascadingException<TransactionException>
{
   private static final long serialVersionUID = -5794968122193025762L;

   private Transaction transaction;

   private final Collection<TransactionException> exceptionCascade = new LinkedList<TransactionException>();

   public TransactionException(OenContext oenContext)
   {
      super(oenContext);
   }

   public TransactionException(Transaction transaction)
   {
      super(transaction.getMessageContext());
      this.transaction = transaction;
   }

   public TransactionException(Exception parentException, Transaction transaction)
   {
      super(parentException, transaction.getMessageContext());
      this.transaction = transaction;
   }

   public TransactionException(String message, Transaction transaction)
   {
      super(message, transaction.getMessageContext());
      this.transaction = transaction;
   }

   public Transaction getTransaction()
   {
      return transaction;
   }

   public Collection<TransactionException> getExceptionCascade()
   {
      return exceptionCascade;
   }
}
