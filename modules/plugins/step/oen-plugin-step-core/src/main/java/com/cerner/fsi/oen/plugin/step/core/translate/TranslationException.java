package com.cerner.fsi.oen.plugin.step.core.translate;

import com.cerner.fsi.oen.common.property.DescribedType.TypeDescription;
import com.cerner.fsi.oen.common.property.DescribedType.TypeDisplay;
import com.cerner.fsi.oen.model.context.OenContext;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.message.FlowMessageContext;
import com.cerner.fsi.oen.plugin.step.core.i18n.OenCoreStepI18n;

/*
 * File - TranslationException.java
 * Created Feb 16, 2009
 *	***************************** MOD BLOCK *****************************
 *	MOD #	FEATURE #	DATE			 NAME		 DESCRIPTION
 *	000		    		Feb 16,2009	 JS011247 Initial Creation
 *	***************************** MOD BLOCK *****************************
 */
@TypeDisplay(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.translationexception.display")
@TypeDescription(i18nClass = OenCoreStepI18n.class, i18nKey = "oen.event.translationexception.description")
public class TranslationException extends BaseProcessLevelException
{

   private static final long serialVersionUID = -3482154774768098849L;

   private Exception exp;

   public TranslationException(OenContext oenContext)
   {
      super(oenContext);
   }

   public TranslationException(FlowMessageContext context, Exception e)
   {
      super(context);
      exp = e;
   }

   public String getExceptionMessage()
   {
      return exp.getMessage();
   }

}
