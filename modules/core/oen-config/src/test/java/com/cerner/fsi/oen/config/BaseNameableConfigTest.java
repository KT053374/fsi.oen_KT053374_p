package com.cerner.fsi.oen.config;

import java.util.Collection;

import org.junit.Assert;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.common.state.Identifiable;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.util.ClassMappings;
import com.cerner.fsi.oen.config.context.OenContextConfig;
import com.cerner.fsi.oen.config.dao.NameableDao;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.model.context.BaseOenContext;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;

public abstract class BaseNameableConfigTest<O extends Nameable, D extends NameableDo, X extends NameableType> extends
      BaseConfigTest
{
   protected OenContextConfig oenContextConfig;

   protected OenContext testContext;

   protected ClassMappings classMappings;

   protected abstract String getTestObjectName();

   protected abstract NameableConfig<O, D, X> getNameableConfig();

   protected abstract NameableRegistry<O, D, X> getNameableRegistry();

   protected abstract NameableDao<D> getNameableDao();

   protected abstract O doSimpleCreate();

   protected abstract O newTestNameable();

   private static final ThreadLocal<Integer> changedPropertiesCount = new ThreadLocal<Integer>()
   {
      protected Integer initialValue()
      {
         return 0;
      }
   };

   @Before
   public void setUp()
   {
      changedPropertiesCount.set(0);

      oenContextConfig.load();
      oenContextConfig.registerNew(testContext);
      oenContextConfig.save(testContext);
   }

   @After
   public void tearDown()
   {
      super.tearDown();

      // Clear old ID after a rollback.
      ((BaseOenContext) testContext).setId(null);
   }

   @Test
   public void testGenerateName()
   {
      String name = getNameableConfig().generateName();
      Assert.assertNotNull(name);
   }

   @Test
   public void testCreate()
   {
      getNameableConfig().load();

      O nameable = doSimpleCreate();
      Assert.assertNotNull(nameable);
   }

   @Test
   public void testRegister()
   {
      getNameableConfig().load();

      O nameable = doSimpleCreate();
      getNameableRegistry().registerNew(nameable);

      Assert.assertTrue(getNameableRegistry().isRegistered(nameable.getName()));
   }

   @Test
   public void testRegisterWithPreexistingName()
   {
      getNameableConfig().load();

      getNameableConfig().generateName();

      O nameable = doSimpleCreate();
      getNameableRegistry().registerNew(nameable);

      Assert.assertEquals(1, getNameableRegistry().getAllRegistered().size());
   }

   @Test
   public void testGet()
   {
      getNameableConfig().load();

      O nameable = doSimpleCreate();
      getNameableRegistry().registerNew(nameable);

      nameable = getNameableRegistry().get(nameable.getName());
      Assert.assertNotNull(nameable);
   }

   @Test
   public void testToDataObject()
   {
      O nameable = newTestNameable();
      D nameableDo = getNameableConfig().toDataObject(nameable);

      assertToDataObject(nameable, nameableDo);
   }

   protected abstract void assertToDataObject(O nameable, D nameableDo);

   @Test
   public void testToXmlObject()
   {
      O nameable = newTestNameable();
      X nameableType = getNameableConfig().toXmlObject(nameable, new ObjectFactory());

      assertToXmlObject(nameable, nameableType);
   }

   protected abstract void assertToXmlObject(O nameable, X nameableType);

   @Test
   public void testLoadNothing()
   {
      int loaded = getNameableConfig().load();
      Assert.assertEquals(0, loaded);
      Assert.assertTrue(getNameableConfig().isLoaded());
   }

   @Test
   public void testLoadFromDatabase()
   {
      getNameableDao().add(getNameableConfig().toDataObject(newTestNameable()));
      getNameableDao().add(getNameableConfig().toDataObject(newTestNameable()));
      getNameableDao().add(getNameableConfig().toDataObject(newTestNameable()));

      int loaded = getNameableConfig().load();
      Assert.assertTrue(getNameableConfig().isLoaded());
      Assert.assertEquals(3, loaded);

      Collection<O> nameables = getNameableRegistry().getAllRegistered();
      Assert.assertEquals(3, nameables.size());
   }

   @Test
   public void testSave()
   {
      getNameableConfig().load();

      O nameable = doSimpleCreate();
      getNameableRegistry().registerNew(nameable);

      doSave(nameable);

      getNameableConfig().clear();
      getNameableConfig().load();

      O loaded = getNameableRegistry().get(getTestObjectName());

      Assert.assertTrue(nameable instanceof Identifiable);
      Assert.assertNotNull(((Identifiable) nameable).getId());
      assertSave(nameable, loaded);
   }

   @Test
   public void testSavingIdempotency()
   {
      getNameableConfig().load();

      O nameable = doSimpleCreate();
      getNameableRegistry().registerNew(nameable);

      doSave(nameable);

      // Saving again should not affect database.
      oenSessionFactory.getCurrentSession().flush();
      getNameableConfig().save(nameable);
      oenSessionFactory.getCurrentSession().flush();

      getNameableConfig().clear();
      getNameableConfig().load();

      O loaded = getNameableRegistry().get(getTestObjectName());

      assertSave(nameable, loaded);
   }

   protected void doSave(O nameable)
   {
      getNameableConfig().save(nameable);
   }

   protected void assertSave(O savedNameable, O loadedNameable)
   {
      assertChangedPropertiesCount();
   }

   @Test
   public void testUpdate()
   {
      getNameableConfig().load();

      O nameable = doSimpleCreate();
      getNameableRegistry().registerNew(nameable);

      doSave(nameable);

      nameable = getNameableRegistry().get(getTestObjectName());

      doUpdate(nameable);

      getNameableConfig().clear();
      getNameableConfig().load();

      O loaded = getNameableRegistry().get(getTestObjectName());

      assertUpdate(nameable, loaded);
   }

   protected void doUpdate(O nameable)
   {
      getNameableConfig().save(nameable);
   }

   protected void assertUpdate(O updatedNameable, O loadedNameable)
   {
      assertChangedPropertiesCount();
   }

   @Test
   public void testDelete()
   {
      getNameableConfig().load();

      O nameable = doSimpleCreate();
      getNameableRegistry().registerNew(nameable);

      doSave(nameable);

      getNameableConfig().clear();
      getNameableConfig().load();

      O loaded = getNameableRegistry().get(getTestObjectName());

      assertSave(nameable, loaded);

      getNameableConfig().delete(loaded);

      oenSessionFactory.getCurrentSession().flush();

      assertDelete();
   }

   protected void assertDelete()
   {
      Assert.assertEquals(0, jdbcCount("select * from si_oen_subscription where subscription_type = 'entry'"));
      Assert.assertEquals(0, jdbcCount("select * from si_oen_property where property_type = 'entry'"));
   }

   protected void incrementChangedPropertiesCount(int value)
   {
      int original = changedPropertiesCount.get();
      changedPropertiesCount.set(original + value);
   }

   protected void decrementChangedPropertiesCount(int value)
   {
      int original = changedPropertiesCount.get();
      changedPropertiesCount.set(original - value);
   }

   private void assertChangedPropertiesCount()
   {
      int count = jdbcCount("select * from si_oen_property where property_type = 'entry'");

      Assert.assertEquals(changedPropertiesCount.get().intValue(), count);
   }

   @Autowired
   public void setTestContext(OenContext testContext)
   {
      this.testContext = testContext;
   }

   @Autowired
   public void setOenContextConfig(OenContextConfig oenContextConfig)
   {
      this.oenContextConfig = oenContextConfig;
   }

   @Autowired
   public void setClassMappings(ClassMappings classMappings)
   {
      this.classMappings = classMappings;
   }
}
