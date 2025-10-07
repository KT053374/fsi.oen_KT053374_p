package com.cerner.fsi.oen.common.performance;

import org.aspectj.lang.ProceedingJoinPoint;

public interface OenProfiler
{
   Object profileByInterception(ProceedingJoinPoint call) throws Throwable;
   
   OenTimer createTimer(String... nameParts);
}
