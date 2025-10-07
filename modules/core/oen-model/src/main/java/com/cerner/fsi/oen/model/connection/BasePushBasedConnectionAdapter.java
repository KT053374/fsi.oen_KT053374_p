package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.work.OenWork;

public abstract class BasePushBasedConnectionAdapter<P extends ConnectionProperties> extends BaseConnectionAdapter<P> implements
      PushBasedConnectionAdapter<P>
{
   protected OenWork connectWork;

   public BasePushBasedConnectionAdapter()
   {
   }

   public BasePushBasedConnectionAdapter(Endpoint endpoint)
   {
      super(endpoint);
   }

   public OenWork getConnectWork()
   {
      return connectWork;
   }

   public void setConnectWork(OenWork connectWork)
   {
      this.connectWork = connectWork;
   }
}
