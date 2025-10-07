package com.cerner.fsi.oen.model.step;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cerner.fsi.oen.common.property.DescribedPropertiesMappingRule;
import com.cerner.fsi.oen.common.util.PropertyMapper;
import com.cerner.fsi.oen.common.util.ReflectionUtils;
import com.cerner.fsi.oen.model.event.BaseMessageLevelException;
import com.cerner.fsi.oen.model.event.BaseProcessLevelException;
import com.cerner.fsi.oen.model.event.OpenEngineException;
import com.cerner.fsi.oen.stats.OenSeverityLevel;

public class ExceptionHistory
{
   private static final Logger log = LoggerFactory.getLogger(ExceptionHistory.class);

   private final LinkedHashMap<OpenEngineException, int[]> branchedExceptionsSnapshot;

   private final LinkedHashMap<OpenEngineException, int[]> exceptions = new LinkedHashMap<OpenEngineException, int[]>();

   public ExceptionHistory()
   {
      this(new LinkedHashMap<OpenEngineException, int[]>());
   }

   private ExceptionHistory(LinkedHashMap<OpenEngineException, int[]> branchedExceptionsSnapshot)
   {
      this.branchedExceptionsSnapshot = branchedExceptionsSnapshot;
   }

   public void addException(OpenEngineException exception)
   {
      final int severityLevel = exception.getSeverityLevel();

      if (severityLevel < 0 || severityLevel >= OenSeverityLevel.SEVERITY_LEVEL_MAX_SENTINAL)
      {
         throw new IllegalArgumentException("severityLevel = " + severityLevel);
      }

      final OpenEngineException exceptionCopy = copySubscriptionPropertiesIgnoreSeverity(exception);

      Map.Entry<OpenEngineException, int[]> existingTryCountsEntry = findExceptionTryCounts(exceptionCopy, exceptions);

      int[] tryCounts;

      if (existingTryCountsEntry == null)
      {
         tryCounts = new int[OenSeverityLevel.SEVERITY_LEVEL_MAX_SENTINAL];
         exceptions.put(exceptionCopy, tryCounts);
      }
      else
      {
         tryCounts = existingTryCountsEntry.getValue();
      }

      tryCounts[severityLevel] = exception.getTryCount();
   }

   public void setHighestSeverityTryCount(OpenEngineException exception)
   {
      final OpenEngineException exceptionCopy = copySubscriptionPropertiesIgnoreSeverity(exception);

      // Search the exceptions.
      int[] tryCounts = getTryCounts(exceptionCopy, exceptions);

      // If not found, try searching the branched exceptions snapshot.
      if (tryCounts == null)
      {
         tryCounts = getTryCounts(exceptionCopy, branchedExceptionsSnapshot);
      }

      if (tryCounts != null)
      {
         // Highest severity level takes precedence. Do not go lower than the passed exception's severity level.
         for (int i = OenSeverityLevel.SEVERITY_LEVEL_MAX_SENTINAL - 1; i >= exception.getSeverityLevel(); i--)
         {
            if (tryCounts[i] > 0)
            {
               int tryCount = tryCounts[i];

               // Increment the try count.
               tryCount++;

               exception.setSeverityLevel(i);
               exception.setTryCount(tryCount);

               break;
            }
         }
      }
   }

   public void removeException(OpenEngineException exception)
   {
      if (log.isTraceEnabled())
      {
         log.trace("[exception = " + exception + "]");
      }

      final int severityLevel = exception.getSeverityLevel();

      Map.Entry<OpenEngineException, int[]> existingTryCountsEntry = findExceptionTryCountsForRemoval(exception);

      if (existingTryCountsEntry == null)
      {
         return;
      }

      int[] tryCounts = existingTryCountsEntry.getValue();

      tryCounts[severityLevel] = exception.getTryCount() - 1;

      if (log.isTraceEnabled())
      {
         log.trace("[tryCounts = " + Arrays.toString(tryCounts) + "]");
      }

      // Remove the entry if try counts for all severities are zeroed.

      boolean noTryCounts = true;

      for (int i = 0; i < OenSeverityLevel.SEVERITY_LEVEL_MAX_SENTINAL; i++)
      {
         if (tryCounts[i] > 0)
         {
            noTryCounts = false;
            break;
         }
      }

      if (noTryCounts)
      {
         exceptions.remove(existingTryCountsEntry.getKey());
      }
   }

