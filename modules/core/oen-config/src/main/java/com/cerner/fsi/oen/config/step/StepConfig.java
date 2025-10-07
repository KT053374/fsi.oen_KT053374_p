package com.cerner.fsi.oen.config.step;

import java.util.Map;

import org.springframework.transaction.annotation.Transactional;

import com.cerner.fsi.oen.config.NoncontextualConfig;
import com.cerner.fsi.oen.config.dao.data.step.StepDo;
import com.cerner.fsi.oen.model.step.Step;
import com.cerner.fsi.oen.schema.xml.bind.config.StepType;

/**
 * Configuration API for Step domain objects.
 * 
 * @author Jesse Wyatt
 * @author Foreign System Interfaces
 */
public interface StepConfig extends NoncontextualConfig<Step, StepDo, StepType>
{
   String NAME_BASE = "Step";

   Step create(String name, Class<? extends Step> stepClass, Map<String, String> stepProperties);

   @Transactional
   Step get(Class<? extends Step> stepClass, Map<String, String> stepProperties);

   void registerNew(Step step, boolean allowNameOverride);

   void clearNameOverrides();
}
