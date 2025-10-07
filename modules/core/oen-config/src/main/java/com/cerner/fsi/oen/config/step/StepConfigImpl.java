package com.cerner.fsi.oen.config.step;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.property.DirtyPropertiesMappingRule;
import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.common.state.SetName;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.config.BaseNoncontextualConfig;
import com.cerner.fsi.oen.config.NameableObjectSnapshotStore;
import com.cerner.fsi.oen.config.dao.NoncontextualNameableDao;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;
import com.cerner.fsi.oen.config.dao.data.step.StepDo;
import com.cerner.fsi.oen.config.dao.step.StepDao;
import com.cerner.fsi.oen.config.i18n.OenConfigI18n;
import com.cerner.fsi.oen.config.util.PropertyUtils;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.schema.xml.bind.XmlSchemaUtils;
import com.cerner.fsi.oen.schema.xml.bind.config.ObjectFactory;
import com.cerner.fsi.oen.schema.xml.bind.config.PropertiesType;
import com.cerner.fsi.oen.schema.xml.bind.config.StepType;

/**
 * Configuration API for Step domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public class StepConfigImpl extends BaseNoncontextualConfig<Step, StepDo, StepType> implements StepConfig
{
   public static final String NAME_BASE = "Step";

   private final ThreadLocal<NameableObjectSnapshotStore<NameOverride>> nameOverrides = new ThreadLocal<NameableObjectSnapshotStore<NameOverride>>()
   {
      protected NameableObjectSnapshotStore<NameOverride> initialValue()
      {
         return new NameableObjectSnapshotStore<NameOverride>();
      };
   };

   private volatile StepDao stepDao;

   public StepConfigImpl()
   {
   }

   @Override
   protected String getConfigType()
   {
      return OenConfigI18n.get("oen.config.nameable.type_step");
   }

   @Override
   protected StepRegistry initRegistry()
   {
      return new StepRegistry(this);
   }

   @Override
   public String generateName(Step step)
   {
      return super.generateName(step);
   }

   @Override
   protected String deriveNameBase(Nameable... nameComponents)
   {
      String nameBase;
      if (nameComponents == null || nameComponents.length == 0)
      {
         nameBase = NAME_BASE;
      }
      else
      {
         nameBase = StepNameUtils.generateName((Step) nameComponents[0], classMappings);
      }

      return nameBase;
   }

   @Override
   protected boolean isIncrementOnNameExisting()
   {
      return false;
   }

   @Override
   public Step create(String name, Class<? extends Step> stepClass, final Map<String, String> stepProperties)
   {
      BaseStep baseStep = null;
      if (name != null)
      {
         baseStep = (BaseStep) get(name);
      }

      if (baseStep != null)
      {
         return baseStep;
      }

      try
      {
         baseStep = (BaseStep) stepClass.getConstructor().newInstance();
      }
      catch (Exception e)
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.step.err.invalid_step_type", stepClass.getName()), e);
      }

      if (stepProperties != null)
      {
         new PropertyMapper.To(baseStep, new DescribedPropertiesMappingRule(false))
         {
            @Override
            public Object forEachProperty(String propName)
            {
               return stepProperties.get(propName);
            }
         };
      }

      baseStep.setName(name);

      return baseStep;
   }

   @Override
   protected Step loadOrCreate(StepDo stepDo)
   {
      final BaseStep baseStep;

      final PropertySetDo stepProperties = stepDo.getStepProperties();

      baseStep = (BaseStep) create(stepDo.getName(), classMappings.get(Step.class, stepDo.getStepType()),
            stepProperties != null ? stepProperties.propertiesToMap() : null);

      if (stepDo.getId() == null)
      {
         baseStep.setId(stepDo.getId());
      }
      baseStep.setDescription(stepDo.getDescription());

      return baseStep;
   }

   @Override
   public Step create(StepType stepType)
   {
      final BaseStep baseStep = (BaseStep) create(stepType.getName(), classMappings.get(Step.class, stepType.getType()),
            XmlSchemaUtils.propertiesToMap(stepType.getStepProperties()));

      baseStep.setDescription(stepType.getDescription());

      return baseStep;
   }

   @Override
   public StepDo toDataObject(Step step)
   {
      final StepDo stepDo;

      final Long id = step.getId();
      if (id == null)
      {
         stepDo = new StepDo();
      }
      else
      {
         if (!isDataAccessEnabled())
         {
            throw new IllegalStateException(OenConfigI18n.get("oen.config.registry.data_access_disabled", getConfigType()));
         }

         stepDo = stepDao.findById(id);

         if (stepDo == null)
         {
            return null;
         }
      }

      stepDo.setName(step.getName());
      stepDo.setDescription(step.getDescription());
      stepDo.setStepType(classMappings.get(step.getClass()));

      PropertySetDo stepPropertySetDo = stepDo.getStepProperties();
      if (stepPropertySetDo == null)
      {
         stepPropertySetDo = new PropertySetDo();
         stepDo.setStepProperties(stepPropertySetDo);
      }
      PropertyUtils.mapPropertySetDo(stepPropertySetDo, step);

      return stepDo;
   }

   @Override
   public StepType toXmlObject(Step step, final ObjectFactory factory)
   {
      StepType stepType = factory.createStepType();

      stepType.setName(step.getName());
      stepType.setDescription(step.getDescription());
      stepType.setType(classMappings.get(step.getClass()));

      final PropertiesType stepProperties = factory.createPropertiesType();
      new PropertyMapper.From(step, new DescribedPropertiesMappingRule(false), new DirtyPropertiesMappingRule(step.getClass()))
      {
         @Override
         public void forEachProperty(String propName, String propValue)
         {
            if (propValue != null)
            {
               PropertiesType.Property prop = factory.createPropertiesTypeProperty();
               prop.setName(propName);
               prop.setValue(propValue);
               stepProperties.getProperty().add(prop);
            }
         }
      };
      stepType.setStepProperties(stepProperties);

      return stepType;
   }

   @Override
   public void clear()
   {
      super.clear();
      nameOverrides.get().clear();
   }

   @Override
   public void clearNameOverrides()
   {
      nameOverrides.get().clear();
   }

   @Override
   public void registerNew(Step step)
   {
      registerNew(step, false);
   }

   @Override
   public void registerNew(Step step, boolean allowNameOverride)
   {
      checkLoaded();

      String overriddenName = null;

      String name = step.getName();
      if (name == null)
      {
         name = generateName(step);
         ((SetName) step).setName(name);
      }

      try
      {
         checkPassedNameForConsistency(name, step);
      }
      catch (IllegalArgumentException iae)
      {
         if (!allowNameOverride)
         {
            throw iae;
         }

         overriddenName = name;
         ((BaseStep) step).setName(generateName(step));
      }

      if (overriddenName == null)
      {
         super.registerNew(step);
         return;
      }

      if (super.get(step.getName()) == null)
      {
         registerNew(step);
      }

      NameOverride nameOverride = new NameOverride(overriddenName, step.getName());

      if (nameOverrides.get().contains(overriddenName))
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.step.err.override_name.exists", overriddenName,
               step.getName()));
      }

      nameOverrides.get().add(nameOverride);
   }

   private void checkPassedNameForConsistency(String name, Step step)
   {
      String nameBase = deriveNameBase(step);
      if (!name.equals(nameBase))
      {
         throw new IllegalArgumentException(OenConfigI18n.get("oen.config.step.err.invalid_step_name", name, nameBase));
      }
   }

   @Override
   public Step get(Class<? extends Step> stepClass, final Map<String, String> stepProperties)
   {
      // Create a template of the properties from which to derive default values for any properties
      // left blank.
      Step stepTemplate = create(null, stepClass, stepProperties);
      final Map<String, String> stepPropertiesTemplate = new HashMap<String, String>();

      new PropertyMapper.From(stepTemplate, new DescribedPropertiesMappingRule(false))
      {
         @Override
         public void forEachProperty(String propName, String propValue)
         {
            stepPropertiesTemplate.put(propName, stepProperties.containsKey(propName) ? stepProperties.get(propName) : propValue);
         }
      };

      String name = StepNameUtils.generateName(stepClass, classMappings, stepPropertiesTemplate);

      return get(name);
   }

   @Override
   public Step get(String name)
   {
      if (nameOverrides.get().contains(name))
      {
         name = nameOverrides.get().get(name).overrideName;
      }

      return super.get(name);
   }

   @Override
   public boolean isRegistered(String name)
   {
      if (nameOverrides.get().contains(name))
      {
         name = nameOverrides.get().get(name).overrideName;
      }

      return super.isRegistered(name);
   }

   @Override
   public Collection<String> commitNew()
   {
      Collection<String> names = super.commitNew();
      nameOverrides.get().commitSnapshot();

      return names;
   }

   @Override
   public void newSnapshot()
   {
      super.newSnapshot();
      nameOverrides.get().newSnapshot();
   }

   @Override
   public Collection<String> undoSnapshot()
   {
      Collection<String> names = super.undoSnapshot();
      nameOverrides.get().undoSnapshotAndRemoveObjects();
      return names;
   }

   @Override
   public void delete(String name)
   {
      if (nameOverrides.get().contains(name))
      {
         super.delete(nameOverrides.get().get(name).overrideName);
         nameOverrides.get().remove(name);
      }
      else
      {
         super.delete(name);
      }
   }

   @Override
   protected NoncontextualNameableDao<StepDo> getNameableDao()
   {
      return stepDao;
   }

   public void setStepDao(StepDao stepDao)
   {
      this.stepDao = stepDao;
   }

   public static final class StepRegistry extends BaseNoncontextualRegistry<Step, StepDo, StepType>
   {
      private StepRegistry(StepConfigImpl stepConfig)
      {
         super(stepConfig);
      }
   }

   private static class NameOverride implements Nameable
   {
      String name;

      String overrideName;

      NameOverride(String name, String overrideName)
      {
         this.name = name;
         this.overrideName = overrideName;
      }

      @Override
      public String getName()
      {
         return name;
      }
   }
}
