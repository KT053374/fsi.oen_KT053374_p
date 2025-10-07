package com.cerner.fsi.oen.plugin.connection.webservice;

import java.util.ArrayList;
import java.util.List;

import javax.xml.namespace.QName;

import org.apache.commons.lang.StringUtils;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.connection.conversation.Conversation;
import com.cerner.fsi.oen.model.connection.conversation.ReadException;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import javax.xml.ws.soap.SOAPFaultException;
@TypeDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.connection.soapfaultreadexception.display")
@TypeDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.connection.soapfaultreadexception.description")
public class SoapFaultReadException extends ReadException
{
   private static final long serialVersionUID = -2244624924332831760L;

   private SOAPFaultException soapFault;
   private String code;
   private String subCode;
   private String node;
   private String role;
   private String reason;
   private List<String> details;

   public SoapFaultReadException(OenContext oenContext)
   {
      super(oenContext);
   }

   public SoapFaultReadException(Exception parentException, Conversation<?> conversation)
   {
      super(parentException, conversation);
   }

   public SoapFaultReadException(String message, Conversation<?> conversation)
   {
      super(message, conversation);
   }

   public SoapFaultReadException(Conversation<?> conversation)
   {
      super(conversation);
   }

   /**
    * Get the <code>SoapFault</code>.
    * 
    * @return The <code>SoapFault</code>
    */
   public SOAPFaultException getSoapFault()
   {
      return soapFault;
   }

   /**
    * Set the <code>SoapFault</code>.
    * 
    * @param soapFault
    *           The <code>SoapFault</code>
    */
   public void setSoapFault(SOAPFaultException soapFault)
   {
      this.soapFault = soapFault;
      parseSoapFault();
   }

   /**
    * A code for identifying the fault.
    * 
    * @return The code for identifying the fault.
    */
   public String getCode()
   {
      return code;
   }

   /**
    * A sub-code for additional context about the fault code.
    * 
    * @return The sub-code for additional context about the fault code.
    */
   public String getSubCode()
   {
      return subCode;
   }

   /**
    * Get the information about which SOAP node on the SOAP message path caused the fault to happen.
    * 
    * @return The information about which SOAP node on the SOAP message path caused the fault to
    *         happen.
    */
   public String getNode()
   {
      return node;
   }

   /**
    * Get the role the node was operating in at the point the fault occurred.
    * 
    * @return The role the node was operating in at the point the fault occurred.
    */
   public String getRole()
   {
      return role;
   }

   /**
    * A human readable explanation of the fault.
    * 
    * @return The human readable explanation of the fault.
    */
   public String getReason()
   {
      return reason;
   }

   /**
    * The detail information carries application specific error information.
    * 
    * @return The application specific error information.
    */
   public List<String> getDetails()
   {
      if (details == null)
      {
         details = new ArrayList<String>();
      }

      return details;
   }

   /**
    * Parse a SOAP fault response, and extract the additional details.
    */
   private void parseSoapFault()
   {
      if (soapFault != null)
      {
         QName faultCode = soapFault.getFault().getFaultCodeAsQName();

         //Always use the fault code, which is required to be valued. If the fault code did not
         //get valued, fall back to the code which is usually the SOAP fault message text.
         if (faultCode != null && StringUtils.isNotBlank(faultCode.getLocalPart()))
         {
            code = faultCode.getLocalPart();
         }
         else
         {
            code = soapFault.getFault().getFaultCode();
         }

         while (soapFault.getFault().getFaultSubcodes().hasNext())
         {
            subCode = (String) soapFault.getFault().getFaultSubcodes().next();
         }

         node = soapFault.getFault().getFaultNode();
         role = soapFault.getFault().getFaultRole();
         reason = soapFault.getMessage();

         if (soapFault.getFault().getDetail() != null)
         {
            parseDetail(soapFault.getFault().getDetail());
         }
      }
   }

   /**
    * Recursively parse the detail section. This parsing is not service specific, and just extracts
    * all text content, with attributes ignored. If the detail text is descriptive, i.e.
    * java.net.ConnectException, this parsing works, but for less descriptive text i.e. 7896, this
    * is less than ideal.
    * 
    * @param node
    */
   private void parseDetail(Node node)
   {
      NodeList nodeList = node.getChildNodes();

      for (int i = 0; i < nodeList.getLength(); i++)
      {
         Node currentNode = nodeList.item(i);
         if (currentNode.getNodeType() == Node.ELEMENT_NODE)
         {
            parseDetail(currentNode);
         }
         else if (currentNode.getNodeType() == Node.TEXT_NODE)
         {
            String value = StringUtils.trimToNull(currentNode.getNodeValue());

            if (value != null)
            {
               getDetails().add(value);
            }
         }
      }
   }

   @Override
   public String getMessage()
   {
      return "[code=" + code + ", subCode=" + subCode + ", node=" + node + ", role=" + role + ", reason=" + reason + ", details="
            + details + ", message=" + super.getMessage() + "]";
   }

}
