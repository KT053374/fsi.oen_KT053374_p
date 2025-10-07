package com.cerner.fsi.oen.model.event;

import com.cerner.fsi.oen.model.EndpointLevelObject;

public interface EndpointLevelEvent extends OpenEngineEvent, EndpointLevelObject
{
   Boolean getAcknowledgable();

   void setAcknowledgable(Boolean acknowledgable);

   Boolean getMultiSession();

   void setMultiSession(Boolean multiSession);

   String getConnectionType();

   void setConnectionType(String connectionType);

   String getApplicationProtocolName();

   void setApplicationProtocolName(String applicationProtocolName);

   String[] getApplicationProtocolVersion();

   void setApplicationProtocolVersion(String[] applicationProtocolVersion);
}