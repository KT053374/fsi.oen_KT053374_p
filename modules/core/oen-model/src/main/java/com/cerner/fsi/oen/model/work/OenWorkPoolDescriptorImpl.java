package com.cerner.fsi.oen.model.work;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.work.WorkPoolDescriptorImpl;

public class OenWorkPoolDescriptorImpl extends WorkPoolDescriptorImpl implements OenWorkPoolDescriptor
{
   private static final long serialVersionUID = -9191973951349660633L;
   
   private OenContext oenContext;
   
   public OenWorkPoolDescriptorImpl()
   {
   }
   
   public OenContext getOenContext()
   {
      return oenContext;
   }
   
   public void setOenContext(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }
}
