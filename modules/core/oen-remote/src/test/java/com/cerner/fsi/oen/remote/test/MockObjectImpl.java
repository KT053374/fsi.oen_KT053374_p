package com.cerner.fsi.oen.remote.test;

public class MockObjectImpl implements MockObject
{
   private String data;

   public MockObjectImpl(String data)
   {
      this.data = data;
   }

   public String getData()
   {
      return data;
   }

   public void setData(String data)
   {
      this.data = data;
   }
}