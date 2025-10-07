package com.cerner.fsi.oen.plugin.connection.legacy;

import javax.security.auth.Subject;

public class LegacyComCommunicatorConfig
{
   private String domain;

   private Subject subject;

   private String contributorAlias;

   private String interfaceId;

   private String listenerAlias;

   public String getDomain()
   {
      return domain;
   }

   public void setDomain(String domain)
   {
      this.domain = domain;
   }

   public String getContributorAlias()
   {
      return contributorAlias;
   }

   public void setContributorAlias(String contributorAlias)
   {
      this.contributorAlias = contributorAlias;
   }

   public String getInterfaceId()
   {
      return interfaceId;
   }

   public void setInterfaceId(String interfaceId)
   {
      this.interfaceId = interfaceId;
   }

   public Subject getSubject()
   {
      return subject;
   }

   public void setSubject(Subject subject)
   {
      this.subject = subject;
   }

   public String getListenerAlias()
   {
      return listenerAlias;
   }

   public void setListenerAlias(String listenerAlias)
   {
      this.listenerAlias = listenerAlias;
   }

}
