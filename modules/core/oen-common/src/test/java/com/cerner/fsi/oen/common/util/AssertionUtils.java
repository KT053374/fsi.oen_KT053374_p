package com.cerner.fsi.oen.common.util;

import java.lang.reflect.Method;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.beanutils.BeanMap;
import org.apache.commons.lang.StringUtils;

import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertion.PropertyAssertionBinding.DefaultPropertyAssertionBinding;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertion.PropertyAssertionBinding.NamedPropertyAssertionBinding;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertion.PropertyAssertionBinding.TypedPropertyAssertionBinding;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.NestedPropertyAssertion;

public class AssertionUtils
{
   public static class PropertyAssertor extends PropertyAssertionSet
   {
      private final Object objectToAssert;

      public PropertyAssertor(Object objectToAssert)
      {
         this.objectToAssert = objectToAssert;
      }

      public PropertyAssertor(Object objectToAssert, PropertyAssertionSet assertionSet)
      {
         this(objectToAssert);
         this.defaultPropertyAssertions.addAll(assertionSet.defaultPropertyAssertions);
         this.typeDefaultPropertyAssertions.putAll(assertionSet.typeDefaultPropertyAssertions);
         this.propertyAssertions.putAll(assertionSet.propertyAssertions);
         this.nestedAssertions.putAll(assertionSet.nestedAssertions);
      }

      public void assertionSucceeds() throws PropertyAssertionsFailedException
      {
         List<PropertyAssertionException> exceptions = new LinkedList<PropertyAssertionException>();

         int explodedValueIndex = 0;

         Collection<Object> explodedObjectToAssert = explodeValue(objectToAssert);
         for (Object objectToAssert : explodedObjectToAssert)
         {
            BeanMap beanMap = new BeanMap(objectToAssert);

            for (Object propName : beanMap.keySet())
            {
               if ("class".equals(propName))
               {
                  continue;
               }

               List<PropertyAssertion> assertions;

               PropertyAssertion nestedAssertion = nestedAssertions.get(propName);
               if (nestedAssertion != null)
               {
                  assertions = Collections.singletonList(nestedAssertion);
               }
               else
               {
                  assertions = propertyAssertions.get(propName);
                  if (assertions == null || assertions.size() == 0)
                  {
                     Class<?> type = beanMap.getType((String) propName);
                     for (Map.Entry<Class<?>, List<PropertyAssertion>> typeDefaultEntry : typeDefaultPropertyAssertions.entrySet())
                     {
                        if (typeDefaultEntry.getKey().isAssignableFrom(type))
                        {
                           if (assertions == null || assertions.size() == 0)
                           {
                              assertions = new ArrayList<PropertyAssertion>(typeDefaultEntry.getValue());
                           }
                           else
                           {
                              assertions.addAll(assertions);
                           }
                        }
                     }
                  }

                  if (assertions == null || assertions.size() == 0)
                  {
                     assertions = new ArrayList<PropertyAssertion>(defaultPropertyAssertions);
                  }
               }

               testAssertionPolicies(objectToAssert, (String) propName, assertions, exceptions, explodedValueIndex);
            }

            explodedValueIndex++;
         }

         if (exceptions.size() > 0)
         {
            System.err.println("Assertion exceptions:\n");
            for (Exception e : exceptions)
               e.printStackTrace();

            throw new PropertyAssertionsFailedException(objectToAssert, exceptions);
         }
      }

      private void testAssertionPolicies(Object objectToAssert, String propertyToAssert, List<PropertyAssertion> assertionPolicies,
            List<PropertyAssertionException> assertionExceptions, int explodedValueIndex)
      {
         for (PropertyAssertion policy : assertionPolicies)
         {
            testAssertion(objectToAssert, propertyToAssert, policy, assertionExceptions, explodedValueIndex);
         }
      }

