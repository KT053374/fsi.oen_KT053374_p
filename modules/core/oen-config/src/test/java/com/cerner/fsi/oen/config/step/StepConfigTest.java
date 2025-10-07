package com.cerner.fsi.oen.config.step;

import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.cerner.fsi.oen.config.BaseNoncontextualConfigTest;
import com.cerner.fsi.oen.config.dao.data.step.StepDo;
import com.cerner.fsi.oen.config.dao.step.StepDao;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.model.step.StepTestHelper;
import com.cerner.fsi.oen.model.step.test.SimpleTestStep;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.StepType;

public class StepConfigTest extends BaseNoncontextualConfigTest<Step, StepDo, StepType>
{
   private static final String PROPERTY_VALUE_DESCRIPTION = "This is a step.";

   private static final String PROPERTY_NAME_PROP = "prop";

   private static final String PROPERTY_VALUE_PROP = "prop";

   private StepConfig stepConfig;

   private StepDao stepDao;

   protected String getTestObjectName()
   {
      Map<String, String> stepProperties = new HashMap<String, String>(1);
      stepProperties.put(PROPERTY_NAME_PROP, SimpleTestStep.DEFAULT_PROP);

      return StepNameUtils.generateName(SimpleTestStep.class, classMappings, stepProperties);
   }

   protected StepConfig getNameableConfig()
   {
      return stepConfig;
   }

   protected StepDao getNameableDao()
   {
      return stepDao;
   }

   @Override
   protected Step doSimpleCreate()
   {
      return stepConfig.create(null, SimpleTestStep.class, null);
   }

   @Override
   protected Step newTestNameable()
   {
      SimpleTestStep step = StepTestHelper.createSimpleTestStep();
      step.setDescription(PROPERTY_VALUE_DESCRIPTION);
      step.setProp(PROPERTY_VALUE_PROP);

      return step;
   }

   @Override
   protected void assertToDataObject(Step step, StepDo stepDo)
   {
      Assert.assertEquals(step.getName(), stepDo.getName());
      Assert.assertTrue(step instanceof SimpleTestStep);
      Assert.assertEquals(((SimpleTestStep) step).getProp(), stepDo.getStepProperties()
            .getProperties()
            .get(PROPERTY_NAME_PROP)
            .getValue());
      Assert.assertEquals(step.getDescription(), stepDo.getDescription());
      Assert.assertEquals(SimpleTestStep.class.getSimpleName(), stepDo.getStepType());
   }

   @Override
   protected void assertToXmlObject(Step step, StepType stepType)
   {
      Assert.assertEquals(step.getName(), stepType.getName());
      Assert.assertTrue(step instanceof SimpleTestStep);
      Assert.assertEquals(((SimpleTestStep) step).getProp(),
            XmlSchemaUtils.propertiesToMap(stepType.getStepProperties()).get(PROPERTY_NAME_PROP));
      Assert.assertEquals(step.getDescription(), stepType.getDescription());
      Assert.assertEquals(SimpleTestStep.class.getSimpleName(), stepType.getType());
   }

   @Override
   protected void assertSave(Step savedStep, Step loadedStep)
   {
      int count;

      count = jdbcTemplate.queryForObject("select count(*) from si_oen_step", Integer.class);
      Assert.assertEquals(1, count);

      // Description is unvalued.
      Assert.assertEquals(null,
            jdbcTemplate.queryForList("select description from si_oen_step where si_oen_step_id = ?", savedStep.getId())
                  .get(0)
                  .get("DESCRIPTION"));

      // Property was not saved because it was a default value.
      count = jdbcCount("select * from si_oen_property where property_name = ?", PROPERTY_NAME_PROP);
      Assert.assertEquals(0, count);

      super.assertSave(savedStep, loadedStep);
   }

   @Override
   protected void doUpdate(Step step)
   {
      Assert.assertTrue(step instanceof SimpleTestStep);

      // Set description.
      ((SimpleTestStep) step).setDescription(PROPERTY_VALUE_DESCRIPTION);

      // Change a property.
      ((SimpleTestStep) step).setProp(PROPERTY_VALUE_PROP);
      incrementChangedPropertiesCount(1);

      super.doUpdate(step);
   }

