package com.cerner.fsi.oen.model.context;

import com.cerner.fsi.oen.common.state.Nameable;

public interface OenContextual extends Nameable
{
   OenContext getOenContext();
}