      private void testAssertion(Object objectToAssert, String propertyToAssert, PropertyAssertion assertion,
            List<PropertyAssertionException> assertionExceptions, int explodedValueIndex)
      {
         PropertyAssertionException exception = null;
         try
         {
            assertion.assertionSucceeds(objectToAssert, propertyToAssert, explodedValueIndex);
         }
         catch (PropertyAssertionException e)
         {
            exception = e;
         }
         catch (RuntimeException e)
         {
            exception = new PropertyAssertionException(assertion, objectToAssert, propertyToAssert, e);
         }

         if (exception != null)
         {
            assertionExceptions.add(exception);
         }
      }

      private static Collection<Object> explodeValue(Object value)
      {
         Collection<Object> explodedValue;

         if (value instanceof Collection)
         {
            explodedValue = new LinkedList<Object>();
            for (Object c : ((Collection<?>) value))
            {
               explodedValue.addAll(explodeValue(c));
            }
         }
         else if (value.getClass().isArray())
         {
            explodedValue = new LinkedList<Object>();
            for (Object c : Arrays.asList((Object[]) value))
            {
               explodedValue.addAll(explodeValue(c));
            }
         }
         else
         {
            explodedValue = Arrays.asList(value);
         }

         return explodedValue;
      }

      public static abstract class BasePropertyAssertion implements PropertyAssertion
      {
         private final PropertyAssertionBinding binding;

         public BasePropertyAssertion()
         {
            this(new DefaultPropertyAssertionBinding());
         }

         public BasePropertyAssertion(PropertyAssertionBinding binding)
         {
            this.binding = binding;
         }

         @Override
         public PropertyAssertionBinding getBinding()
         {
            return binding;
         }

         @Override
         public void assertionSucceeds(Object objectToAssert, String propertyToAssert, int explodedValueIndex)
               throws PropertyAssertionException
         {
            Object value = getValue(objectToAssert, propertyToAssert);

            doAssertionSucceeds(value, propertyToAssert, explodedValueIndex);
         }

         protected abstract void doAssertionSucceeds(Object propertyValue, String propertyToAssert, int explodedValueIndex)
               throws PropertyAssertionException;

         protected static Object getValue(Object objectToAssert, String propertyToAssert) throws PropertyAssertionException
         {
            BeanMap beanMap = new BeanMap(objectToAssert);
            Method readMethod = beanMap.getReadMethod(propertyToAssert);
            if (readMethod == null)
            {
               throw new RuntimeException("Read method for property " + propertyToAssert + " does not exist.");
            }

            Object value;
            try
            {
               value = readMethod.invoke(objectToAssert);
            }
            catch (Exception e)
            {
               throw new RuntimeException(e);
            }

            return value;
         }
      }

      public static class NotNullAssertion extends BasePropertyAssertion
      {
         public NotNullAssertion()
         {
         }

         public NotNullAssertion(PropertyAssertionBinding binding)
         {
            super(binding);
         }

         @Override
         protected void doAssertionSucceeds(Object propertyValue, String propertyToAssert, int explodedValueIndex)
               throws PropertyAssertionException
         {
            if (propertyValue == null)
            {
               throw new RuntimeException("Value for property is null.");
            }
         }
      }

      public static class IsNullAssertion extends BasePropertyAssertion
      {
         public IsNullAssertion()
         {
         }

         public IsNullAssertion(PropertyAssertionBinding binding)
         {
            super(binding);
         }

         @Override
         protected void doAssertionSucceeds(Object propertyValue, String propertyToAssert, int explodedValueIndex)
               throws PropertyAssertionException
         {
            if (propertyValue != null)
            {
               throw new RuntimeException("Value for property is not null.");
            }
         }
      }

      public static class IsValuedAssertion extends BasePropertyAssertion
      {
         public IsValuedAssertion()
         {
         }

         public IsValuedAssertion(PropertyAssertionBinding binding)
         {
            super(binding);
         }

