package com.cerner.fsi.oen.plugin.connection.webservice;

public class HelloServiceImpl implements HelloServicePortType
{
   public String sayHello(String name)
   {
      return "hello, " + name + ".";
   }

   public HelloResponse sayHelloObject(HelloRequest name)
   {
      HelloResponse hello = new HelloResponse();

      hello.setGreeting("hello, " + name.getName() + ".");

      System.err.println("HELLO: " + name.getName());

      return hello;
   }
}
