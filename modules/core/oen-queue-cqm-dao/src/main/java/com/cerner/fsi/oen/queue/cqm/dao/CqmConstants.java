
package com.cerner.fsi.oen.queue.cqm.dao;

public abstract class CqmConstants
{
   public static final int PROCESS_STATUS_UNPROCESSED = 10;
   
   public static final int PROCESS_STATUS_PROCESSED = 90;
   
   public static final int PROCESS_STATUS_ERROR = 1100;
   
   public static final int PROCESS_STATUS_MANUAL_SKIP = 70;
   
   public static final int PROCESS_STATUS_IGNORE = 75;
   
   public static final int DEFAULT_QUE_PRIORITY = 99;
   
   public static final int DEFAULT_TR_1_PRIORITY = 50;
   
   public static final String APPLICATION_NAME = "oenjava";

}
