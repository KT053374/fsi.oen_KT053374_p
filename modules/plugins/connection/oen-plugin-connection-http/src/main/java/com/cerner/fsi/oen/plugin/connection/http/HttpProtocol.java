package com.cerner.fsi.oen.plugin.connection.http;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;
import com.cerner.fsi.oen.model.protocol.EofProtocol;
import com.cerner.fsi.oen.model.protocol.MutableAcknowledgmentProtocol;
import com.cerner.fsi.oen.model.protocol.MutableApplicationProtocolLayer;
import com.cerner.fsi.oen.plugin.connection.http.i18n.OenHttpConnI18n;

@TypeDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.protocol.properties.http.display")
@TypeDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.protocol.properties.http.description")
public class HttpProtocol extends EofProtocol implements MutableApplicationProtocolLayer, MutableAcknowledgmentProtocol
{
   @Property
   @PropertyDisplay(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.protocol.properties.httprotocol.mimetype.display")
   @PropertyDescription(i18nClass = OenHttpConnI18n.class, i18nKey = "oen.protocol.properties.httprotocol.mimetype.description")
   @PropertyRequired(false)
   protected String mimeType;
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

   public void setMimeType(String mimeType)
   {
      this.mimeType = mimeType;
   }

   public String getMimeType()
   {
      return mimeType;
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

   @Override
   public String toString()
   {
      return "HttpProtocol [" + getBaseToString() + ", getMimeType= "  + getMimeType() + "]";
   }

}