   @Override
   protected void assertUpdate(Step updatedStep, Step loadedStep)
   {
      int count;

      // The existing step was modified so a new step was not inserted.
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_step", Integer.class);
      Assert.assertEquals(1, count);

      // Expected properties count is the number of step properties plus the property set.
      count = jdbcTemplate.queryForObject("select count(*) from si_oen_property", Integer.class);
      Assert.assertEquals(2, count);

      // Description was updated.
      Assert.assertEquals(PROPERTY_VALUE_DESCRIPTION,
            jdbcTemplate.queryForList("select description from si_oen_step where si_oen_step_id = ?", updatedStep.getId())
                  .get(0)
                  .get("DESCRIPTION"));

      // Property was updated.
      Assert.assertEquals(PROPERTY_VALUE_PROP,
            jdbcTemplate.queryForList("select property_value_txt from si_oen_property where property_name = ?", PROPERTY_NAME_PROP)
                  .get(0)
                  .get("PROPERTY_VALUE_TXT"));

      super.assertUpdate(updatedStep, loadedStep);
   }

   @Override
   protected void assertDelete()
   {
	   int count = jdbcTemplate.queryForObject("select count(*) from si_oen_comchannel", Integer.class);
	   Assert.assertEquals(0, count);
   }

   @Test
   public void testRegisterWithPreexistingName()
   {
      stepConfig.load();

      final String prop = "test";

      Map<String, String> props = new HashMap<String, String>(1);
      props.put("prop", prop);

      String name = createStepName(prop);

      SimpleTestStep step = (SimpleTestStep) stepConfig.create(name, SimpleTestStep.class, props);
      stepConfig.registerNew(step);

      Assert.assertEquals(1, stepConfig.getAllRegistered().size());
   }

   @Test(expected = IllegalArgumentException.class)
   public void testIllegalName()
   {
      stepConfig.load();

      Step step = (SimpleTestStep) stepConfig.create("test", SimpleTestStep.class, null);
      stepConfig.registerNew(step);
   }

   @Test(expected = IllegalArgumentException.class)
   public void testNameClash()
   {
      stepConfig.load();

      final String prop = "test";

      Map<String, String> props = new HashMap<String, String>(1);
      props.put("prop", prop);

      Step step = (SimpleTestStep) stepConfig.create(createStepName(prop), SimpleTestStep.class, props);
      stepConfig.registerNew(step);

      step = stepConfig.create(null, SimpleTestStep.class, props);
      stepConfig.registerNew(step);
   }

   @Test
   public void testNameOverride()
   {
      stepConfig.load();

      final String prop = "test";

      Map<String, String> props = new HashMap<String, String>(1);
      props.put("prop", prop);

      Step step = (SimpleTestStep) stepConfig.create(null, SimpleTestStep.class, props);
      stepConfig.registerNew(step, true);

      step = (SimpleTestStep) stepConfig.create("test1", SimpleTestStep.class, props);
      stepConfig.registerNew(step, true);

      step = stepConfig.create("test2", SimpleTestStep.class, props);
      stepConfig.registerNew(step, true);

      // "test1" and "test2" are override names for the same object.
      Assert.assertEquals(1, stepConfig.getAllRegistered().size());

      step = stepConfig.create("test3", SimpleTestStep.class, null);
      stepConfig.registerNew(step, true);

      // "test3" is an override for a new object.
      Assert.assertEquals(2, stepConfig.getAllRegistered().size());
   }

   @Test(expected = IllegalArgumentException.class)
   public void testNameOverrideAndClash()
   {
      stepConfig.load();

      final String prop = "test";

      Map<String, String> props = new HashMap<String, String>(1);
      props.put("prop", prop);

      Step step = (SimpleTestStep) stepConfig.create("test1", SimpleTestStep.class, props);
      stepConfig.registerNew(step, true);

      // Passed name is the internally generated name that was overridden by "test1".
      step = stepConfig.create(createStepName(prop), SimpleTestStep.class, props);
      stepConfig.registerNew(step, true);
   }

   private static String createStepName(String prop)
   {
      Map<String, String> props = new HashMap<String, String>(1);
      props.put("prop", prop);
      return createStepName(props);
   }

   private static String createStepName(Map<String, String> props)
   {
      return SimpleTestStep.class.getSimpleName() + "[" + StepNameUtils.hashCode(props) + "]";
   }

   @Autowired
   public void setStepConfig(StepConfig stepConfig)
   {
      this.stepConfig = stepConfig;
   }

   @Autowired
   public void setStepDao(StepDao stepDao)
   {
      this.stepDao = stepDao;
   }
}
