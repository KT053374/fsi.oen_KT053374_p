/*
 * ***************************** MOD BLOCK **********************************************
 * FEATURE #   DATE        NAME        DESCRIPTION
 *                                     Initial creation
 * ***************************** MOD BLOCK **********************************************
 */

package com.cerner.fsi.oen.model.template;


/**
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class ComChannelTemplate extends BaseComChannelTemplate<EndpointTemplate, RouterTemplate, SubscriptionTemplate> implements
      Template
{
   @Property
   private String name;

   public ComChannelTemplate()
   {
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseComChannelTemplate#initRouterTemplate()
    */
   @Override
   protected RouterTemplate initRouterTemplate()
   {
      return new RouterTemplate();
   }

   /**
    * @return the name
    */
   public String getName()
   {
      return name;
   }

   /**
    * @param name
    *           the name to set
    */
   public void setName(String name)
   {
      this.name = name;
   }
}
