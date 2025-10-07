package com.cerner.fsi.oen.model.endpoint;

import java.io.Serializable;
import java.util.Map;
import java.util.Set;

import com.cerner.fsi.oen.common.util.PropertyMapper.MappingRule;
import com.cerner.fsi.oen.model.i18n.OenModelI18n;

public abstract class BaseEndpointProperties implements Serializable, EndpointProperties
{
   private static final long serialVersionUID = 4071638795078567473L;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.ack_driven.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.ack_driven.description")
   @PropertyRequired(false)
   protected boolean acknowledgmentDriven = DEFAULT_ACKNOWLEDGMENT_DRIVEN;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.ack.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.ack.description")
   @PropertyRequired(false)
   protected String acknowledgment = DEFAULT_ACKNOWLEDGMENT;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.nack.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.nack.description")
   @PropertyRequired(false)
   protected String negativeAcknowledgment = DEFAULT_NEGATIVE_ACKNOWLEDGMENT;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.ack_timeout.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.ack_timeout.description")
   @PropertyRequired(false)
   protected long acknowledgmentTimeout = DEFAULT_ACKNOWLEDGMENT_TIMEOUT;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.audit_sends_enabled.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.audit_sends_enabled.description")
   @PropertyRequired(false)
   protected boolean auditSendsEnabled = DEFAULT_AUDIT_SENDS_ENABLED;

   @PropertyDisplay(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.audit_receives_enabled.display")
   @PropertyDescription(i18nClass = OenModelI18n.class, i18nKey = "oen.endpoint.properties.audit_receives_enabled.description")
   @PropertyRequired(false)
   protected boolean auditReceivesEnabled = DEFAULT_AUDIT_RECEIVES_ENABLED;

   public BaseEndpointProperties()
   {
   }

   public BaseEndpointProperties(boolean acknowledgmentDriven, String acknowledgment, String negativeAcknowledgment,
         long acknowledgmentTimeout, boolean auditSendsEnabled, boolean auditReceivesEnabled)
   {
      this.acknowledgmentDriven = acknowledgmentDriven;
      this.acknowledgment = acknowledgment;
      this.negativeAcknowledgment = negativeAcknowledgment;
      this.acknowledgmentTimeout = acknowledgmentTimeout;
      this.auditSendsEnabled = auditSendsEnabled;
      this.auditReceivesEnabled = auditReceivesEnabled;
   }

   @Override
   public boolean isAcknowledgmentDriven()
   {
      return acknowledgmentDriven;
   }

   @Override
   public void setAcknowledgmentDriven(boolean acknowledgmentDriven)
   {
      this.acknowledgmentDriven = acknowledgmentDriven;
   }

   @Override
   public String getAcknowledgment()
   {
      return acknowledgment;
   }

   @Override
   public void setAcknowledgment(String acknowledgment)
   {
      this.acknowledgment = acknowledgment;
   }

   @Override
   public String getNegativeAcknowledgment()
   {
      return negativeAcknowledgment;
   }

   @Override
   public void setNegativeAcknowledgment(String negativeAcknowledgment)
   {
      this.negativeAcknowledgment = negativeAcknowledgment;
   }

   @Override
   public long getAcknowledgmentTimeout()
   {
      return acknowledgmentTimeout;
   }

   @Override
   public void setAcknowledgmentTimeout(long acknowledgmentTimeout)
   {
      this.acknowledgmentTimeout = acknowledgmentTimeout;
   }

   @Override
   public boolean isAuditSendsEnabled()
   {
      return auditSendsEnabled;
   }

   @Override
   public void setAuditSendsEnabled(boolean auditSendsEnabled)
   {
      this.auditSendsEnabled = auditSendsEnabled;
   }

   @Override
   public boolean isAuditReceivesEnabled()
   {
      return auditReceivesEnabled;
   }

   @Override
   public void setAuditReceivesEnabled(boolean auditReceivesEnabled)
   {
      this.auditReceivesEnabled = auditReceivesEnabled;
   }

   @Override
   public Map<String, String> getDescribedPropertiesStringMap(MappingRule... mappingRules)
   {
      return DescribedPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public Set<String> getDirtyProperties(MappingRule... mappingRules)
   {
      return DirtyPropertiesUtils.map(this, mappingRules);
   }

   @Override
   public abstract EndpointProperties clone();

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((acknowledgment == null) ? 0 : acknowledgment.hashCode());
      result = prime * result + (int) (acknowledgmentTimeout ^ (acknowledgmentTimeout >>> 32));
      result = prime * result + (acknowledgmentDriven ? 1231 : 1237);
      result = prime * result + (auditReceivesEnabled ? 1231 : 1237);
      result = prime * result + (auditSendsEnabled ? 1231 : 1237);
      result = prime * result + ((negativeAcknowledgment == null) ? 0 : negativeAcknowledgment.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }
      if (obj == null)
      {
         return false;
      }
      if (!(obj instanceof BaseEndpointProperties))
      {
         return false;
      }
      BaseEndpointProperties other = (BaseEndpointProperties) obj;
      if (acknowledgment == null)
      {
         if (other.acknowledgment != null)
         {
            return false;
         }
      }
      else if (!acknowledgment.equals(other.acknowledgment))
      {
         return false;
      }
      if (acknowledgmentTimeout != other.acknowledgmentTimeout)
      {
         return false;
      }
      if (acknowledgmentDriven != other.acknowledgmentDriven)
      {
         return false;
      }
      if (auditReceivesEnabled != other.auditReceivesEnabled)
      {
         return false;
      }
      if (auditSendsEnabled != other.auditSendsEnabled)
      {
         return false;
      }
      if (negativeAcknowledgment == null)
      {
         if (other.negativeAcknowledgment != null)
         {
            return false;
         }
      }
      else if (!negativeAcknowledgment.equals(other.negativeAcknowledgment))
      {
         return false;
      }
      return true;
   }

   @Override
   public String toString()
   {
      return "EndpointProperties [acknowledgmentsEnabled=" + acknowledgmentDriven + ", acknowledgment=" + acknowledgment
            + ", negativeAcknowledgment=" + negativeAcknowledgment + ", acknowledgmentTimeout=" + acknowledgmentTimeout
            + ", auditSendsEnabled=" + auditSendsEnabled + ", auditReceivesEnabled=" + auditReceivesEnabled + "]";
   }

}
