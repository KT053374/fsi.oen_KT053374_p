//package com.cerner.fsi.oen.test.functional.millennium;
//
//import com.cerner.data.access.configuration.registry.RegistryDataSourceConfigurator;
//import com.cerner.fsi.oen.test.functional.BaseOenTestingEnvironment;
//import com.cerner.fsi.testing.scp.SCPHelper;
//
//public abstract class BaseMillenniumOenTestingEnvironment extends BaseOenTestingEnvironment
//{
//   protected SCPHelper scpHelper;
//
//   protected static String domain;
//
//   public void init()
//   {
//      scpHelper = new SCPHelper(domain);
//   }
//
//   static
//   {
//      RegistryDataSourceConfigurator registryDataSourceConfigurator = new RegistryDataSourceConfigurator(Thread.currentThread()
//            .getContextClassLoader());
//      domain = registryDataSourceConfigurator.getDefaultAuthority();
//   }
//
//   public static String getDomain()
//   {
//      return domain;
//   }
//
//}
