package com.cerner.fsi.oen.test.functional.testharness;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation for Tests extending {@link BaseXdsTest} to indicate a Mock Webservice Test Harness is
 * supported by the test scenarios.
 */
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface TestHarness
{
   public enum Support
   {
      /** Test harness is required by the test. **/
      REQUIRED,
      
      /** Test harness can be used by the test, but is not required. **/
      OPTIONAL,
      
      /** Test harness cannot be used by the test, only a real environment. **/
      NOT_SUPPORTED
   }

   Support value() default Support.REQUIRED;
}