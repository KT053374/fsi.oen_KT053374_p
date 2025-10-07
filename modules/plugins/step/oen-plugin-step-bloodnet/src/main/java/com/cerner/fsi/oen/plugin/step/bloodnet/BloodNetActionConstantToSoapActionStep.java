package com.cerner.fsi.oen.plugin.step.bloodnet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.model.event.GeneralProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.model.event.ProcessLevelEvent;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.model.message.MessageContextUtils;
import com.cerner.fsi.oen.model.message.MessageHeaders;
import com.cerner.fsi.oen.model.step.BaseStep;
import com.cerner.fsi.oen.model.step.Step.HandledEventTypes;
import com.cerner.fsi.oen.plugin.connection.webservice.WebserviceClientMessageHeadersConstants;

/**
 * Jesse suggests not sending soap action strings in the client request. Says that it will tie us to
 * soap, when we could be using a different protocol in future. So here we are converting constants
 * to soap action strings.
 * 
 * @author bf3174
 */
@HandledEventTypes({ ProcessLevelEvent.class })
public class BloodNetActionConstantToSoapActionStep extends BaseStep
{
   private Logger log = LoggerFactory.getLogger(BloodNetActionConstantToSoapActionStep.class);

   ///CLOVER:OFF
   @Override
   protected void handleEvent(ProcessLevelEvent event) throws OpenEngineException, InterruptedException
   {
      log.trace("entering handleEvent");
      try
      {
         FlowMessageContext flowMessageContext = MessageContextUtils.getFlowMessage(event.getMessageContext());
         MessageHeaders messageHeaders = flowMessageContext.getMessageHeaders();
         String actionHeader = (String) messageHeaders.get(BloodNetConstants.BLOODNET_ACTION_HEADER);
         log.trace("actionHeader='{}'", actionHeader);
         if (actionHeader == null)
         {
            throw new IllegalStateException("No bloodnet action was specified by header '"
                  + BloodNetConstants.BLOODNET_ACTION_HEADER + "'");
         }
         else
         {
            String soapActionHeader = null;
            if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_RECEIPTED_ISSUE_NOTES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_RECEIPTED_ISSUE_NOTES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.ACKNOWLEDGE_RECEIPTED_ISSUE_NOTES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.ACKNOWLEDGE_RECEIPTED_ISSUE_NOTES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.UPDATE_REAL_TIME_INVENTORY_LEVELS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.UPDATE_REAL_TIME_INVENTORY_LEVELS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.FATE_OF_UNIT))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.FATE_OF_UNIT;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_MANAGED_FACILITIES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_MANAGED_FACILITIES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_AVAILABLE_MODIFIERS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_AVAILABLE_MODIFIERS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_SUPPLIERS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_SUPPLIERS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_SUPPLIER_PRODUCTS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_SUPPLIER_PRODUCTS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_BARCODE_TYPES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_BARCODE_TYPES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_PRODUCT_TYPES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_PRODUCT_TYPES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_BLOOD_NET_PRODUCT))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_BLOOD_NET_PRODUCT;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_TRANSFER_REASONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_TRANSFER_REASONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_DISCARD_REASONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_DISCARD_REASONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_MANUFACTURERS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_MANUFACTURERS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_DEFECT_REASONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_DEFECT_REASONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_FACILITIES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_FACILITIES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_CUSTOM_TRANSFER_LOCATIONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_CUSTOM_TRANSFER_LOCATIONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_COMPONENT_TYPES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_COMPONENT_TYPES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_CANDIDATE_PRODUCTS_FOR_LOT_NUMBER))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_CANDIDATE_PRODUCTS_FOR_LOT_NUMBER;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_FACILITY_ROUTINE_PRODUCTS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_FACILITY_ROUTINE_PRODUCTS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_SUPPLIER_COMPONENTS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_SUPPLIER_COMPONENTS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_FACILITY_ROUTINE_COMPONENTS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_FACILITY_ROUTINE_COMPONENTS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_DISTRIBUTION_SITES))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_DISTRIBUTION_SITES;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_TRANSFUSION_LOCATIONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_TRANSFUSION_LOCATIONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_DISCARD_LOCATIONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_DISCARD_LOCATIONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_DISPENSE_LOCATIONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_DISPENSE_LOCATIONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_CUSTOM_LOCATIONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_CUSTOM_LOCATIONS;
            }
            else if (actionHeader.equals(BloodNetConstants.BloodNetActionsCodified.GET_SENT_TO_LOCATIONS))
            {
               soapActionHeader = BloodNetConstants.BloodNetActionsSoap.GET_SENT_TO_LOCATIONS;
            }
            else
            {
               throw new GeneralProcessLevelException("could not convert actionHeader '" + actionHeader + "' to a soap value.",
                     flowMessageContext);
            }
            log.trace("soapActionHeader='{}'", soapActionHeader);

            messageHeaders.clear(BloodNetConstants.BLOODNET_ACTION_HEADER);
            messageHeaders.set(WebserviceClientMessageHeadersConstants.MESSAGE_HEADER_SOAP_ACTION, soapActionHeader);
            log.trace("messageHeaders.get({})='{}'", WebserviceClientMessageHeadersConstants.MESSAGE_HEADER_SOAP_ACTION,
                  messageHeaders.get(WebserviceClientMessageHeadersConstants.MESSAGE_HEADER_SOAP_ACTION));
         }
      }
      finally
      {
         log.trace("leaving handleEvent");
      }
   }
}