         @Override
         protected void doAssertionSucceeds(Object propertyValue, String propertyToAssert, int explodedValueIndex)
               throws PropertyAssertionException
         {
            if (propertyValue != null)
            {
               if (propertyValue instanceof String && !StringUtils.isBlank((String) propertyValue))
               {
                  String propertyString = StringUtils.trim((String) propertyValue);
                  if (!("0".equals(propertyString) || "-1".equals(propertyString) || "false".equals(propertyString)))
                  {
                     return;
                  }
               }
               else if (propertyValue instanceof Number)
               {
                  long propertyNumber = ((Number) propertyValue).longValue();
                  if (propertyNumber > 0 || propertyNumber < -1)
                  {
                     return;
                  }
               }
               else if (propertyValue instanceof Boolean)
               {
                  boolean propertyBool = (Boolean) propertyValue;
                  if (propertyBool)
                  {
                     return;
                  }
               }
            }

            throw new RuntimeException("Value for property is not valued.");
         }
      }

      protected static abstract class ComparisonPropertyAssertion extends BasePropertyAssertion
      {
         protected Object comparisonObject;

         public ComparisonPropertyAssertion(Object comparisonObject)
         {
            this.comparisonObject = comparisonObject;
         }

         public ComparisonPropertyAssertion(PropertyAssertionBinding binding, Object comparisonObject)
         {
            super(binding);
            this.comparisonObject = comparisonObject;
         }

         @Override
         protected void doAssertionSucceeds(Object actualPropertyValue, String propertyToAssert, int explodedValueIndex)
               throws PropertyAssertionException
         {
            Object comparisonObject = new ArrayList<Object>((explodeValue(this.comparisonObject))).get(explodedValueIndex);

            Object expectedPropertyValue = getValue(comparisonObject, propertyToAssert);

            doAssertionSucceeds(expectedPropertyValue, actualPropertyValue, propertyToAssert, explodedValueIndex);
         }

         protected abstract void doAssertionSucceeds(Object expectedPropertyValue, Object actualPropertyValue,
               String propertyToAssert, int explodedValueIndex);
      }

      public static class IsOptionallyValuedAssertion extends ComparisonPropertyAssertion
      {
         public IsOptionallyValuedAssertion(Object comparisonObject)
         {
            super(comparisonObject);
         }

         public IsOptionallyValuedAssertion(PropertyAssertionBinding binding, Object comparisonObject)
         {
            super(binding, comparisonObject);
         }

         @Override
         protected void doAssertionSucceeds(Object expectedPropertyValue, Object actualPropertyValue, String propertyToAssert,
               int explodedValueIndex)
         {
            if (expectedPropertyValue != null)
            {
               try
               {
                  new IsValuedAssertion(getBinding()).doAssertionSucceeds(actualPropertyValue, propertyToAssert, explodedValueIndex);
               }
               catch (PropertyAssertionException e)
               {
                  throw new RuntimeException(e.getMessage(), e);
               }
            }
         }
      }

      public static class IsEqualAssertion extends ComparisonPropertyAssertion
      {
         public IsEqualAssertion(Object comparisonObject)
         {
            super(comparisonObject);
         }

         public IsEqualAssertion(PropertyAssertionBinding binding, Object comparisonObject)
         {
            super(binding, comparisonObject);
         }

         @Override
         protected void doAssertionSucceeds(Object expectedPropertyValue, Object actualPropertyValue, String propertyToAssert,
               int explodedValueIndex)
         {
            if (expectedPropertyValue != null)
            {
               if (!expectedPropertyValue.equals(actualPropertyValue))
               {
                  throw new RuntimeException("Property with expected value of " + expectedPropertyValue
                        + " does not equal actual value of " + actualPropertyValue + ".");
               }
            }
            else if (actualPropertyValue != null)
            {
               throw new RuntimeException("Property with expected value of null does not equal actual value of "
                     + actualPropertyValue + ".");
            }
         }
      }

      public static class IsInRangeAssertion extends ComparisonPropertyAssertion
      {
         private double range;

         public IsInRangeAssertion(Object comparisonObject)
         {
            this(comparisonObject, 0);
         }

         public IsInRangeAssertion(PropertyAssertionBinding binding, Object comparisonObject)
         {
            this(binding, comparisonObject, 0);
         }

