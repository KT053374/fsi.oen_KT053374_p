package com.cerner.fsi.oen.millennium.ejs.service;

import com.cerner.system.enterprise.server.Server;
import com.cerner.system.enterprise.server.ServerException;
import com.cerner.system.enterprise.server.ServerReply;
import com.cerner.system.enterprise.server.ServerRequest;

public class OenComServiceTest extends Server
{
   public void handleOenComService1(ServerRequest request, ServerReply reply) throws ServerException
   {
      OenComService1 oenComService1 = new OenComService1();   
      oenComService1.handleOenComService1(request, reply);
   }

}
