package com.cerner.fsi.oen.model.message.payload;

import static com.cerner.fsi.oen.model.message.payload.MessagePayloadBuilder.verifyContentAssignableToType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.util.ReflectionUtils;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public class MessagePayloadImpl<C> implements MessagePayload<C>
{
   private static final Logger log = LoggerFactory.getLogger("oen.type_converter");

   private final List<MessagePayloadTypeConverter<?, ?>> registeredTypeConverters = new ArrayList<MessagePayloadTypeConverter<?, ?>>(
         4);

   private final Class<C> type;

   private final C content;

   public MessagePayloadImpl(Class<C> type, C content)
   {
      verifyContentAssignableToType(type, content);

      this.type = type;
      this.content = content;

      registerTypeConverter(new RootMessagePayloadTypeConverter<C>(type));
   }

   @SuppressWarnings("unchecked")
   public MessagePayloadImpl(MessagePayload<C> messagePayload)
   {
      this(messagePayload, (C) ReflectionUtils.clone(messagePayload.getContent()));
   }

   public MessagePayloadImpl(MessagePayload<C> messagePayload, C content)
   {
      this(messagePayload, messagePayload.getContentType(), content);
   }

   public MessagePayloadImpl(MessagePayload<?> messagePayload, Class<C> type, C content)
   {
      this.type = type;
      this.content = (C) content;
      registerTypeConverter(new RootMessagePayloadTypeConverter<C>(type));
      this.registeredTypeConverters.addAll(messagePayload.getTypeConverters(null, null));
   }

   @Override
   public synchronized <T> boolean isContentAvailable(Class<T> type, MessagePayloadTypeConverter<?, ?>... typeConverters)
   {
      Object content = null;
      try
      {
         content = getContent(type, typeConverters);
      }
      catch (UnsupportedTypeConversionException e)
      {
      }

      return content != null;
   }

   @Override
   public C getContent()
   {
      return content;
   }

   @Override
   public synchronized <T> T getContent(Class<T> type, MessagePayloadTypeConverter<?, ?>... typeConverters)
         throws UnsupportedTypeConversionException
   {
      // Construct a list of all type converters, first the passed ones, then the registered ones,
      // as the passed will take precedence over the registered.
      final List<MessagePayloadTypeConverter<?, ?>> allTypeConverters = new ArrayList<MessagePayloadTypeConverter<?, ?>>(
            typeConverters.length + registeredTypeConverters.size());

      for (MessagePayloadTypeConverter<?, ?> typeConverter : typeConverters)
      {
         if (typeConverter != null)
         {
            allTypeConverters.add(typeConverter);
         }
      }

      allTypeConverters.addAll(registeredTypeConverters);

      final List<MessagePayloadTypeConverter<?, ?>> visitedTypeConverters = new ArrayList<MessagePayloadTypeConverter<?, ?>>(
            allTypeConverters.size());

      return getContent0(type, allTypeConverters, visitedTypeConverters);
   }

   @SuppressWarnings("unchecked")
   private <T> T getContent0(final Class<T> type, final List<MessagePayloadTypeConverter<?, ?>> typeConverters,
         List<MessagePayloadTypeConverter<?, ?>> visitedTypeConverters) throws UnsupportedTypeConversionException
   {
      if (content == null)
      {
         return null;
      }

      // Copy so that branches in the recursive call stack don't modify each other's visitation
      // path.
      visitedTypeConverters = new ArrayList<MessagePayloadTypeConverter<?, ?>>(visitedTypeConverters);

      final Iterator<MessagePayloadTypeConverter<?, ?>> typeConverterIt = typeConverters.iterator();

      boolean repeat = false;
      do
      {
         // Try to find a type converter that converts to the passed type.
         final MessagePayloadTypeConverter<?, ?> tc = getTypeConverter(type, typeConverterIt, visitedTypeConverters);

         if (tc != null)
         {
            // If the type converter is the root, return the content.
            if (tc instanceof RootMessagePayloadTypeConverter)
            {
               if (log.isTraceEnabled())
               {
                  log.trace(OenModelI18n.get("oen.message.payload.conversion_path_found",
                        buildConversionPathString(visitedTypeConverters)));
               }

               return (T) content;
            }

            // Bread-crumb.
            visitedTypeConverters.add(tc);

            // Attempt this recursive call path.
            try
            {
               return (T) tc.convert(getContent0(tc.getFromType(), typeConverters, visitedTypeConverters));
            }
            catch (UnsupportedTypeConversionException e)
            {
               if (log.isTraceEnabled())
               {
                  log.trace("", e);
               }
            }
         }

         // Bad path, is another one possible?
         repeat = typeConverterIt.hasNext();
      } while (repeat);

      throw new UnsupportedTypeConversionException("type = " + type.getName() + " [content = " + content.getClass().getSimpleName()
            + ", typeConverters = " + typeConverters + "]");
   }

   private final MessagePayloadTypeConverter<?, ?> getTypeConverter(Class<?> toType,
         Iterator<MessagePayloadTypeConverter<?, ?>> typeConverterIt, List<MessagePayloadTypeConverter<?, ?>> visitedTypeConverters)
   {
      while (typeConverterIt.hasNext())
      {
         MessagePayloadTypeConverter<?, ?> typeConverter = typeConverterIt.next();
         if (!visitedTypeConverters.contains(typeConverter) && toType.getName().equals(typeConverter.getToType().getName()))
         {
            return typeConverter;
         }
      }

      return null;
   }

   @Override
   public synchronized void registerTypeConverter(MessagePayloadTypeConverter<?, ?> typeConverter)
   {
      if (typeConverter == null)
      {
         throw new NullPointerException("[typeConverter = null]");
      }

      registeredTypeConverters.add(typeConverter);
   }

   @Override
   public synchronized Collection<MessagePayloadTypeConverter<?, ?>> getTypeConverters(Class<?> fromType, Class<?> toType)
   {
      Collection<MessagePayloadTypeConverter<?, ?>> matchingTypeConveters = new LinkedList<MessagePayloadTypeConverter<?, ?>>();

      for (MessagePayloadTypeConverter<?, ?> typeConverter : registeredTypeConverters)
      {
         if (typeConverter instanceof RootMessagePayloadTypeConverter)
         {
            continue;
         }

         if ((fromType == null || typeConverter.getFromType().getName().equals(fromType.getName()))
               && (toType == null || typeConverter.getToType().getName().equals(toType.getName())))
         {
            matchingTypeConveters.add(typeConverter);
         }
      }

      return matchingTypeConveters;
   }

   @Override
   public Class<C> getContentType()
   {
      return type;
   }

   private static String buildConversionPathString(List<MessagePayloadTypeConverter<?, ?>> visitedTypeConverters)
   {
      StringBuilder stringBuilder = new StringBuilder();

      for (int i = visitedTypeConverters.size() - 1; i >= 0; i--)
      {
         stringBuilder.append(visitedTypeConverters.get(i).getToType());
         if (i > 0)
            stringBuilder.append(" -> ");
      }

      return stringBuilder.toString();
   }

   private static final class RootMessagePayloadTypeConverter<T> extends MessagePayloadTypeConverter<T, T>
   {
      public RootMessagePayloadTypeConverter(Class<T> rootType)
      {
         super(rootType, rootType);
      }

      @Override
      public final T convert(Object content)
      {
         throw new UnsupportedOperationException();
      }
   }
}
