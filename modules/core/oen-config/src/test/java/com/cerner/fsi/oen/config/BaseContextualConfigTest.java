package com.cerner.fsi.oen.config;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.model.context.OenContextual;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

public abstract class BaseContextualConfigTest<O extends Nameable & OenContextual, D extends NameableDo, X extends NameableType>
      extends BaseNameableConfigTest<O, D, X>
{
   protected abstract ContextualConfig<O, D, X> getNameableConfig();

   protected NameableRegistry<O, D, X> getNameableRegistry()
   {
      return getNameableConfig().get(testContext);
   }
}
