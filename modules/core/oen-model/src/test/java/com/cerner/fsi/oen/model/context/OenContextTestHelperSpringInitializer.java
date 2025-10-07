package com.cerner.fsi.oen.model.context;

import org.springframework.beans.factory.InitializingBean;

import com.cerner.fsi.oen.model.context.spring.SpringOenContextLookup;

public class OenContextTestHelperSpringInitializer implements InitializingBean
{
   private SpringOenContextLookup springOenContextLookup;

   public void afterPropertiesSet() throws Exception
   {
      OenContextTestHelper.setSpringOenContextLookup(springOenContextLookup);
   }

   public void setSpringOenContextLookup(SpringOenContextLookup springOenContextLookup)
   {
      this.springOenContextLookup = springOenContextLookup;
   }
}
