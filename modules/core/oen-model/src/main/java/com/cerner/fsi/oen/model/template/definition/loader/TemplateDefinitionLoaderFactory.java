/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition.loader;


/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface TemplateDefinitionLoaderFactory
{
   String NAME = "oenTemplateDefinitionLoaderFactory";
   
   TemplateDefinitionLoader createTemplateDefinitionLoader();
}