   /**
    * Checks if the {@link OpenEngineException} exception exists in the exception
    * history list.
    * 
    * @param exception The {@link OpenEngineException} exception whose presence in
    *                  this exception history list is to be tested
    * @return true if the exception history list contains a mapping for the
    *         specified exception.
    */
   public boolean hasException(OpenEngineException exception)
   {
      final OpenEngineException exceptionCopy = copySubscriptionPropertiesIgnoreSeverity(exception);

      return exceptions.containsKey(exceptionCopy);
   }

   /**
    * Clears all the instances of {@link BaseMessageLevelException} from the
    * exception history list.
    */
   public void clearMessageLevelExceptions()
   {
      for (Iterator<Entry<OpenEngineException, int[]>> it = exceptions.entrySet().iterator(); it.hasNext();)
      {
         Entry<OpenEngineException, int[]> entry = it.next();
         if (entry.getKey() instanceof BaseMessageLevelException)
         {
            it.remove();
         }
      }
   }

   /**
    * Clears all the instances of {@link BaseProcessLevelException} from the
    * exception history list.
    */
   public void clearProcessLevelExceptions()
   {
      for (Iterator<Entry<OpenEngineException, int[]>> it = exceptions.entrySet().iterator(); it.hasNext();)
      {
         Entry<OpenEngineException, int[]> entry = it.next();
         if (entry.getKey() instanceof BaseProcessLevelException)
         {
            it.remove();
         }
      }
   }

   public ExceptionHistory branch()
   {
      final LinkedHashMap<OpenEngineException, int[]> branchedExceptionsSnapshot = new LinkedHashMap<OpenEngineException, int[]>(
            this.branchedExceptionsSnapshot.size() + exceptions.size());

      // Merge this exception list with the branched list to create a new branch list.
      // Add the list to the front, so that the most recent exceptions take precedence.
      // (Do not want to merge by checking subscription properties, since wildcard properties can mean that while A would match with
      // B, C could match with either A or B.)
      branchedExceptionsSnapshot.putAll(exceptions);
      branchedExceptionsSnapshot.putAll(this.branchedExceptionsSnapshot);

      return new ExceptionHistory(branchedExceptionsSnapshot);
   }

   private Map.Entry<OpenEngineException, int[]> findExceptionTryCounts(OpenEngineException exception,
         Map<OpenEngineException, int[]> exceptions)
   {
      Map.Entry<OpenEngineException, int[]> tryCounts = null;

      for (Map.Entry<OpenEngineException, int[]> e : exceptions.entrySet())
      {
         if (e.getKey().getSubscriptionKey().equalsIgnoreUpcasting(exception.getSubscriptionKey())
               && e.getKey().compareSubscriptionProperties(exception))
         {
            tryCounts = e;
            break;
         }
      }

      if (log.isTraceEnabled())
      {
         log.trace("[exception = " + (tryCounts != null ? tryCounts.getKey().getSubscriptionKey() : null) + "], [tryCounts = "
               + (tryCounts != null ? Arrays.toString(tryCounts.getValue()) : null) + ", history = " + this + "]");
      }

      return tryCounts;
   }

   private int[] getTryCounts(OpenEngineException exception, Map<OpenEngineException, int[]> exceptions)
   {
      for (Map.Entry<OpenEngineException, int[]> e : exceptions.entrySet())
      {
         if (e.getKey().getSubscriptionKey().equals(exception.getSubscriptionKey())
               && e.getKey().compareSubscriptionProperties(exception))
         {
            return e.getValue();
         }
      }

      return null;
   }

