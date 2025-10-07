package com.cerner.fsi.oen.model.work;

import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.work.WorkManager;

public class OenWorkManager extends WorkManager<OenWork>
{
   public static final String PROCESSOR_POOL = "process";

   public static final String CONNECTOR_POOL = "connect";

   public static final String RECEIVER_POOL = "receive";

   public static final String SELECTOR_POOL = "select";

   public static final String RECOVER_POOL = "recover";

   private final OenContext oenContext;

   public OenWorkManager(OenContext oenContext)
   {
      this.oenContext = oenContext;
   }

   public static boolean isRestrictedWorkPool(String poolName)
   {
      return OenWorkManager.CONNECTOR_POOL.equals(poolName) || OenWorkManager.PROCESSOR_POOL.equals(poolName)
            || OenWorkManager.RECEIVER_POOL.equals(poolName) || OenWorkManager.SELECTOR_POOL.equals(poolName);
   }

   public OenContext getOenContext()
   {
      return oenContext;
   }
}
