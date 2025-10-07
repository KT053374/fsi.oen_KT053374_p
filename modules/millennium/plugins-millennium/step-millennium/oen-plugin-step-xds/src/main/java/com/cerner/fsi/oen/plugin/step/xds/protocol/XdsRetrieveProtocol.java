package com.cerner.fsi.oen.plugin.step.xds.protocol;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.plugin.step.xds.i18n.OenXdsStepI18n;


@TypeDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.display")
@TypeDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.description")
public class XdsRetrieveProtocol extends XdsProtocol
{

   public static final int DEFAULT_MAX_DOCUMENT_BYTES = 10000000;

   public static final boolean DEFAULT_SPLIT_ON_DEMAND = false;
   
   public static final boolean DEFAULT_SIZE_AND_HASH_VALIDATION = true;
   
   public static final boolean DEFAULT_PRE_PARSING = true;

   public static final int DEFAULT_ESTIMATED_ON_DEMAND_SIZE = 1000000;

   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.maxdocumentbytes.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.maxdocumentbytes.description")
   @PropertyRequired(false)
   protected int maxDocumentBytes = DEFAULT_MAX_DOCUMENT_BYTES;

   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.splitondemand.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.splitondemand.description")
   @PropertyRequired(false)
   protected boolean splitOnDemand = DEFAULT_SPLIT_ON_DEMAND;
   
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.sizeAndHashValidation.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.sizeAndHashValidation.description")
   @PropertyRequired(false)
   protected boolean sizeAndHashValidation = DEFAULT_SIZE_AND_HASH_VALIDATION;
   
   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.preParsing.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.preParsing.description")
   @PropertyRequired(false)
   protected boolean preParsing = DEFAULT_PRE_PARSING;

   @PropertyDisplay(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.ondemandsize.display")
   @PropertyDescription(i18nClass = OenXdsStepI18n.class, i18nKey = "oen.protocol.properties.xds.retrieve.ondemandsize.description")
   @PropertyRequired(false)
   protected int estimatedOnDemandSize = DEFAULT_ESTIMATED_ON_DEMAND_SIZE;

   public XdsRetrieveProtocol()
   {
      super();
   }

   public int getMaxDocumentBytes()
   {
      return maxDocumentBytes;
   }

   public void setMaxDocumentBytes(int maxDocumentBytes)
   {
      this.maxDocumentBytes = maxDocumentBytes;
   }

   public boolean isSplitOnDemand()
   {
      return splitOnDemand;
   }
   public void setSplitOnDemand(boolean splitOnDemand)
   {
      this.splitOnDemand = splitOnDemand;
   }
   
   public boolean isSizeAndHashValidation()
   {
      return sizeAndHashValidation;
   }

   public void setsizeAndHashValidation(boolean sizeAndHashValidation)
   {
      this.sizeAndHashValidation = sizeAndHashValidation;
   }
   
   public boolean isPreParsing()
   {
	  return preParsing;
   }

   public void setPreParsing(boolean preParsing) 
   {
	  this.preParsing = preParsing;
   }

   public int getEstimatedOnDemandSize()
   {
      return estimatedOnDemandSize;
   }

   public void setEstimatedOnDemandSize(int estimatedOnDemandSize)
   {
      this.estimatedOnDemandSize = estimatedOnDemandSize;
   }
}
