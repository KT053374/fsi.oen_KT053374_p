package com.cerner.fsi.oen.plugin.step.audit.model;

import com.cerner.fsi.oen.model.endpoint.Endpoint;
import com.cerner.fsi.oen.model.message.MessageContext;

public interface MessageLogger
{
   public static final String MESSAGE_LOGGER_NAME = "oenMessageLogger";

   void init();

   void log(Endpoint endpoint, MessageContext messageContext, boolean compress, int compressionChunkSize, int compressionLevel);
}
