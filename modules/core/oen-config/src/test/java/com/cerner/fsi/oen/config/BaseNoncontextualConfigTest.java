package com.cerner.fsi.oen.config;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

public abstract class BaseNoncontextualConfigTest<O extends Nameable, D extends NameableDo, X extends NameableType> extends
      BaseNameableConfigTest<O, D, X>
{
   protected abstract NoncontextualConfig<O, D, X> getNameableConfig();

   protected NameableRegistry<O, D, X> getNameableRegistry()
   {
      return getNameableConfig();
   }
}
