/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template;

import com.cerner.fsi.oen.common.state.Nameable;
import com.cerner.fsi.oen.model.template.definition.TemplateDefinition;
import com.cerner.fsi.oen.plugin.OenPluginType;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface OenTemplate extends OenPluginType, TemplateDefinition<RootTemplate>, Nameable
{
}
