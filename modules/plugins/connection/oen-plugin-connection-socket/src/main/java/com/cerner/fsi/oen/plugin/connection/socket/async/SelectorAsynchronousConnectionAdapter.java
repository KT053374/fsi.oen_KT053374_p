
package com.cerner.fsi.oen.plugin.connection.socket.async;

import com.cerner.fsi.oen.model.connection.AsynchronousConnectionAdapter;

public interface SelectorAsynchronousConnectionAdapter extends AsynchronousConnectionAdapter
{
   SelectorWorker getSelectorWorker();
}
