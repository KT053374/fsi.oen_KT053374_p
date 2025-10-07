package com.cerner.fsi.oen.config.dao.data.step;

import java.io.Serializable;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.OneToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import com.cerner.fsi.oen.config.dao.data.NameableDo;
import com.cerner.fsi.oen.config.dao.data.property.PropertySetDo;

@Entity(name = "Step")
@Table(name = "si_oen_step")
@NamedQueries({ @NamedQuery(name = "findAllSteps", query = "select s from Step s where s.id > 0"),
      @NamedQuery(name = "findStepByName", query = "select s from Step s where s.name = :name") })
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class StepDo implements Serializable, NameableDo
{
   private static final long serialVersionUID = 4970277511376383348L;

   @Id
   @GeneratedValue(strategy = GenerationType.AUTO, generator = "reference_seq")
   @SequenceGenerator(name = "reference_seq", sequenceName = "reference_seq", allocationSize = 2)
   @Column(name = "si_oen_step_id")
   private Long id;

   @Column(name = "step_name")
   private String name;

   @Column(name = "description")
   private String description;

   @Column(name = "step_type")
   private String stepType;

   @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
   @Fetch(FetchMode.JOIN)
   @Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
   @JoinColumn(name = "step_property_id")
   @Cache(usage = CacheConcurrencyStrategy.READ_ONLY)
   private PropertySetDo stepProperties;

   public boolean equals(Object obj)
   {
      if (this == obj)
      {
         return true;
      }

      if (obj instanceof StepDo)
      {
         StepDo that = (StepDo) obj;

         if (this.id != null && that.id != null && !this.id.equals(that.id))
         {
            return false;
         }

         if (this.name.equals(that.name))
         {
            return true;
         }
      }

      return false;
   }

   public int hashCode()
   {
      return 17 + name.hashCode();
   }

   public Long getId()
   {
      return id;
   }

   public void setId(Long id)
   {
      this.id = id;
   }

   public String getName()
   {
      return name;
   }

   public void setName(String name)
   {
      this.name = name;
   }

   public String getDescription()
   {
      return description;
   }

   public void setDescription(String description)
   {
      this.description = description;
   }

   public String getStepType()
   {
      return stepType;
   }

   public void setStepType(String stepType)
   {
      this.stepType = stepType;
   }

   public PropertySetDo getStepProperties()
   {
      return stepProperties;
   }

   public void setStepProperties(PropertySetDo stepProperties)
   {
      this.stepProperties = stepProperties;
   }

   public String toString()
   {
      return "StepDo[id=" + id + ", name=" + name + ", description=" + description + ", stepType=" + stepType + ", stepProperties="
            + stepProperties + "]";
   }

}
