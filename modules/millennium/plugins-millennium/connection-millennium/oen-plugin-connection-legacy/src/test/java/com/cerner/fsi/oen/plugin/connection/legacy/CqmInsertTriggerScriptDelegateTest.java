package com.cerner.fsi.oen.plugin.connection.legacy;

import com.cerner.fsi.oen.plugin.connection.legacy.tdb.I_1215357;
import com.cerner.system.enterprise.data.Instance;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class CqmInsertTriggerScriptDelegateTest
{

   private static final ThreadLocal<SimpleDateFormat> dateFormat = new ThreadLocal<SimpleDateFormat>()
   {
      @Override
      protected SimpleDateFormat initialValue()
      {
         return new SimpleDateFormat("yyyyMMddHHmmss");
      }
   };

   @Test
   public void testPrepareDateFormat()
   {
      CqmInsertTriggerScriptDelegate cqmInsertTriggerScriptDelegate = new CqmInsertTriggerScriptDelegate(0L, 1L, 2L);
      Instance mockInstance = new MockInstance();
      cqmInsertTriggerScriptDelegate.prepare(mockInstance);

      String actualDateTime = dateFormat.get().format(new Date());
      assertEquals(actualDateTime, mockInstance.getString(I_1215357.Request.CREATE_DT_TM));
      assertEquals(actualDateTime, mockInstance.getString(I_1215357.Request.SCHEDULE_DT_TM));
      assertEquals(actualDateTime, mockInstance.getString(I_1215357.Request.LAST_RETRY_DT_TM));
      assertEquals(actualDateTime, mockInstance.getString(I_1215357.Request.PROCESS_START_DT_TM));
   }
}
