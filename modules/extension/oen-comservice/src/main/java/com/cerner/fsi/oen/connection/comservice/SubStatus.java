package com.cerner.fsi.oen.connection.comservice;

/**
 * A sub status that provides additional context to the overall status of the transaction.
 * 
 * @author [System Integration]
 */
public class SubStatus
{
   /**
    * The supported Java OEN COM service sub statuses.
    * 
    * @author [System Integration]
    */
   public enum ComServiceSubStatus
   {
      /**
       * The undefined sub status, for when no sub status has been defined, or when the value cannot
       * be translated to a supported value.
       */
      UNDEFINED;
   }

   private ComServiceSubStatus comServiceSubStatus;
   private String subStatusText;

   /**
    * Default constructor
    */
   public SubStatus()
   {
      super();
      comServiceSubStatus = ComServiceSubStatus.UNDEFINED;
   }

   /**
    * The {@code ComServiceSubStatus}, that can provide additional context to the overall status of
    * the transaction.
    * 
    * @return The {@code ComServiceSubStatus}, that can provide additional context to the overall
    *         status of the transaction.
    */
   public ComServiceSubStatus getSubStatusCode()
   {
      return comServiceSubStatus;
   }

   /**
    * Set a {@code ComServiceSubStatus} that provides additional context to the overall status of
    * the transaction.
    * 
    * @param comServiceSubStatus
    *           The sub status code that provides additional context to the overall status of the
    *           transaction.
    */
   public void setSubStatusCode(ComServiceSubStatus comServiceSubStatus)
   {
      this.comServiceSubStatus = comServiceSubStatus;
   }

   /**
    * Get a message containing the sub status text, that provides additional context to the overall
    * status of the transaction.
    * 
    * @return A message containing the sub status text, that provides additional context to the
    *         overall status of the transaction.
    */
   public String getSubStatusText()
   {
      return subStatusText;
   }

   /**
    * Set a message containing the sub status text, that provides additional context to the overall
    * status of the transaction.
    * 
    * @param subStatuseText
    *           A message containing the sub status text, that provides additional context to the
    *           overall status of the transaction.
    */
   public void setSubStatuseText(String subStatuseText)
   {
      this.subStatusText = subStatuseText;
   }

   @Override
   public int hashCode()
   {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((comServiceSubStatus == null) ? 0 : comServiceSubStatus.hashCode());
      result = prime * result + ((subStatusText == null) ? 0 : subStatusText.hashCode());
      return result;
   }

   @Override
   public boolean equals(Object obj)
   {
      if (this == obj)
         return true;
      if (obj == null)
         return false;
      if (getClass() != obj.getClass())
         return false;
      SubStatus other = (SubStatus) obj;
      if (comServiceSubStatus == null)
      {
         if (other.comServiceSubStatus != null)
            return false;
      }
      else if (!comServiceSubStatus.equals(other.comServiceSubStatus))
         return false;
      if (subStatusText == null)
      {
         if (other.subStatusText != null)
            return false;
      }
      else if (!subStatusText.equals(other.subStatusText))
         return false;
      return true;
   }

   @Override
   public String toString()
   {
      return "SubStatus [comServiceSubStatus=" + comServiceSubStatus + ", subStatuseText=" + subStatusText + "]";
   }
   
}
