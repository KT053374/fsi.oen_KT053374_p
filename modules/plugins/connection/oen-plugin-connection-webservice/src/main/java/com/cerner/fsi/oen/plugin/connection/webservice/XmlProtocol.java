package com.cerner.fsi.oen.plugin.connection.webservice;

import java.util.List;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.common.property.DescribedType.TypeHidden;
import com.cerner.fsi.oen.model.protocol.MutableApplicationProtocolLayer;
import com.cerner.fsi.oen.model.protocol.MutableCharsetProtocol;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.plugin.connection.webservice.i18n.OenWebserviceConnI18n;

@TypeDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.xml.display")
@TypeDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.xml.description")
@TypeHidden(false)
public class XmlProtocol extends NullProtocol implements MutableApplicationProtocolLayer, MutableCharsetProtocol
{
   @PropertyDisplay(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.xml.typepackages.display")
   @PropertyDescription(i18nClass = OenWebserviceConnI18n.class, i18nKey = "oen.protocol.properties.xml.typepackages.description")
   @PropertyRequired(false)
   protected List<String> elementPackages;

   public XmlProtocol()
   {
   }

   public XmlProtocol(List<String> elementPackages, String applicationProtocolName, String[] applicationProtocolVersion,
         String charset)
   {
      this.elementPackages = elementPackages;
      this.applicationProtocolName = applicationProtocolName;
      this.applicationProtocolVersion = applicationProtocolVersion;
      this.charset = charset;
   }

   @Override
   public String getCharset()
   {
      return charset;
   }

   @Override
   public void setCharset(String charset)
   {
      this.charset = charset;
   }

   @Override
   public void setApplicationProtocolName(String applicationProtocolName)
   {
      this.applicationProtocolName = applicationProtocolName;
   }

   @Override
   public void setApplicationProtocolVersion(String[] applicationProtocolVersion)
   {
      this.applicationProtocolVersion = applicationProtocolVersion;
   }

   @Override
   public void setDefaultAck(String defaultAck)
   {
      this.defaultAck = defaultAck;
   }

   @Override
   public void setDefaultNack(String defaultNack)
   {
      this.defaultNack = defaultNack;
   }

   public void setElementPackages(List<String> elementPackages)
   {
      this.elementPackages = elementPackages;
   }

   public List<String> getElementPackages()
   {
      return elementPackages;
   }

   @Override
   public String toString()
   {
      return "XmlProtocol [elementPackages=" + elementPackages + ", " + getBaseToString() + "]";
   }

}