   private Map.Entry<OpenEngineException, int[]> findExceptionTryCountsForRemoval(OpenEngineException exception)
   {
      final int severityLevel = exception.getSeverityLevel();

      if (severityLevel < 0 || severityLevel > OenSeverityLevel.SEVERITY_LEVEL_MAX_SENTINAL)
      {
         throw new IllegalArgumentException("severityLevel = " + severityLevel);
      }

      final OpenEngineException exceptionCopy = copySubscriptionPropertiesIgnoreSeverity(exception);

      Map.Entry<OpenEngineException, int[]> existingTryCountsEntry = findExceptionTryCounts(exceptionCopy, exceptions);

      if (existingTryCountsEntry == null)
      {
         // If not found in exceptions, could be in the branched history, which is fine but these can't be removed.
         if (findExceptionTryCounts(exceptionCopy, branchedExceptionsSnapshot) != null)
         {
            return null;
         }

         throw new IllegalArgumentException("exception = " + exception);
      }

      return existingTryCountsEntry;
   }

   public static class ExceptionHistoryRemovals
   {
      private final LinkedList<Removal> removals = new LinkedList<Removal>();

      private final ExceptionHistory history;

      public ExceptionHistoryRemovals(ExceptionHistory history)
      {
         this.history = history;
      }

      public void requestRemoval(OpenEngineException exception)
      {
         final Map.Entry<OpenEngineException, int[]> exceptionTryCounts = history.findExceptionTryCountsForRemoval(exception);
         if (exceptionTryCounts == null)
         {
            return;
         }

         OpenEngineException removeException = copySubscriptionPropertiesIgnoreSeverity(exception);
         removeException.setSeverityLevel(exception.getSeverityLevel());

         removals.add(0, new Removal(removeException));
      }

      public void deferNextRemoval(int deferrals)
      {
         if (removals.size() > 0)
         {
            Removal removal = removals.get(0);
            removal.deferrals += deferrals;
         }
      }

      public void commitRemovals()
      {
         for (ListIterator<Removal> removalIt = removals.listIterator(); removalIt.hasNext();)
         {
            Removal removal = removalIt.next();

            if (removal.deferrals >= 0)
            {
               history.removeException(removal.exception);
               removalIt.remove();
            }
            else
            {
               removal.deferrals--;
            }
         }
      }

      private static class Removal
      {
         final OpenEngineException exception;

         int deferrals;

         Removal(OpenEngineException exception)
         {
            this.exception = exception;
         }

         @Override
         public String toString()
         {
            return "Removal [exception=" + exception + ", deferrals=" + deferrals + "]";
         }
      }

      @Override
      public String toString()
      {
         return "ExceptionHistoryRemovals [removals=" + removals + "]";
      }

   }

   @Override
   public String toString()
   {
      return "ExceptionHistory [branchedExceptionsSnapshot=" + branchedExceptionsSnapshot + ", exceptions=" + exceptionsString()
            + "]";
   }

   private String exceptionsString()
   {
      StringBuilder exceptionsString = new StringBuilder();
      exceptionsString.append("{");
      for (Iterator<Map.Entry<OpenEngineException, int[]>> exceptionsIt = exceptions.entrySet().iterator(); exceptionsIt.hasNext();)
      {
         Map.Entry<OpenEngineException, int[]> exceptionEntry = exceptionsIt.next();
         exceptionsString.append(exceptionEntry.getKey());
         exceptionsString.append("=");
         exceptionsString.append(Arrays.toString(exceptionEntry.getValue()));
         if (exceptionsIt.hasNext())
            exceptionsString.append(",");
      }
      exceptionsString.append("}");
      return exceptionsString.toString();
   }

   private static OpenEngineException copySubscriptionPropertiesIgnoreSeverity(OpenEngineException exception)
   {
      final OpenEngineException copy = (OpenEngineException) ReflectionUtils.newInstance(exception.getClass(),
            exception.getOenContext());

      final Map<String, String> eventProperties = exception.getDescribedPropertiesStringMap();

      new PropertyMapper.To(copy, new DescribedPropertiesMappingRule(false))
      {
         @Override
         public Object forEachProperty(String propName)
         {
            return eventProperties.get(propName);
         }
      };

      // Ignore the severity level.
      copy.setSeverityLevel(OenSeverityLevel.SEVERITY_LEVEL_IGNORE);

      return copy;
   }

}
