package com.cerner.fsi.oen.model.message.payload;

public abstract class MessagePayloadTypeConverter<F, T>
{
   protected final Class<F> from;

   protected final Class<T> to;

   public MessagePayloadTypeConverter(Class<F> from, Class<T> to)
   {
      this.from = from;
      this.to = to;
   }

   public Class<F> getFromType()
   {
      return from;
   }

   public Class<T> getToType()
   {
      return to;
   }

   public abstract T convert(Object content) throws UnsupportedTypeConversionException;

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((from == null) ? 0 : from.hashCode());
      result = prime * result + ((to == null) ? 0 : to.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (obj == null)
      {
         return false;
      }

      if (getClass() != obj.getClass())
      {
         return false;
      }

      MessagePayloadTypeConverter<?, ?> other = (MessagePayloadTypeConverter<?, ?>) obj;

      if (from == null)
      {
         if (other.from != null)
         {
            return false;
         }
      }
      else if (!from.equals(other.from))
      {
         return false;
      }

      if (to == null)
      {
         if (other.to != null)
         {
            return false;
         }
      }
      else if (!to.equals(other.to))
      {
         return false;
      }

      return true;
   }

}
