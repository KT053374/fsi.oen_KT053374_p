/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.plugin.connection.comchannel;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.common.property.DescribedType.TypeHidden;
import com.cerner.fsi.oen.model.protocol.MutableApplicationProtocolLayer;
import com.cerner.fsi.oen.model.protocol.MutableCharsetProtocol;
import com.cerner.fsi.oen.model.protocol.NullProtocol;
import com.cerner.fsi.oen.plugin.connection.comchannel.i18n.OenComChannelConnI18n;

/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
@TypeDisplay(i18nClass = OenComChannelConnI18n.class, i18nKey = "oen.protocol.properties.comchannel.display")
@TypeDescription(i18nClass = OenComChannelConnI18n.class, i18nKey = "oen.protocol.properties.comchannel.description")
@TypeHidden(false)
public class ComChannelProtocol extends NullProtocol implements MutableApplicationProtocolLayer, MutableCharsetProtocol
{
   public ComChannelProtocol()
   {
      charset = null;
   }

   public ComChannelProtocol(String applicationProtocolName, String[] applicationProtocolVersion, String charset)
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
      return "ComChannelProtocol [" + getBaseToString() + "]";
   }

}
