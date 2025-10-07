package com.cerner.fsi.oen.http.server;

import java.io.IOException;

import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServerConnectionKey;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletInputStream;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletOutputStream;
import com.cerner.fsi.oen.http.server.BaseHttpServerConnection.HttpServletParameters;
import com.cerner.fsi.oen.work.Work;

public interface HttpServerConnection
{
   void service(HttpServletParameters httpServletParameters);
   
   void close() throws IOException;
   
   HttpServletParameters getHttpServletParameters();

   HttpServletInputStream getHttpServletInputStream();

   HttpServletOutputStream getHttpServletOutputStream();
   
   HttpServerConnectionKey getConnectionKey();
   
   void setReceiveWork(Work work);
}