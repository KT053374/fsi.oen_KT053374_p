package com.cerner.fsi.oen.config;

import java.util.LinkedList;
import java.util.List;

public class DeleteException extends IllegalStateException
{
   private static final long serialVersionUID = 4293142838530061450L;

   private List<Throwable> causes = new LinkedList<Throwable>();

   public DeleteException()
   {
      super();
   }

   public DeleteException(String s)
   {
      super(s);
   }

   public List<Throwable> getCauses()
   {
      return causes;
   }

   public Throwable getCause()
   {
      return causes.size() > 0 ? causes.get(0) : null;
   }
}
