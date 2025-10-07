package com.cerner.fsi.oen.plugin.connection.comservice;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.common.property.DescribedType.TypeHidden;
import com.cerner.fsi.oen.model.protocol.MutableApplicationProtocolLayer;
import com.cerner.fsi.oen.model.protocol.MutableCharsetProtocol;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.plugin.connection.comservice.i18n.OenComServiceConnI18n;

@TypeDisplay(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.protocol.comservice.display")
@TypeDescription(i18nClass = OenComServiceConnI18n.class, i18nKey = "oen.protocol.comservice.description")
@TypeHidden(false)
public class ComServiceProtocol extends NullProtocol implements MutableApplicationProtocolLayer, MutableCharsetProtocol
{
   public ComServiceProtocol()
   {
   }

   public ComServiceProtocol(String applicationProtocolName, String[] applicationProtocolVersion, String charset)
   {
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

   @Override
   public String toString()
   {
      return "ComServiceProtocol [" + getBaseToString() + "]";
   }

}