         public IsInRangeAssertion(Object comparisonObject, double range)
         {
            super(comparisonObject);
            this.range = range;
         }

         public IsInRangeAssertion(PropertyAssertionBinding binding, Object comparisonObject, double range)
         {
            super(binding, comparisonObject);
            this.range = range;
         }

         @Override
         protected void doAssertionSucceeds(Object expectedPropertyValue, Object actualPropertyValue, String propertyToAssert,
               int explodedValueIndex)
         {
            if (expectedPropertyValue != null)
            {
               if (actualPropertyValue != null)
               {
                  Double expectedPropertyDouble = convertToDouble(expectedPropertyValue);
                  Double actualPropertyDouble = convertToDouble(actualPropertyValue);

                  if (Math.abs(expectedPropertyDouble - actualPropertyDouble) > range)
                  {
                     throw new RuntimeException("Property with expected value of " + expectedPropertyValue
                           + " falls outside the acceptable range of " + NumberFormat.getInstance().format(range)
                           + " for the actual value of " + actualPropertyValue + ".");
                  }
               }
               else
               {
                  throw new RuntimeException("Property with expected value of " + expectedPropertyValue
                        + " does not equal actual value of null.");
               }
            }
            else if (actualPropertyValue != null)
            {
               throw new RuntimeException("Property with expected value of null does not equal actual value of "
                     + actualPropertyValue + ".");
            }
         }

         protected Double convertToDouble(Object value)
         {
            if (value == null)
            {
               return null;
            }
            if (value instanceof Number)
            {
               return ((Number) value).doubleValue();
            }
            throw new RuntimeException("Value " + value + " is not a number.");
         }
      }

      public static class IsDateInRangeAssertion extends IsInRangeAssertion
      {
         public static final long FUZZY_DATE_RANGE = 1000 * 60 * 60 * 6;

         public IsDateInRangeAssertion(Object comparisonObject)
         {
            super(comparisonObject, FUZZY_DATE_RANGE);
         }

         public IsDateInRangeAssertion(PropertyAssertionBinding binding, Object comparisonObject)
         {
            super(binding, comparisonObject, FUZZY_DATE_RANGE);
         }

         public IsDateInRangeAssertion(Object comparisonObject, long range)
         {
            super(comparisonObject, range);
         }

         public IsDateInRangeAssertion(PropertyAssertionBinding binding, Object comparisonObject, long range)
         {
            super(binding, comparisonObject, range);
         }

         @Override
         protected Double convertToDouble(Object value)
         {
            return convertDateToDouble(value);
         }

         protected Double convertDateToDouble(Object value)
         {
            if (value == null)
            {
               return null;
            }
            if (value instanceof Date)
            {
               return super.convertToDouble(((Date) value).getTime());
            }
            throw new RuntimeException("Value " + value + " is not a date.");
         }
      }

      protected static class NestedPropertyAssertion extends BasePropertyAssertion
      {
         private final PropertyAssertionSet assertionSet;

         public NestedPropertyAssertion(PropertyAssertionSet assertionSet)
         {
            this.assertionSet = assertionSet;
         }

         public NestedPropertyAssertion(PropertyAssertionBinding binding, PropertyAssertionSet assertionSet)
         {
            super(binding);
            this.assertionSet = assertionSet;
         }

         @Override
         protected void doAssertionSucceeds(Object actualPropertyValue, String propertyToAssert, int explodedValueIndex)
               throws PropertyAssertionException
         {
            if (actualPropertyValue != null)
            {
               try
               {
                  new PropertyAssertor(actualPropertyValue, assertionSet).assertionSucceeds();
               }
               catch (PropertyAssertionsFailedException e)
               {
                  throw new RuntimeException("Nested assertion failure: " + e.getMessage(), e);
               }
            }
         }
      }

      public static class PropertyAssertionsFailedException extends Exception
      {
         private static final long serialVersionUID = 5586474466675373494L;

         private final Object object;

         private final List<PropertyAssertionException> assertionFailedExceptions;

