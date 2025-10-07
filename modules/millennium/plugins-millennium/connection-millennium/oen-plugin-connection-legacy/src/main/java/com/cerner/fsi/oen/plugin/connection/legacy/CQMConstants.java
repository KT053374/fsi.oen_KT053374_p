
package com.cerner.fsi.oen.plugin.connection.legacy;


public interface CQMConstants
{
   /**
    * The default application context number.
    */
   public static final long CQM_UPDT_APPLCTX_DEFAULT = 1;

   /**
    * The default person_id.
    */
   public static final long CQM_UPDT_ID_DEFAULT = 1;

   /**
    * The default (assigned) task number for the process that inserted or updated the row.
    */
   public static final long CQM_UPDT_TASK_DEFAULT = 1;

   /**
    * Indicates that the row is new or has just been inserted.
    */
   public static final int CQM_INITIAL_UPDT_CNT = 0;

   /**
    * The default indicator for whether or not there are rows in the queue parameters table for the current row.
    */
   public static final short CQM_PARAM_LIST_IND_DEFAULT = 0;

   /**
    * The default debug indicator. 
    */
   public static short CQM_DEBUG_IND_DEFAULT = 0;

   /**
    * Indicates that the message was compressed using ZIP.
    */
   public static final String CQM_TRIG_MODULE_IDENTIFIER = "zip,hl7";

   /**
    * The default trigger class.
    */
   public static final String CQM_CLASS_DEFAULT = "HL7";

   /**
    * The default last retry processing text.
    */
   public static final String CQM_L_R_TRIGGER_STATUS_TEXT_DEFAULT = "";

   /**
    * The default status text associated with the processing status flag.
    */
   public static final String CQM_TRIGGER_STATUS_TEXT_DEFAULT = "";
   
   /**
    * <code>ActivityIndicators</code> represents the various CQM activity indicators.
    */
   public interface ActivityIndicators
   {
      /**
       * Indicates the row is active.
       */
      public static final short ACTIVE = 1;
      
      /**
       * Indicates the row is in active.
       */
      public static final short IN_ACTIVE = 0;
   }

   /**
    * <code>Priorities</code> represent the various CQM Priorities.
    */
   public interface Priorities
   {
      /**
       * Indicates that we don't care what the priority is.
       */
      public static final int DONT_CARE = 0;
      
      /**
       * Indicates a high priority.
       */
      public static final int HIGH = 1;

      /**
       * Indicates the default priority.
       */
      public static final int DEFAULT = 50;

      /**
       * Indicates a low priority.
       */
      public static final int LOW = 99;

      /**
       * Indicates a check for hold priority.
       */
      public static final int CHECK_FOR_HOLD = 100; 

      /**
       * Indicates a sort priority.
       */
      public static final int SORT = CHECK_FOR_HOLD;
   }

   /**
    * <code>ProcessStatuses</code> represents the CQM Process Statuses.
    */
   public interface ProcessStatuses
   {
      /**
       * Indicates the transaction is not active.
       */
      public static final short NOT_ACTIVE = 0;
      
      /**
       * Indicates the transaction has not been processed.
       */
      public static final short ACTIVE = 10;

      /**
       * Indicates the transaction is in progress.
       */
      public static final short IN_PROGRESS = 30;
      
      /**
       * Indicates the transaction is on hold.
       */
      public static final short HOLD = 50;
      
      /**
       * Indicates the transaction failed.
       */
      public static final short FAILED = 70;
      
      /**
       * Indicates the transaction has been skipped.
       */
      public static final short SKIP_BY_OEN = 75;

      /**
       * Indicates the transaction has been processed.
       */
      public static final short PROCESSED = 90;
      
      /**
       * Indicates the transaction is being replayed.
       */
      public static final short REPLAY_ACTIVE = 110;
      
      /**
       * Indicates the transaction has been replayed.
       */
      public static final short REPLAY_COMPLETED = 190;
      
      /**
       * Indicates the transaction has been suspended.
       */
      public static final short SUSPEND = 1100;
   }
   
   /**
    * <code>VerbosityFlags</code> represents the various CQM verbosity flags
    */
   public interface VerbosityFlags
   {
      /**
       * Log successes.
       */
      public static final short SUCCESS = 1;

      /**
       * Informational logging.
       */
      public static final short INFO = 2;
      
      /**
       * Log warnings.
       */
      public static final short WARNING = 3;
   }

}
