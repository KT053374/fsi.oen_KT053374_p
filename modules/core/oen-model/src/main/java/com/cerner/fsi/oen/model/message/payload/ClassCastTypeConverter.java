package com.cerner.fsi.oen.model.message.payload;

public class ClassCastTypeConverter<F, T> extends MessagePayloadTypeConverter<F, T>
{
   public ClassCastTypeConverter(Class<F> from, Class<T> to)
   {
      super(from, to);
   }

   @SuppressWarnings("unchecked")
   public T convert(Object content) throws UnsupportedTypeConversionException
   {
      try
      {
         return (T) content;
      }
      catch (ClassCastException e)
      {
         throw new UnsupportedTypeConversionException(e);
      }
   }
}
