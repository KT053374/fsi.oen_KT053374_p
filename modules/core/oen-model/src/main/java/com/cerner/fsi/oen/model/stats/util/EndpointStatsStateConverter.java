package com.cerner.fsi.oen.model.stats.util;

import com.cerner.fsi.oen.model.connection.ConnectionAdapter;
import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.stats.EndpointStats.ConnectionState;

public class EndpointStatsStateConverter
{
   public static int convertConnectionState(Endpoint endpoint)
   {
      final ConnectionAdapter<?> connectionAdapter = endpoint.getConnectionAdapter();

      if (connectionAdapter == null || connectionAdapter.isInactive())
      {
         return ConnectionState.DISCONNECTED.ordinal();
      }

      if (connectionAdapter.isInactivating())
      {
         return ConnectionState.DISCONNECTING.ordinal();
      }

      if (connectionAdapter.getConnections().size() == 0 && connectionAdapter.isPreparingConnection())
      {
         return ConnectionState.CONNECTING.ordinal();
      }

      // Only other possible state.
      return ConnectionState.CONNECTED.ordinal();
   }
}
