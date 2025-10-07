package com.cerner.fsi.oen.webservice.client;

import com.cerner.fsi.oen.plugin.connection.webservice.HelloRequest;
import com.cerner.fsi.oen.plugin.connection.webservice.HelloResponse;
import com.cerner.fsi.oen.plugin.connection.webservice.HelloServicePortType;

public class HelloServiceImpl implements HelloServicePortType
{
   public static final String HAPPY_PATH_NAME = "Mr. Test";

   public static final String FAULT_PATH_NAME = "Mr. Fault";

   public String sayHello(String name)
   {
      return "hello, " + name + ".";
   }

   public HelloResponse sayHelloObject(HelloRequest name)
   {
      System.err.println("HELLO: " + name.getName());

      if (FAULT_PATH_NAME.equals(name.getName()))
      {
         throw new IllegalArgumentException(name.getName());
      }

      HelloResponse hello = new HelloResponse();

      hello.setGreeting("hello, " + name.getName() + ".");

      return hello;
   }
}
