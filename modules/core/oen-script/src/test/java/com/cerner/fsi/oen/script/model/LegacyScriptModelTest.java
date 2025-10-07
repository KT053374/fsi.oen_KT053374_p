package com.cerner.fsi.oen.script.model;

import com.cerner.fsi.oen.common.util.MockTimeZoneRetriever;
import com.cerner.fsi.oen.script.dao.data.LegacyScriptDo;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class LegacyScriptModelTest
{
   public static List<String> actualList = new ArrayList<String>();

   private final int MAX_THREADS = 5;
   private LegacyScriptModel legacyScriptModel;
   private LegacyScriptDo scriptDo;

   @Before
   public void setUp()
   {
      legacyScriptModel = new LegacyScriptModel();
      legacyScriptModel.setTimeZoneRetriever(new MockTimeZoneRetriever());
      scriptDo = (LegacyScriptDo) legacyScriptModel.createScriptDo();
   }

   @Test
   public void testCreateScriptDo()
   {
      assertEquals(scriptDo.getNotExecutable(), 0);
      assertEquals(scriptDo.getReadOnly(), 0);
      assertEquals(scriptDo.getBuildDateDisplay(), "");
      assertEquals(scriptDo.getBuildTimeDisplay(), "");
      assertEquals(scriptDo.getReferenceCount(), 1);
   }

   @Test
   public void testPrepareScriptDoForUpdate()
   {
      Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
      String expectedDate = String.format("%d/%d/%d", calendar.get(Calendar.MONTH), calendar.get(Calendar.DATE),
            calendar.get(Calendar.YEAR));
      String expectedTime = String.format("%d:%d:00", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

      legacyScriptModel.prepareScriptDoForUpdate(scriptDo);

      assertEquals(scriptDo.getUpdtDateDisplay(), expectedDate);
      assertEquals(scriptDo.getUpdtTimeDisplay(), expectedTime);
      assertEquals(scriptDo.getReferenceCount(), 2);
   }

   @Test
   public void testCalendar() throws InterruptedException
   {
      ExecutorService executor = Executors.newFixedThreadPool(MAX_THREADS);

      for (int i = 0; i < MAX_THREADS; i++)
      {
         executor.submit(() ->
         {
            LegacyScriptModel legacyScriptModel = new LegacyScriptModel();
            legacyScriptModel.setTimeZoneRetriever(new MockTimeZoneRetriever());
            LegacyScriptDo scriptDo = (LegacyScriptDo) legacyScriptModel.createScriptDo();
            actualList.add(scriptDo.getUpdtDateDisplay());
         });
      }
      executor.shutdown();
      executor.awaitTermination(1000, TimeUnit.MILLISECONDS);

      Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
      String expected = String.format("%d/%d/%d", calendar.get(Calendar.MONTH), calendar.get(Calendar.DATE),
            calendar.get(Calendar.YEAR));

      for (String actual : actualList)
      {
         assertEquals(actual, expected);
      }
   }
}
