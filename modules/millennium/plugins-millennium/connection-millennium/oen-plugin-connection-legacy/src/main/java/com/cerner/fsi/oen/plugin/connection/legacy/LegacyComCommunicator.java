package com.cerner.fsi.oen.plugin.connection.legacy;

import java.io.IOException;

import com.cerner.fsi.oen.common.state.Initializable;
import com.cerner.fsi.oen.plugin.connection.legacy.util.MessageInfo;

/**
 * @author [System Integration]
 */
public interface LegacyComCommunicator extends Initializable
{
   void send(LegacyComRequest request) throws IOException;

   LegacyComCommunicatorConfig getConfig();

   public class LegacyComRequest
   {
      public MessageInfo messageInfo;

      public byte[] message;
   }
}
