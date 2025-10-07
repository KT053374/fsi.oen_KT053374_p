package com.cerner.fsi.oen.work;

import java.io.Serializable;
import java.util.concurrent.Executor;

import com.cerner.fsi.oen.common.state.Nameable;

public class WorkPool implements Serializable, Nameable
{
   private static final long serialVersionUID = 5824215742773061178L;

   protected final WorkManagerExecutor executor;

   private final WorkPoolDescriptor descriptor;

   public WorkPool(WorkPoolDescriptor descriptor, WorkManagerExecutor executor)
   {
      this.executor = executor;
      this.descriptor = descriptor;
   }

   @Override
   public String getName()
   {
      return descriptor.getName();
   }

   public Executor getExecutor()
   {
      return executor;
   }

   public WorkPoolDescriptor getDescriptor()
   {
      return descriptor;
   }

   @Override
   public boolean equals(Object obj)
   {
      return (obj instanceof WorkPool && ((WorkPool) obj).getName().equals(getName()));
   }

   @Override
   public String toString()
   {
      return "WorkPool [descriptor=" + descriptor + "]";
   }

}
