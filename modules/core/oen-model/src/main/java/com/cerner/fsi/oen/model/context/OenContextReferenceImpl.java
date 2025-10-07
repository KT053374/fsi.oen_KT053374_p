package com.cerner.fsi.oen.model.context;

public class OenContextReferenceImpl implements OenContextReference
{
   private final OenContext oenContext;

   public OenContextReferenceImpl(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   @Override
   public OenContext getOenContext()
   {
      return oenContext;
   }

   @Override
   public String getName()
   {
      return "{Ref:" + oenContext.getName() + "}";
   }
}
