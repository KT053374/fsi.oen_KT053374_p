package com.cerner.fsi.oen.millennium.ejs.service;

import com.cerner.system.enterprise.server.Server;
import com.cerner.system.enterprise.server.ServerException;
import com.cerner.system.enterprise.server.ServerReply;
import com.cerner.system.enterprise.server.ServerRequest;

public class OenComServiceTest2 extends Server
{

   public void handleOenComService2(ServerRequest request, ServerReply reply) throws ServerException
   {
      OenComService2 oenComService2 = new OenComService2();
      oenComService2.handleOenComService2(request, reply);
   }
}
