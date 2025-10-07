package com.cerner.fsi.oen.model.context;

import com.cerner.fsi.oen.model.context.spring.SpringOenContextLookup;

public class OenContextTestHelper
{
   private static SpringOenContextLookup springOenContextLookup;

   public static int createCount = 0;

   public static OenContext getOenContext()
   {
      return getOenContext(TestOenContext.DEFAULT_TEST_CONTEXT_NAME + (createCount++ == 0 ? "" : createCount));
   }

   public static OenContext getOenContext(String contextName)
   {
      OenContext testContext = null;

      if (springOenContextLookup != null)
      {
         testContext = (OenContext) springOenContextLookup.lookup(contextName);
      }

      if (testContext == null)
      {
         testContext = new TestOenContext(contextName);

         if (springOenContextLookup != null)
         {
            springOenContextLookup.getOenContextReferences().add(new OenContextReferenceImpl(testContext));
         }
      }

      return testContext;
   }

   public static void setSpringOenContextLookup(SpringOenContextLookup springOenContextLookup)
   {
      OenContextTestHelper.springOenContextLookup = springOenContextLookup;
   }
}
