
package com.cerner.fsi.oen.test.haad.mock.services.db;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.mockito.ArgumentMatcher;

public class ReflectionEqualsMatcher<T> extends ArgumentMatcher<T>
{
   protected final T expected;
   
   public ReflectionEqualsMatcher(T expected)
   {
      this.expected = expected;
   }
   
   @Override
   public boolean matches(Object argument)
   {
      return EqualsBuilder.reflectionEquals(expected, argument);
   }

}
