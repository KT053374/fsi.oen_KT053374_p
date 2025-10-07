/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition.loader;

import java.net.URI;

import com.cerner.fsi.oen.model.template.definition.RootTemplateDefinition;
import com.cerner.fsi.oen.model.template.definition.TemplateException;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface TemplateDefinitionLoader
{
   RootTemplateDefinition loadTemplateDefinition(URI templateDefinitionUri) throws TemplateException;
}
