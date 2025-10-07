/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template.definition;

import java.util.Set;

import com.cerner.fsi.oen.common.property.DescribedProperties;
import com.cerner.fsi.oen.common.property.DescribedType;
import com.cerner.fsi.oen.model.template.Template;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public interface TemplateDefinition<T extends Template> extends DescribedType, DescribedProperties
{
   T mergeTemplate(T templateInput) throws TemplateException;
   
   Set<String> getReadOnlyProperties();
}
