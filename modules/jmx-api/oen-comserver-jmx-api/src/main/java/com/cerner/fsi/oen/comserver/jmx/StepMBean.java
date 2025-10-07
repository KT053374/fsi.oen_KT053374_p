package com.cerner.fsi.oen.comserver.jmx;

import java.io.IOException;
import java.util.Map;

import com.cerner.fsi.oen.common.jmx.DeletableMBean;
import com.cerner.fsi.oen.common.jmx.NameableMBean;

public interface StepMBean extends DeletableMBean, NameableMBean
{
   Map<String, String> getStepProperties() throws IOException;

   int getHandledEventsCount() throws IOException;
}
