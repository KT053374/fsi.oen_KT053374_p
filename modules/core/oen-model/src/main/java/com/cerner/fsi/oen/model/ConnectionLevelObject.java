package com.cerner.fsi.oen.model;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.connection.Connection;

public interface ConnectionLevelObject extends Nameable
{
   Connection<?> getConnection();
}
