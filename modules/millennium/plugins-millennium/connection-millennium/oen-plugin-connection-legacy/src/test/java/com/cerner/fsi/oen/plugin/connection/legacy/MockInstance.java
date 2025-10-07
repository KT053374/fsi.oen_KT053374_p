package com.cerner.fsi.oen.plugin.connection.legacy;

import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.ElementNotFoundException;
import com.cerner.system.enterprise.data.Declaration;
import com.cerner.system.enterprise.data.IndexOutOfRangeException;
import com.cerner.system.enterprise.data.Type;
import com.cerner.system.enterprise.data.IncompatibleTypeException;
import com.cerner.system.enterprise.data.Sequence;
import com.cerner.system.enterprise.data.decl.StructDeclaration;

import java.util.Date;
import java.util.HashMap;

public class MockInstance implements Instance
{

   private HashMap decl;

   public MockInstance()
   {
      decl = new HashMap();
   }

   @Override
   public StructDeclaration getDeclaration()
   {
      return null;
   }

   @Override
   public Declaration getDeclaration(String name) throws ElementNotFoundException
   {
      return null;
   }

   @Override
   public Declaration getDeclaration(int index) throws IndexOutOfRangeException
   {
      return null;
   }

   @Override
   public Type getType(String name) throws ElementNotFoundException
   {
      return null;
   }

   @Override
   public Type getType(int index) throws IndexOutOfRangeException
   {
      return null;
   }

   @Override
   public int getIndex(String name) throws ElementNotFoundException
   {
      return 0;
   }

   @Override
   public Instance getStruct(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public Instance getStruct(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public char getChar(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public char getChar(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setChar(String name, char value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setChar(int index, char value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public char getUChar(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public char getUChar(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setUChar(String name, char value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setUChar(int index, char value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public int getShort(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public int getShort(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setShort(String name, int value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setShort(int index, int value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public int getUShort(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public int getUShort(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setUShort(String name, int value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setUShort(int index, int value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public long getLong(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public long getLong(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setLong(String name, long value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setLong(int index, long value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public long getULong(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public long getULong(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setULong(String name, long value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setULong(int index, long value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public float getFloat(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public float getFloat(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setFloat(String name, float value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setFloat(int index, float value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public double getDouble(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public double getDouble(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return 0;
   }

   @Override
   public void setDouble(String name, double value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setDouble(int index, double value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public String getString(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return (String) decl.get(name);
   }

   @Override
   public String getString(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return (String) decl.get(index);
   }

   @Override
   public void setString(String name, String value) throws ElementNotFoundException, IncompatibleTypeException
   {
      decl.put(name, value);
   }

   @Override
   public void setString(int index, String value) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      decl.put(index, value);
   }

   @Override
   public byte[] getAsIs(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return new byte[0];
   }

   @Override
   public byte[] getAsIs(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return new byte[0];
   }

   @Override
   public void setAsIs(String name, byte[] value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setAsIs(int index, byte[] value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public Date getDate(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public Date getDate(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public void setDate(String name, Date value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setDate(int index, Date value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public Sequence getList(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public Sequence getList(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public Sequence setList(String name, StructDeclaration decl) throws ElementNotFoundException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public Sequence setList(int index, StructDeclaration decl) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public Instance getPointer(String name) throws ElementNotFoundException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public Instance getPointer(int index) throws IndexOutOfRangeException, IncompatibleTypeException
   {
      return null;
   }

   @Override
   public void setPointer(String name, Instance value) throws ElementNotFoundException, IncompatibleTypeException
   {

   }

   @Override
   public void setPointer(int index, Instance value) throws IndexOutOfRangeException, IncompatibleTypeException
   {

   }

   @Override
   public boolean exists(String name)
   {
      return false;
   }

   @Override
   public boolean hasField(String name)
   {
      return false;
   }

   @Override
   public boolean hasField(int index) throws IndexOutOfRangeException
   {
      return false;
   }

   @Override
   public void clear()
   {

   }

   @Override
   public void clear(String name) throws ElementNotFoundException
   {

   }

   @Override
   public void clear(int index) throws IndexOutOfRangeException
   {

   }
}
