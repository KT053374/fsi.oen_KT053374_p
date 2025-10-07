package com.cerner.fsi.oen.model.connection.test;

import com.cerner.fsi.oen.model.connection.BaseConnectionProperties;
import com.cerner.fsi.oen.model.connection.ConnectionProperties;
import com.cerner.fsi.oen.model.connection.TransactionalConnectionProperties;

public class StringListTestConnectionProperties extends BaseConnectionProperties implements
      StringListTestConnectionAdapterDescriptor, TransactionalConnectionProperties
{
   private static final long serialVersionUID = 5014161718775645007L;

   private boolean transactionsEnabled = DEFAULT_TRANSACTIONS_ENABLED;

   public StringListTestConnectionProperties()
   {
   }

   public StringListTestConnectionProperties(boolean transactionsEnabled, long prepareConnectionTimeout,
         long closeConversationTimeout)
   {
      super(prepareConnectionTimeout, closeConversationTimeout);
      this.transactionsEnabled = transactionsEnabled;
   }

   @Override
   public boolean isTransactionsEnabled()
   {
      return transactionsEnabled;
   }

   @Override
   public void setTransactionsEnabled(boolean transactionsEnabled)
   {
      this.transactionsEnabled = transactionsEnabled;
   }

   @Override
   public ConnectionProperties clone()
   {
      return new StringListTestConnectionProperties(transactionsEnabled, prepareConnectionTimeout, closeConversationTimeout);
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = super.hashCode();
      result = prime * result + (transactionsEnabled ? 1231 : 1237);
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (!super.equals(obj))
      {
         return false;
      }
      if (!(obj instanceof StringListTestConnectionProperties))
      {
         return false;
      }
      StringListTestConnectionProperties other = (StringListTestConnectionProperties) obj;
      if (transactionsEnabled != other.transactionsEnabled)
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "StringListTestConnectionProperties [transactionsEnabled=" + transactionsEnabled + ", messagePattern="
            + ", prepareConnectionTimeout=" + prepareConnectionTimeout + ", closeConversationTimeout=" + closeConversationTimeout
            + "]";
   }

}
