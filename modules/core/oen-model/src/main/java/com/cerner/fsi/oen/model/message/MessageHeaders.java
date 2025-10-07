package com.cerner.fsi.oen.model.message;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.ArrayUtils;

import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public class MessageHeaders implements MessageHeaderConstants
{
   private final Map<String, Object> headers;

   private MessageHeaders parent;

   public MessageHeaders()
   {
      this(null);
   }

   public MessageHeaders(Map<String, Object> headers)
   {
      this.headers = headers == null ? new HashMap<String, Object>(0) : headers;
   }

   public synchronized Object getRequired(String header)
   {
      return getRequired(true, header);
   }

   public synchronized Object getRequired(boolean includeParents, String header)
   {
      Object value = get(includeParents, header);
      if (value == null)
      {
         throw new IllegalStateException(OenModelI18n.get("oen.message.err.header_required", header));
      }
      return value;
   }

   public synchronized Object get(String header)
   {
      return get(true, header);
   }

   public synchronized Object get(boolean includeParents, String header)
   {
      Object value = headers.get(header);
      if (value != null)
      {
         return value;
      }
      else
      {
         return parent != null ? parent.get(header) : null;
      }
   }

   public synchronized void set(String header, Object value)
   {
      headers.put(header, value);
   }

   public synchronized void setAll(Map<String, Object> setHeaders)
   {
      if (setHeaders != null)
      {
         headers.putAll(setHeaders);
      }
   }

   @SuppressWarnings({ "unchecked", "rawtypes" })
   public synchronized void append(String header, Object value)
   {
      boolean isNewValueCollection = value instanceof Collection;
      boolean isNewValueArray = value != null && value.getClass().isArray();

      Object existingValue = get(header);
      if (existingValue != null)
      {
         if (existingValue instanceof Collection)
         {
            if (isNewValueCollection)
            {
               ((Collection) existingValue).addAll((Collection) value);
            }
            else if (isNewValueArray)
            {
               ((Collection) existingValue).addAll(Arrays.asList((Object[]) value));
            }
            else
            {
               ((Collection) existingValue).add(value);
            }
         }
         else
         {
            Class<?> existingValueClass = existingValue.getClass();
            if (existingValueClass.isArray())
            {
               int newValueLength = isNewValueCollection ? ((Collection) value).size() : isNewValueArray ? Array.getLength(value)
                     : 1;

               int newArrayLength = Array.getLength(existingValue) + newValueLength;
               Object replacementValue = Array.newInstance(existingValueClass.getComponentType(), newArrayLength);
               for (int i = 0; i < newArrayLength - newValueLength; i++)
               {
                  Array.set(replacementValue, i, Array.get(existingValue, i));
               }

               if (isNewValueCollection)
               {
                  Collection newValueCollection = ((Collection) value);
                  int i = newArrayLength - newValueLength;
                  for (Object newValue : newValueCollection)
                  {
                     Array.set(replacementValue, i++, newValue);
                  }
               }
               else if (isNewValueArray)
               {
                  for (int i = 0; i < newValueLength; i++)
                  {
                     int existingValueIndex = newArrayLength - newValueLength + i;
                     Array.set(replacementValue, existingValueIndex, Array.get(value, i));
                  }
               }
               else
               {
                  Array.set(replacementValue, newArrayLength - 1, value);
               }

               set(header, replacementValue);
            }
            else
            {
               throw new IllegalArgumentException();
            }
         }
      }
      else
      {
         set(header, value);
      }
   }

   public synchronized void clear(String header)
   {
      clear(false, header);
   }

   public synchronized void clear(boolean includeParents, String header)
   {
      headers.remove(header);

      if (includeParents && parent != null)
      {
         parent.clear(true, header);
      }
   }

   public synchronized boolean isHeaderSet(String header)
   {
      return isHeaderSet(true, header);
   }

   public synchronized boolean isHeaderSet(boolean includeParents, String header)
   {
      return headers.containsKey(header) || (includeParents && parent != null && parent.isHeaderSet(header));
   }

   public synchronized void merge(MessageHeaders messageHeaders)
   {
      Map<String, Object> headers = (messageHeaders.parent == parent ? new HashMap<String, Object>(messageHeaders.headers)
            : messageHeaders.getAll());
      headers.putAll(this.headers);
      this.headers.putAll(headers);
   }

   public synchronized Map<String, Object> getAll()
   {
      return getAll(true);
   }

   public synchronized Map<String, Object> getAll(boolean includeParents)
   {
      Map<String, Object> headers = includeParents && parent != null ? parent.getAll() : new HashMap<String, Object>(
            this.headers.size());
      headers.putAll(this.headers);
      return headers;
   }

   public synchronized <T> Map<String, T> getAll(Class<T> type)
   {
      return getAll(true, type);
   }

   @SuppressWarnings("unchecked")
   public synchronized <T> Map<String, T> getAll(boolean includeParents, Class<T> type)
   {
      Map<String, Object> headers = getAll(includeParents);
      Map<String, T> typeHeaders = new HashMap<String, T>(headers.size());
      for (Entry<String, Object> headerEntry : headers.entrySet())
      {
         Object value = headerEntry.getValue();
         if (value != null && type.isAssignableFrom(value.getClass()))
         {
            typeHeaders.put(headerEntry.getKey(), (T) value);
         }
      }
      return typeHeaders;
   }

   public synchronized Map<String, Object> getAll(String predicate, boolean keepPredicate)
   {
      return getAll(true, predicate, keepPredicate);
   }

   public synchronized Map<String, Object> getAll(boolean includeParents, String predicate, boolean keepPredicate)
   {
      return getAll0(includeParents, new String[] { predicate }, keepPredicate);
   }

   public synchronized Map<String, Object> getAll(String... predicates)
   {
      return getAll0(true, predicates, true);
   }

   public synchronized Map<String, Object> getAll(boolean includeParents, String... predicates)
   {
      return getAll0(includeParents, predicates, true);
   }

   private Map<String, Object> getAll0(boolean includeParents, String[] predicates, boolean keepPredicate)
   {
      Map<String, Object> predicateHeaders = includeParents && parent != null ? parent.getAll0(true, predicates, keepPredicate)
            : new HashMap<String, Object>(headers.size());

      for (Entry<String, Object> entry : headers.entrySet())
      {
         for (String pred : predicates)
         {
            String key = entry.getKey();
            if (key.startsWith(pred))
            {
               if (!keepPredicate)
               {
                  key = key.substring(pred.length(), key.length());
               }
               predicateHeaders.put(key, entry.getValue());
               break;
            }
         }
      }

      return predicateHeaders;
   }

   public synchronized void clearAll()
   {
      clearAll(false);
   }

   public synchronized void clearAll(boolean includeParents)
   {
      headers.clear();
      if (includeParents && parent != null)
      {
         parent.clearAll(true);
      }
   }

   public synchronized void clearAll(String... predicates)
   {
      clearAll(false, predicates);
   }

   public synchronized void clearAll(boolean includeParents, String... predicates)
   {
      for (String header : getAll(predicates).keySet())
      {
         headers.remove(header);
      }

      if (includeParents && parent != null)
      {
         parent.clearAll(true, predicates);
      }
   }

   @Override
   public synchronized String toString()
   {
      StringBuilder headerString = new StringBuilder();
      headerString.append("MessageHeaders[headers=");

      for (Iterator<Entry<String, Object>> headerIt = headers.entrySet().iterator(); headerIt.hasNext();)
      {
         Entry<String, Object> header = headerIt.next();

         headerString.append(header.getKey());
         headerString.append("=");

         Object value = header.getValue();

         String valueString = null;

         if (value != null)
         {
            Class<?> valueClass = value.getClass();
            if (valueClass.isArray())
            {
               valueString = ArrayUtils.toString(value);
            }
            else
            {
               valueString = String.valueOf(value);
            }
         }

         headerString.append(valueString);
         headerString.append(",");
      }

      headerString.append("],parent=");
      headerString.append(parent);
      headerString.append("]");

      return headerString.toString();
   }

   protected synchronized void setParent(MessageHeaders parent)
   {
      if (this.parent != null)
      {
         throw new IllegalStateException();
      }

      this.parent = parent;
   }
}
