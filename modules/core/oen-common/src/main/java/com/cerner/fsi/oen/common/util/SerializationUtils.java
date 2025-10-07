package com.cerner.fsi.oen.common.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SerializationUtils
{
   private static final ClassLoader defaultClassLoader = SerializationUtils.class.getClassLoader();

   private static final Logger log = LoggerFactory.getLogger(SerializationUtils.class);

   public static byte[] serialize(Object object) throws IOException
   {
      final ByteArrayOutputStream baos = new ByteArrayOutputStream();
      final ObjectOutputStream out = new ObjectOutputStream(baos);

      out.writeObject(object);
      out.close();

      return baos.toByteArray();
   }

   public static Object deserialize(byte[] bytes) throws IOException, ClassNotFoundException, ClassCastException
   {
      return deserialize(bytes, null);
   }

   public static Object deserialize(byte[] bytes, ClassLoader classLoader) throws IOException, ClassNotFoundException,
         ClassCastException
   {
      final ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes));

      final ClassLoader savedClassLoader = Thread.currentThread().getContextClassLoader();
      Thread.currentThread().setContextClassLoader(classLoader != null ? classLoader : defaultClassLoader);

      try
      {
         try
         {
            return in.readObject();
         }
         finally
         {
            in.close();
         }
      }
      finally
      {
         Thread.currentThread().setContextClassLoader(savedClassLoader);
      }
   }

   private static class ObjectInputStream extends java.io.ObjectInputStream
   {
      public ObjectInputStream(InputStream in) throws IOException
      {
         super(in);
      }

      public Class<?> resolveClass(ObjectStreamClass desc) throws ClassNotFoundException
      {
         String name = desc.getName();
         ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
         try
         {
            return Class.forName(name, false, classLoader);
         }
         catch (ClassNotFoundException e)
         {
            Class<?> clazz = primitiveClasses.get(name);
            if (clazz != null)
            {
               return clazz;
            }
            else
            {
               throw e;
            }
         }
      }
   }

   private static final HashMap<String, Class<?>> primitiveClasses = new HashMap<String, Class<?>>(8, 1.0F);
   static
   {
      primitiveClasses.put("boolean", boolean.class);
      primitiveClasses.put("byte", byte.class);
      primitiveClasses.put("char", char.class);
      primitiveClasses.put("short", short.class);
      primitiveClasses.put("int", int.class);
      primitiveClasses.put("long", long.class);
      primitiveClasses.put("float", float.class);
      primitiveClasses.put("double", double.class);
      primitiveClasses.put("void", void.class);
   }
}
