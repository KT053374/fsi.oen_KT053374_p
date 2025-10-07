package com.cerner.fsi.oen.common.util;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

/**
 * Builds a list of failure reasons from an Exception and its chain of causes. Creates a distinct
 * failure reason for each cause in the exception chain, with the original cause, or the cause at
 * the maximum configured depth, which ever comes first, being the last item in the failure reasons
 * list.
 * 
 * @author Jesse Wyatt
 * @author [System Integration]
 */
public class FailureReasonList
{
   public static final int DEFAULT_MAX_DEPTH = 4;

   private final List<FailureReason> failureReasons;

   public FailureReasonList(Throwable exception)
   {
      this(exception, DEFAULT_MAX_DEPTH);
   }

   public FailureReasonList(Throwable exception, int maxDepth)
   {
      failureReasons = build(exception, maxDepth);
   }

   private List<FailureReason> build(Throwable exception, int maxDepth)
   {
      List<FailureReason> failureReasons = new ArrayList<FailureReason>(maxDepth);
      List<Throwable> previous = new ArrayList<Throwable>(maxDepth);
      int curDepth = 0;

      Throwable t = exception;
      do
      {
         // Avoid cyclical causes.
         if (previous.contains(t))
         {
            break;
         }

         // Hook for custom break.
         if (clipList(t))
         {
            break;
         }

         failureReasons.add(new FailureReason(buildFailureCode(t), buildFailureText(t)));

         previous.add(t);

      } while (++curDepth < maxDepth && (t = t.getCause()) != null);

      return failureReasons;
   }

   protected boolean clipList(Throwable exception)
   {
      return false;
   }

   public List<FailureReason> getFailureReasons()
   {
      return new ArrayList<FailureReason>(failureReasons);
   }

   public int size()
   {
      return failureReasons.size();
   }

   public void append(FailureReasonList failureReasonList)
   {
      failureReasons.addAll(failureReasonList.failureReasons);
   }

   public List<String> buildReportTexts()
   {
      List<String> reportTexts = new ArrayList<String>(failureReasons.size());
      for (FailureReason fr : failureReasons)
      {
         reportTexts.add(fr.buildReportText());
      }
      return reportTexts;
   }

   protected String buildFailureCode(Throwable exception)
   {
      return exception.getClass().getName();
   }

   protected String buildFailureText(Throwable exception)
   {
      return exception.getLocalizedMessage();
   }

   @Override
   public int hashCode()
   {
      return failureReasons.hashCode();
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
      FailureReasonList other = (FailureReasonList) obj;
      return failureReasons.equals(other.failureReasons);
   }

   @Override
   public String toString()
   {
      return failureReasons.toString();
   }

   public static class FailureReason
   {
      public final String failureCode;

      public final String failureText;

      FailureReason(String failureCode, String failureText)
      {
         this.failureCode = failureCode;
         this.failureText = failureText;
      }

      public String buildReportText()
      {
         StringBuilder reportText = new StringBuilder(100);

         if (!StringUtils.isBlank(failureCode))
         {
            reportText.append(failureCode);

            if (!StringUtils.isBlank(failureText))
            {
               reportText.append(": ");
               reportText.append(failureText);
            }
         }
         else if (!StringUtils.isBlank(failureText))
         {
            reportText.append(failureText);
         }
         else
         {
            throw new IllegalStateException("failureCode and failureReason are both blank");
         }

         return reportText.toString();
      }

      @Override
      public int hashCode()
      {
         final int prime = 31;
         int result = 1;
         result = prime * result + ((failureCode == null) ? 0 : failureCode.hashCode());
         result = prime * result + ((failureText == null) ? 0 : failureText.hashCode());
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
         FailureReason other = (FailureReason) obj;
         if (failureCode == null)
         {
            if (other.failureCode != null)
               return false;
         }
         else if (!failureCode.equals(other.failureCode))
            return false;
         if (failureText == null)
         {
            if (other.failureText != null)
               return false;
         }
         else if (!failureText.equals(other.failureText))
            return false;
         return true;
      }

      @Override
      public String toString()
      {
         return buildReportText();
      }

   }
}
