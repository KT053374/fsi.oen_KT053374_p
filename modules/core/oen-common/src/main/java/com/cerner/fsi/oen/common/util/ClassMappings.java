package com.cerner.fsi.oen.common.util;

import java.util.Map;

public interface ClassMappings
{
   <T> Class<? extends T> get(Class<T> expectedClass, String... keyParts);

   String get(Class<?> clazz);

   boolean isMapping(String... keyParts);

   <T> boolean isMapping(Class<T> expectedClass, String... keyParts);

   boolean isMapping(Class<?> clazz);

   Map<String, Class<?>> getGroup(Class<?> clazz);

   Class<?> getCategory(Class<?> clazz);
}