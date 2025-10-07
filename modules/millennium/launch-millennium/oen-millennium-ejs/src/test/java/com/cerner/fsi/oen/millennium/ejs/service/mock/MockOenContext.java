///**
// * 
// */
//package com.cerner.fsi.oen.millennium.ejs.service.mock;
//
//import java.util.Map;
//
//import org.junit.Assert;
//
//import com.cerner.fsi.oen.common.performance.OenProfiler;
//import com.cerner.fsi.oen.common.util.ClassMappings;
//import com.cerner.fsi.oen.model.context.OenContext;
//import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistry;
//import com.cerner.fsi.oen.model.event.framework.OenEventSubscriptionRegistryFactory;
//import com.cerner.fsi.oen.model.message.MessageProcessorFactory;
//import com.cerner.fsi.oen.model.step.StepManager;
//import com.cerner.fsi.oen.model.work.OenWorkManager;
//
///**
// * @author SS6485
// */
//public class MockOenContext implements OenContext
//{
//   private final String name;
//   private final String description;
//   private final long id;
//   private final String resourceGroup;
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Nameable#getName()
//    */
//   @Override
//   public String getName()
//   {
//      return this.name;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Describable#getDescription()
//    */
//   @Override
//   public String getDescription()
//   {
//      return this.description;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.common.state.Identifiable#getId()
//    */
//   @Override
//   public Long getId()
//   {
//      return this.id;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#activate()
//    */
//   @Override
//   public void activate()
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#inactivate()
//    */
//   @Override
//   public void inactivate()
//   {
//      Assert.fail();
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#isActive()
//    */
//   @Override
//   public boolean isActive()
//   {
//      Assert.fail();
//      return false;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getResourceGroup()
//    */
//   @Override
//   public String getResourceGroup()
//   {
//      return this.resourceGroup;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getServiceUrl()
//    */
//   @Override
//   public String getServiceUrl()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getLaunchParameters()
//    */
//   @Override
//   public String getLaunchParameters()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getLaunchParametersMap()
//    */
//   @Override
//   public Map<String, String> getLaunchParametersMap()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getRemotePort()
//    */
//   @Override
//   public int getRemotePort()
//   {
//      Assert.fail();
//      return 0;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getDefaultSubscriptionRegistry()
//    */
//   @Override
//   public OenEventSubscriptionRegistry getDefaultSubscriptionRegistry()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getSubscriptionRegistryFactory()
//    */
//   @Override
//   public OenEventSubscriptionRegistryFactory getSubscriptionRegistryFactory()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getStepManager()
//    */
//   @Override
//   public StepManager getStepManager()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getWorkManager()
//    */
//   @Override
//   public OenWorkManager getWorkManager()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getDefaultMessageProcessorFactory()
//    */
//   @Override
//   public MessageProcessorFactory getDefaultMessageProcessorFactory()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getClassMappings()
//    */
//   @Override
//   public ClassMappings getClassMappings()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getProfiler()
//    */
//   @Override
//   public OenProfiler getProfiler()
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getObject(java.lang.Class)
//    */
//   @Override
//   public <T> T getObject(Class<T> expectedClass)
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#getObject(java.lang.Class, java.lang.String)
//    */
//   @Override
//   public <T> T getObject(Class<T> expectedClass, String name)
//   {
//      Assert.fail();
//      return null;
//   }
//
//   /* (non-Javadoc)
//    * @see com.cerner.fsi.oen.model.context.OenContext#setObject(java.lang.String, java.lang.Object)
//    */
//   @Override
//   public void setObject(String name, Object object)
//   {
//      Assert.fail();
//   }
//
//   public MockOenContext(String name, String description, long id, String resourceGroup)
//   {
//      super();
//      this.name = name;
//      this.description = description;
//      this.id = id;
//      this.resourceGroup = resourceGroup;
//   }
//
//}
