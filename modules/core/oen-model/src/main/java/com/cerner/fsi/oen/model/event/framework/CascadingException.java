package com.cerner.fsi.oen.model.event.framework;

import java.util.Collection;

import com.cerner.fsi.oen.model.event.OpenEngineException;

public interface CascadingException<E extends OpenEngineException>
{
   Collection<E> getExceptionCascade();
}
