/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.comchannel;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface ComChannelTypeAwareConnectionAdapterDescriptor
{
   String getChannelType();

   String getChannelName();
}