         public PropertyAssertionsFailedException(Object object, List<PropertyAssertionException> assertionFailedExceptions)
         {
            super("Failed to assert one or more properties on object " + object + ":"
                  + buildAssertionFailedExceptionsMessage(assertionFailedExceptions));
            this.object = object;
            this.assertionFailedExceptions = assertionFailedExceptions;
         }

         private static String buildAssertionFailedExceptionsMessage(List<PropertyAssertionException> assertionFailedExceptions)
         {
            StringBuilder message = new StringBuilder(300);
            for (PropertyAssertionException exception : assertionFailedExceptions)
            {
               message.append("\n-- ");
               message.append(exception.getMessage());
            }
            return message.toString();
         }

         public Object getObject()
         {
            return object;
         }

         public List<PropertyAssertionException> getAssertionFailedExceptions()
         {
            return assertionFailedExceptions;
         }
      }
   }

   public interface PropertyAssertion
   {
      void assertionSucceeds(Object objectToAssert, String propertyToAssert, int explodedValueIndex)
            throws PropertyAssertionException;

      PropertyAssertionBinding getBinding();

      public abstract class PropertyAssertionBinding
      {
         public final static class DefaultPropertyAssertionBinding extends PropertyAssertionBinding
         {
         }

         public final static class TypedPropertyAssertionBinding extends PropertyAssertionBinding
         {
            public final Class<?> type;

            public TypedPropertyAssertionBinding(Class<?> type)
            {
               this.type = type;
            }
         }

         public final static class NamedPropertyAssertionBinding extends PropertyAssertionBinding
         {
            public final String name;

            public NamedPropertyAssertionBinding(String name)
            {
               this.name = name;
            }
         }
      }
   }

   public static class PropertyAssertionException extends Exception
   {
      private static final long serialVersionUID = 3755285169652589711L;

      private PropertyAssertion assertion;

      private Object objectToAssert;

      private String propertyToAssert;

      public PropertyAssertionException(PropertyAssertion assertion, Object objectToAssert, String propertyToAssert)
      {
         this(assertion, objectToAssert, propertyToAssert, null);
      }

      public PropertyAssertionException(PropertyAssertion assertion, Object objectToAssert, String propertyToAssert, Throwable cause)
      {
         super("Assertion " + assertion.getClass().getSimpleName() + " for property with name " + propertyToAssert
               + " failed for the following reason [" + cause.getLocalizedMessage() + "]", cause);
         this.objectToAssert = objectToAssert;
         this.propertyToAssert = propertyToAssert;
      }

      public PropertyAssertion getAssertion()
      {
         return assertion;
      }

      public Object getObjectToAssert()
      {
         return objectToAssert;
      }

      public String getPropertyToAssert()
      {
         return propertyToAssert;
      }
   }

   public static class PropertyAssertionSet
   {
      protected final List<PropertyAssertion> defaultPropertyAssertions = new LinkedList<PropertyAssertion>();

      protected final Map<Class<?>, List<PropertyAssertion>> typeDefaultPropertyAssertions = new HashMap<Class<?>, List<PropertyAssertion>>();

      protected final Map<String, List<PropertyAssertion>> propertyAssertions = new HashMap<String, List<PropertyAssertion>>();

      protected final Map<String, NestedPropertyAssertion> nestedAssertions = new HashMap<String, NestedPropertyAssertion>();

      public PropertyAssertionSet addPropertyAssertions(PropertyAssertion... propertyAssertions)
      {
         if (propertyAssertions != null)
         {
            for (PropertyAssertion assertion : propertyAssertions)
            {
               addPropertyAssertion(assertion);
            }
         }
         return this;
      }

      public PropertyAssertionSet removePropertyAssertions(PropertyAssertion... propertyAssertions)
      {
         if (propertyAssertions != null)
         {
            for (PropertyAssertion assertion : propertyAssertions)
            {
               removePropertyAssertion(assertion);
            }
         }
         return this;
      }

