package com.cerner.fsi.oen.model.connection;

import com.cerner.fsi.oen.model.work.OenWork;

public interface PushBasedConnectionAdapter<P extends ConnectionProperties> extends ConnectionAdapter<P>
{
   OenWork getConnectWork();

   void setConnectWork(OenWork connector);
}
