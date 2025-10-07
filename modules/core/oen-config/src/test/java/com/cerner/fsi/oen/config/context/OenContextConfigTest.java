package com.cerner.fsi.oen.config.context;

import java.util.Collection;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.config.BaseConfigTest;
import com.cerner.fsi.oen.config.dao.context.OenContextDao;
import com.cerner.fsi.oen.config.dao.data.context.OenContextDo;
import com.cerner.fsi.oen.model.context.OenContext;

public class OenContextConfigTest extends BaseConfigTest
{
   private OenContextConfig oenContextConfig;

   private OenContextDao oenContextDao;

   @Before
   public void setUp()
   {
      oenContextConfig.clear();
   }

   @Test
   public void testGetExisting()
   {
      OenContext oenContext = oenContextConfig.get(CONTEXT_NAME);
      Assert.assertNotNull(oenContext);
   }

   @Test
   public void testGenerateName()
   {
      String name = oenContextConfig.generateName();
      Assert.assertNotNull(name);
   }

   @Test
   public void testLoad()
   {
      int loaded = oenContextConfig.load();
      Assert.assertEquals(0, loaded);
   }

   @Test
   public void testCreate()
   {
      oenContextConfig.load();

      String name = oenContextConfig.generateName();
      Assert.assertNotNull(name);

      OenContext oenContext = oenContextConfig.create(name);
      Assert.assertNotNull(oenContext);

      oenContextConfig.registerNew(oenContext);
      oenContext = oenContextConfig.get(name);
      Assert.assertNotNull(oenContext);
   }

   @Test
   public void testCreateAllParameters()
   {
      oenContextConfig.load();

      String name = oenContextConfig.generateName();
      Assert.assertNotNull(name);

      OenContext oenContext = oenContextConfig.create(name, "service:blahblahblah", "resourceGroup1",
            "jvmargs=-Darg1=v -Darg4=vi;foo=bar;doo=doo doo;test this prop=y");
      Assert.assertNotNull(oenContext);

      oenContextConfig.registerNew(oenContext);
      oenContext = oenContextConfig.get(name);
      Assert.assertNotNull(oenContext);

      Assert.assertEquals("bar", oenContext.getLaunchParametersMap().get("foo"));
      Assert.assertEquals("doo doo", oenContext.getLaunchParametersMap().get("doo"));
      Assert.assertEquals("y", oenContext.getLaunchParametersMap().get("test this prop"));
      Assert.assertEquals("y", oenContext.getLaunchParametersMap().get("test this prop"));
      Assert.assertEquals("-Darg1=v -Darg2=iv -Darg3=iii -Darg4=vi", oenContext.getLaunchParametersMap().get("jvmargs"));

      Assert.assertEquals("service:blahblahblah", oenContext.getServiceUrl());
      Assert.assertEquals("resourceGroup1", oenContext.getResourceGroup());
   }

   @Test
   public void testRegisterNew()
   {
      oenContextConfig.load();

      String name = oenContextConfig.generateName();
      Assert.assertNotNull(name);

      OenContext oenContext = oenContextConfig.create(name);
      Assert.assertNotNull(oenContext);

      oenContextConfig.registerNew(oenContext);
      oenContext = oenContextConfig.get(name);
      Assert.assertNotNull(oenContext);
   }

   @Test
   public void testGenerateMultipleUniqueNames()
   {
      oenContextConfig.load();

      OenContext oenContext;

      String name1 = oenContextConfig.generateName();
      oenContext = oenContextConfig.create(name1);
      oenContextConfig.registerNew(oenContext);

      String name2 = oenContextConfig.generateName();
      Assert.assertNotSame(name1, name2);
      oenContext = oenContextConfig.create(name2);
      oenContextConfig.registerNew(oenContext);

      OenContextDo oenContextDo = createContextDo(2);
      oenContextDao.add(oenContextDo);

      String name4 = oenContextConfig.generateName();
      Assert.assertEquals(createContextDo(3).getName(), name4);
   }

   @Test
   public void testLoadFromDatabase()
   {
      oenContextDao.add(createContextDo(1));
      oenContextDao.add(createContextDo(2));
      oenContextDao.add(createContextDo(3));

      int loaded = oenContextConfig.load();
      Assert.assertEquals(3, loaded);

      Collection<OenContext> oenContexts = oenContextConfig.getAllRegistered();
      Assert.assertEquals(3, oenContexts.size());
   }

   public static OenContextDo createContextDo(int num)
   {
      OenContextDo oenContextDo = new OenContextDo();
      oenContextDo.setName(OenContextConfig.NAME_BASE + "-" + num);
      oenContextDo.setResourceGroup("");
      oenContextDo.setServiceUrl("");

      return oenContextDo;
   }

   @Autowired
   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   @Autowired
   public void setOenContextDao(OenContextDao oenContextDao)
   {
      this.oenContextDao = oenContextDao;
   }
}
