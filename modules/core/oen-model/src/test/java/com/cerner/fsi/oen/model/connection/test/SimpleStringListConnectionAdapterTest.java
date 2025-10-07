package com.cerner.fsi.oen.model.connection.test;

import java.io.InputStream;
import java.io.OutputStream;

import org.junit.Before;

import com.cerner.fsi.oen.model.connection.BaseSimpleSourceEndpointConnectionAdapterTest;
import com.cerner.fsi.oen.model.connection.test.StringListTestService.StringListTestPipe;
import com.cerner.fsi.oen.model.protocol.EolProtocol;
import org.junit.Ignore;

@Ignore
public class SimpleStringListConnectionAdapterTest extends
      BaseSimpleSourceEndpointConnectionAdapterTest<StringListTestConnectionAdapter, EolProtocol>
{
   StringListTestService stringListTestService;

   @Override
   @Before
   public void setUp() throws Exception
   {
      stringListTestService = new StringListTestService();

      super.setUp();
   }

   @Override
   protected StringListTestConnectionAdapter createConnectionAdapter()
   {
      StringListTestConnectionAdapter connectionAdapter = new StringListTestConnectionAdapter();
      connectionAdapter.setStringListTestService(stringListTestService);

      return connectionAdapter;
   }

   @Override
   protected EolProtocol createProtocol()
   {
      return new EolProtocol();
   }

   @Override
   protected ExternalTestSender createExternalTestConnection()
   {
      return new ExternalTestSender()
      {
         @Override
         protected void openConnection() throws Exception
         {
            StringListTestPipe testPipe = stringListTestService.createTestPipe(connectionId);
            testPipe.waitForConnection(WAIT_TIME);
         }

         @Override
         protected void closeConnection() throws Exception
         {
            StringListTestPipe testPipe = stringListTestService.getTestPipe(connectionId);
            testPipe.closeExternal();
         }

         @Override
         protected InputStream getInputStream()
         {
            StringListTestPipe testPipe = stringListTestService.getTestPipe(connectionId);
            return testPipe.writerPipe.sink;
         }

         @Override
         protected OutputStream getOutputStream()
         {
            StringListTestPipe testPipe = stringListTestService.getTestPipe(connectionId);
            return testPipe.readerPipe.source;
         }
      };
   }
}
