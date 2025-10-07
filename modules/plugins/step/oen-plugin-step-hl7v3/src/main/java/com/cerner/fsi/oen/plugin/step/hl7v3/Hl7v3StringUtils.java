/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.hl7v3;

import org.apache.commons.lang.StringUtils;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class Hl7v3StringUtils
{
   public static String convertArtifactIdentiferToSchemaName(final String artifactIdentifier)
   {
      if (artifactIdentifier == null)
      {
         return null;
      }

      String schemaName = artifactIdentifier;

      schemaName = StringUtils.remove(artifactIdentifier, "_");

      return schemaName;
   }

}
