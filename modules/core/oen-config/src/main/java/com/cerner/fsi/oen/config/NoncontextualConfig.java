package com.cerner.fsi.oen.config;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.schema.xml.bind.config.NameableType;

public interface NoncontextualConfig<O extends Nameable, D extends NameableDo, X extends NameableType> extends
      NameableConfig<O, D, X>, NameableRegistry<O, D, X>
{
   O create(X nameableType);
}
