/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.step.xds.transform;

import com.cerner.fsi.xds.common.XDSValueObject;
import com.cerner.fsi.xds.common.metadata.XDSSubmissionSet;
import com.cerner.fsi.xds.common.metadata.query.registry.XDSRegistryQuery;
import com.cerner.fsi.xds.common.pixv3.XDSPIXV3QueryRequest;
import com.cerner.fsi.xds.common.retrievedoc.XDSRetrieveDocumentSet;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class XdsTransformerFactory
{
   public XdsTransformer createTransformer(XDSValueObject valueObject)
   {
      if (valueObject == null)
      {
         throw new NullPointerException();
      }

      XdsTransformer transformer;

      if (valueObject instanceof XDSSubmissionSet)
      {
         transformer = new XdsSubmissionSetTransformer((XDSSubmissionSet) valueObject);
      }
      else if (valueObject instanceof XDSRegistryQuery)
      {
         transformer = new XdsRegistryQueryTransformer((XDSRegistryQuery) valueObject);
      }
      else if (valueObject instanceof XDSPIXV3QueryRequest)
      {
         transformer = new XdsPixV3QueryRequestTransformer((XDSPIXV3QueryRequest) valueObject);
      }
      else if (valueObject instanceof XDSRetrieveDocumentSet)
      {
         transformer = new XdsRetrieveDocumentSetTransformer((XDSRetrieveDocumentSet) valueObject);
      }
      else
      {
         throw new IllegalArgumentException();
      }

      return transformer;
   }

}
