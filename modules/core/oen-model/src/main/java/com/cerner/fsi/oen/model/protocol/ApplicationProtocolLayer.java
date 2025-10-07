package com.cerner.fsi.oen.model.protocol;

public interface ApplicationProtocolLayer
{
   String DEFAULT_APPLICATION_PROTOCOL_NAME = null;

   String[] DEFAULT_APPLICATION_PROTOCOL_VERSION = null;

   String DEFAULT_ACK = null;

   String DEFAULT_NACK = null;

   String getApplicationProtocolName();

   String[] getApplicationProtocolVersion();

   String getDefaultAck();

   String getDefaultNack();
}
