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
public class EndpointTemplate extends BaseEndpointTemplate<ConnectionAdapterTemplate, ProtocolTemplate, SubscriptionTemplate>
      implements Template
{
   @Property
   private String name;

   public EndpointTemplate()
   {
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

   /**
    * @see com.cerner.fsi.oen.model.template.BaseEndpointTemplate#initConnectionAdapterTemplate()
    */
   @Override
   protected ConnectionAdapterTemplate initConnectionAdapterTemplate()
   {
      return new ConnectionAdapterTemplate();
   }

   /**
    * @see com.cerner.fsi.oen.model.template.BaseEndpointTemplate#initProtocolTemplate()
    */
   @Override
   protected ProtocolTemplate initProtocolTemplate()
   {
      return new ProtocolTemplate();
   }
}
