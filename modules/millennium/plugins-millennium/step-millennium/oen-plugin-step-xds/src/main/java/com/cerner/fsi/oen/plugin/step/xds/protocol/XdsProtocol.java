package com.cerner.fsi.oen.plugin.step.xds.protocol;

import java.util.Arrays;
import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.plugin.connection.webservice.SoapProtocol;
import com.cerner.fsi.oen.plugin.step.hl7v3.Hl7v3Constants;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;
import com.cerner.fsi.oen.plugin.step.xds.schema.XdsEbXmlSchemaConstants;
import com.cerner.fsi.oen.plugin.step.xml.ebxml.EbXmlSchemaConstants;

@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.description")
public class XdsProtocol extends SoapProtocol
{
   public static final String DEFAULT_APPLICATION_PROTOCOL_NAME = "XDS";

   public static final String[] DEFAULT_APPLICATION_PROTOCOL_VERSION = { "b" };

   public static final List<String> DEFAULT_ELEMENT_PACKAGES = Arrays.asList(XdsEbXmlSchemaConstants.JAXB_CONTEXT_PATH_XDS_ALL);

   public XdsProtocol()
   {
      super(DEFAULT_ELEMENT_PACKAGES, DEFAULT_APPLICATION_PROTOCOL_NAME, DEFAULT_APPLICATION_PROTOCOL_VERSION, DEFAULT_CHARSET);
      setWsAddressingEnabled(true);
      setWsAddressingRequired(true);
   }
}
