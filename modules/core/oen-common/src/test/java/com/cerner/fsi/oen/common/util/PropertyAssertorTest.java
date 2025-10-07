package com.cerner.fsi.oen.common.util;

import static org.junit.Assert.assertNotNull;

import java.util.Calendar;
import java.util.Date;

import org.junit.Assert;
import org.junit.Test;

import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertionSet;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsDateInRangeAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsEqualAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsNullAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.IsValuedAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.NotNullAssertion;
import com.cerner.fsi.oen.common.util.AssertionUtils.PropertyAssertor.PropertyAssertionsFailedException;

public class PropertyAssertorTest
{
   @Test
   public void testPropertyAssertorIsNullAssertion() throws PropertyAssertionsFailedException
   {
      TestObject actualObject = new TestObject();

      PropertyAssertor assertor = new PropertyAssertor(actualObject, new PropertyAssertionSet().addNamedPropertyAssertion(
            "stringProp1", new IsNullAssertion()).addNamedPropertyAssertion("stringProp2", new IsNullAssertion()));

      // Is null assertion succeeds when properties are null.
      assertor.assertionSucceeds();

      // Setting not null will cause a failure.
      actualObject.setStringProp1("notnull");

      PropertyAssertionsFailedException exception1 = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception1 = e;
      }
      Assert.assertNotNull("PropertyAssertionsFailedException expected.", exception1);

      // Setting it back results in success, and changing another property without an assertion has
      // no effect on the success either.
      actualObject.setStringProp1(null);
      actualObject.setStringProp3("notnull");

      assertor.assertionSucceeds();

      // Adding a null assertion on a primitive property will always cause failures.
      assertor.addDefaultPropertyAssertion(new IsNullAssertion());