      public PropertyAssertionSet addPropertyAssertion(PropertyAssertion propertyAssertion)
      {
         if (NamedPropertyAssertionBinding.class.equals(propertyAssertion.getBinding().getClass()))
         {
            return addNamedPropertyAssertion(((NamedPropertyAssertionBinding) propertyAssertion.getBinding()).name,
                  propertyAssertion);
         }
         else if (TypedPropertyAssertionBinding.class.equals(propertyAssertion.getBinding().getClass()))
         {
            return addTypeDefaultPropertyAssertion(((TypedPropertyAssertionBinding) propertyAssertion.getBinding()).type,
                  propertyAssertion);
         }
         else if (DefaultPropertyAssertionBinding.class.equals(propertyAssertion.getBinding().getClass()))
         {
            return addDefaultPropertyAssertion(propertyAssertion);
         }
         else
         {
            throw new IllegalArgumentException(propertyAssertion.getBinding().toString());
         }
      }

      public PropertyAssertionSet removePropertyAssertion(PropertyAssertion propertyAssertion)
      {
         if (NamedPropertyAssertionBinding.class.equals(propertyAssertion.getBinding().getClass()))
         {
            return removeNamedPropertyAssertion(((NamedPropertyAssertionBinding) propertyAssertion.getBinding()).name,
                  propertyAssertion);
         }
         else if (TypedPropertyAssertionBinding.class.equals(propertyAssertion.getBinding().getClass()))
         {
            return removeTypeDefaultPropertyAssertion(((TypedPropertyAssertionBinding) propertyAssertion.getBinding()).type,
                  propertyAssertion);
         }
         else if (DefaultPropertyAssertionBinding.class.equals(propertyAssertion.getBinding().getClass()))
         {
            return removeDefaultPropertyAssertion(propertyAssertion);
         }
         else
         {
            throw new IllegalArgumentException(propertyAssertion.getBinding().toString());
         }
      }

      public PropertyAssertionSet addNamedPropertyAssertion(String propertyName, PropertyAssertion propertyAssertion)
      {
         List<PropertyAssertion> assertions = propertyAssertions.get(propertyName);
         if (assertions == null)
         {
            assertions = new LinkedList<PropertyAssertion>();
            propertyAssertions.put(propertyName, assertions);
         }
         assertions.add(propertyAssertion);
         return this;
      }

      public PropertyAssertionSet removeNamedPropertyAssertion(String propertyName, PropertyAssertion propertyAssertion)
      {
         List<PropertyAssertion> assertions = propertyAssertions.get(propertyName);
         if (assertions != null)
         {
            assertions.remove(propertyAssertion);
         }
         return this;
      }

      public PropertyAssertionSet addDefaultPropertyAssertion(PropertyAssertion propertyAssertion)
      {
         defaultPropertyAssertions.add(propertyAssertion);
         return this;
      }

      public PropertyAssertionSet removeDefaultPropertyAssertion(PropertyAssertion propertyAssertion)
      {
         defaultPropertyAssertions.remove(propertyAssertion);
         return this;
      }

      public PropertyAssertionSet addTypeDefaultPropertyAssertion(Class<?> type, PropertyAssertion propertyAssertion)
      {
         List<PropertyAssertion> assertions = typeDefaultPropertyAssertions.get(type);
         if (assertions == null)
         {
            assertions = new LinkedList<PropertyAssertion>();
            typeDefaultPropertyAssertions.put(type, assertions);
         }
         assertions.add(propertyAssertion);
         return this;
      }

      public PropertyAssertionSet removeTypeDefaultPropertyAssertion(Class<?> type, PropertyAssertion propertyAssertion)
      {
         List<PropertyAssertion> assertions = typeDefaultPropertyAssertions.get(type);
         if (assertions != null)
         {
            assertions.remove(propertyAssertion);
         }
         return this;
      }

      public PropertyAssertionSet nestedAssertions(String propertyName, PropertyAssertionSet assertionSet)
      {
         nestedAssertions.put(propertyName, new NestedPropertyAssertion(assertionSet));
         return this;
      }

   }
}