      PropertyAssertionsFailedException exception2 = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception2 = e;
      }
      Assert.assertNotNull("PropertyAssertionsFailedException expected.", exception2);
   }

   @Test
   public void testPropertyAssertorNotNullAssertion() throws PropertyAssertionsFailedException
   {
      TestObject actualObject = new TestObject();

      PropertyAssertor assertor = new PropertyAssertor(actualObject, new PropertyAssertionSet().addNamedPropertyAssertion(
            "stringProp1", new NotNullAssertion()).addNamedPropertyAssertion("stringProp2", new NotNullAssertion()));

      // Will fail initially without initializing stringProp1 or stringProp2.

      PropertyAssertionsFailedException exception1 = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception1 = e;
      }
      Assert.assertNotNull("PropertyAssertionsFailedException expected.", exception1);

      // Not null assertion succeeds when properties are not null.
      actualObject.setStringProp1("notnull");
      actualObject.setStringProp2("notnull");

      assertor.assertionSucceeds();

      // Setting one property back to null will cause a failure.
      actualObject.setStringProp2(null);

      PropertyAssertionsFailedException exception2 = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception2 = e;
      }
      Assert.assertNotNull("PropertyAssertionsFailedException expected.", exception2);

      // Adding a not null assertion by default means all properties will have to be not null.
      assertor.addDefaultPropertyAssertion(new NotNullAssertion());

      // Set all to not null for success; stringProp1 already set and primitives don't need set.
      actualObject.setStringProp2("notnull");
      actualObject.setStringProp3("notnull");
      actualObject.setDateProp1(Calendar.getInstance().getTime());
      actualObject.setDateProp2(Calendar.getInstance().getTime());
      actualObject.setDateProp3(Calendar.getInstance().getTime());

      assertor.assertionSucceeds();
   }

   @Test
   public void testPropertyAssertorIsEqualsAssertion() throws PropertyAssertionsFailedException
   {
      TestObject actualObject = new TestObject();
      TestObject expectedObject = new TestObject();

      PropertyAssertor assertor = new PropertyAssertor(actualObject,
            new PropertyAssertionSet().addDefaultPropertyAssertion(new IsEqualAssertion(expectedObject)));

      // Equals assertion succeeds when both valued with null.
      assertor.assertionSucceeds();

      String stringProp = "test1";
      Date dateProp = Calendar.getInstance().getTime();
      double doubleProp = 1.0;

      expectedObject.setStringProp1(stringProp);
      expectedObject.setDateProp1(dateProp);
      expectedObject.setDoubleProp1(doubleProp);

      actualObject.setStringProp1(stringProp);
      actualObject.setDateProp1(dateProp);
      actualObject.setDoubleProp1(doubleProp);

      // Equals assertion succeeds when valued equally.
      assertor.assertionSucceeds();

      // Change a string prop and equals assertion will fail.
      actualObject.setStringProp1("different");

      PropertyAssertionsFailedException exception = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception = e;
      }
      Assert.assertNotNull("PropertyAssertionsFailedException expected.", exception);
   }

   @Test
   public void testPropertyAssertorIsDateInRangeAssertion_defaultRange() throws PropertyAssertionsFailedException
   {
      TestObject actualObject = new TestObject();
      TestObject expectedObject = new TestObject();

      PropertyAssertor assertor = new PropertyAssertor(actualObject, new PropertyAssertionSet().addTypeDefaultPropertyAssertion(
            Date.class, new IsDateInRangeAssertion(expectedObject)));

      Date dateProp = Calendar.getInstance().getTime();
      expectedObject.setDateProp1(dateProp);
      actualObject.setDateProp1(dateProp);

      // Date in range assertion succeeds when valued equally.
      assertor.assertionSucceeds();

      // Change the date to fall just inside the positive range.
      dateProp = new Date(dateProp.getTime() + IsDateInRangeAssertion.FUZZY_DATE_RANGE);
      actualObject.setDateProp1(dateProp);

      assertor.assertionSucceeds();

      // Change the date to fall just outside the positive range.
      dateProp = new Date(dateProp.getTime() + 1);
      actualObject.setDateProp1(dateProp);

      PropertyAssertionsFailedException exception1 = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception1 = e;
      }
      Assert.assertNotNull("PropertyAssertionsFailedException expected.", exception1);

      // Reset the date.
      dateProp = Calendar.getInstance().getTime();
      expectedObject.setDateProp1(dateProp);
      actualObject.setDateProp1(dateProp);

      assertor.assertionSucceeds();

      // Change the date to fall just inside the negative range.
      dateProp = new Date(dateProp.getTime() - IsDateInRangeAssertion.FUZZY_DATE_RANGE);
      actualObject.setDateProp1(dateProp);

      assertor.assertionSucceeds();

      // Change the date to fall just outside the negative range.
      dateProp = new Date(dateProp.getTime() - 1);
      actualObject.setDateProp1(dateProp);

      PropertyAssertionsFailedException exception2 = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception2 = e;
      }
      Assert.assertNotNull("PropertyAssertionsFailedException expected.", exception2);
   }

   @Test
   public void testPropertyAssertorMultipleAssertions() throws PropertyAssertionsFailedException
   {
      TestObject actualObject = new TestObject();
      TestObject expectedObject = new TestObject();

      PropertyAssertor assertor = new PropertyAssertor(actualObject, new PropertyAssertionSet().addDefaultPropertyAssertion(
            new IsEqualAssertion(expectedObject))
            .addTypeDefaultPropertyAssertion(Date.class, new IsDateInRangeAssertion(expectedObject))
            .addNamedPropertyAssertion("stringProp1", new NotNullAssertion())
            .addNamedPropertyAssertion("stringProp2", new IsNullAssertion()));

      expectedObject.setStringProp1("prop1");
      actualObject.setStringProp1("prop1");

      Date dateProp = Calendar.getInstance().getTime();
      expectedObject.setDateProp1(dateProp);
      actualObject.setDateProp1(new Date(dateProp.getTime() + IsDateInRangeAssertion.FUZZY_DATE_RANGE));

      assertor.assertionSucceeds();
   }

   @Test
   public void testPropertyAssertorNestedAssertion() throws PropertyAssertionsFailedException
   {
      NestableTestObject actualObject = new NestableTestObject();
      NestableTestObject expectedObject = new NestableTestObject();

      NestableTestObject actualNestedObject = new NestableTestObject();
      actualObject.setNested(actualNestedObject);

      NestableTestObject expectedNestedObject = new NestableTestObject();
      expectedNestedObject.setNested(expectedNestedObject);

      PropertyAssertor assertor = new PropertyAssertor(actualObject,
            new PropertyAssertionSet().addDefaultPropertyAssertion(new IsEqualAssertion(expectedObject)));

      // Equals assertion fails when both valued with different nested object references.
      PropertyAssertionsFailedException exception = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception = e;
      }
      assertNotNull("PropertyAssertionsFailedException expected.", exception);

      // Instead of shallow equals look for deep equals.
      assertor.nestedAssertions( //
            "nested", new PropertyAssertionSet()//
            .addDefaultPropertyAssertion(new IsEqualAssertion(expectedObject)));

      // Equals assertion succeeds when both valued with deep-equal nested objects.
      assertor.assertionSucceeds();

      actualNestedObject.setStringProp1("different");

      // Equals assertion fails when nested value changed.
      PropertyAssertionsFailedException exception2 = null;
      try
      {
         assertor.assertionSucceeds();
      }
      catch (PropertyAssertionsFailedException e)
      {
         exception2 = e;
      }
      assertNotNull("PropertyAssertionsFailedException expected.", exception2);

      // Instead of equals look for valued.
      assertor.nestedAssertions( //
            "nested", new PropertyAssertionSet()//
            .addDefaultPropertyAssertion(new IsEqualAssertion(expectedObject))
                  .addNamedPropertyAssertion("stringProp1", new IsValuedAssertion()));

      // Equals assertion succeeds.
      assertor.assertionSucceeds();
   }

   protected static class TestObject
   {
      private String stringProp1;

      private String stringProp2;

      private String stringProp3;

      private Date dateProp1;

      private Date dateProp2;

      private Date dateProp3;

      private double doubleProp1;

      private double doubleProp2;

      private double doubleProp3;

      public TestObject()
      {
      }

      public String getStringProp1()
      {
         return stringProp1;
      }

      public void setStringProp1(String stringProp1)
      {
         this.stringProp1 = stringProp1;
      }

      public String getStringProp2()
      {
         return stringProp2;
      }

      public void setStringProp2(String stringProp2)
      {
         this.stringProp2 = stringProp2;
      }

      public String getStringProp3()
      {
         return stringProp3;
      }

      public void setStringProp3(String stringProp3)
      {
         this.stringProp3 = stringProp3;
      }

      public Date getDateProp1()
      {
         return dateProp1;
      }

      public void setDateProp1(Date dateProp1)
      {
         this.dateProp1 = dateProp1;
      }

      public Date getDateProp2()
      {
         return dateProp2;
      }

      public void setDateProp2(Date dateProp2)
      {
         this.dateProp2 = dateProp2;
      }

      public Date getDateProp3()
      {
         return dateProp3;
      }

      public void setDateProp3(Date dateProp3)
      {
         this.dateProp3 = dateProp3;
      }

      public double getDoubleProp1()
      {
         return doubleProp1;
      }

      public void setDoubleProp1(double doubleProp1)
      {
         this.doubleProp1 = doubleProp1;
      }

      public double getDoubleProp2()
      {
         return doubleProp2;
      }

      public void setDoubleProp2(double doubleProp2)
      {
         this.doubleProp2 = doubleProp2;
      }

      public double getDoubleProp3()
      {
         return doubleProp3;
      }

      public void setDoubleProp3(double doubleProp3)
      {
         this.doubleProp3 = doubleProp3;
      }

   }

   public static class NestableTestObject extends TestObject
   {
      private NestableTestObject nested;

      public NestableTestObject getNested()
      {
         return nested;
      }

      public void setNested(NestableTestObject nested)
      {
         this.nested = nested;
      }
   }

}
