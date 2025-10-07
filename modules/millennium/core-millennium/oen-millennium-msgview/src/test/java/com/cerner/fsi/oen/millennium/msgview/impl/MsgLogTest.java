package com.cerner.fsi.oen.millennium.msgview.impl;

import com.cerner.fsi.oen.controller.millennium.service.msgview.FilterCriteria;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;
import com.cerner.fsi.oen.millennium.msgview.impl.MsgLog;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.*;


public class MsgLogTest
{
   private TimeZone logTimeZone = TimeZone.getTimeZone("UTC");

   @Before
   public void before()
   {
      MsgviewLogMetadata.setSkipSystemResolving(true);
   }

   @Test
   public void testLoad() throws IOException
   {
      // Linux
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/cmb_0250.mlg", 10);
      Assert.assertEquals(10, records.size());
   }

   @Test
   public void testLoadAllWrapped() throws IOException
   {
      // Linux
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/cmb_0250-linux_64.mlg", 100000);
      Assert.assertEquals(4096, records.size());
      Assert.assertEquals(841, records.get(0).getNumber());
      Assert.assertEquals("\"MPages Automation Data\" is not a primitive node", records.get(0).getData());
      Assert.assertEquals(840, records.get(4095).getNumber());
      Assert.assertEquals("SetIsNotPrimitive: \"MPages Automation Data\" is not a primitive node, \n" +
              " Code display :\"Aut Num 7\"", records.get(4095).getData());
   }

   @Test
   public void testLoadPartialWrapped() throws IOException
   {
      // Linux
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/cmb_0250-linux_64.mlg", 80);
      Assert.assertEquals(80, records.size());
      Assert.assertEquals(761, records.get(0).getNumber());
      Assert.assertEquals("\"Renal Function Panel\" is not a primitive node", records.get(0).getData());
      Assert.assertEquals(840, records.get(79).getNumber());
      Assert.assertEquals("SetIsNotPrimitive: \"MPages Automation Data\" is not a primitive node, \n" +
              " Code display :\"Aut Num 7\"", records.get(79).getData());
   }

   @Test
   public void testLoadPartialMoreWrapped() throws IOException
   {
      // Linux
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/cmb_0250-linux_64.mlg", 1000);
      Assert.assertEquals(1000, records.size());
      Assert.assertEquals(3937, records.get(0).getNumber());
      Assert.assertEquals("Begin {{function::GetSpecialConfig}}", records.get(0).getData());
      Assert.assertEquals(840, records.get(999).getNumber());
      Assert.assertEquals("SetIsNotPrimitive: \"MPages Automation Data\" is not a primitive node, \n" +
              " Code display :\"Aut Num 7\"", records.get(999).getData());
   }

   @Test
   public void testLoadUnix() throws IOException
   {
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/system-aix.mlg");
      Assert.assertEquals(32768, records.size());
   }

   @Test
   public void testLoadWindows() throws IOException
   {
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/system-win.mlg");
      Assert.assertEquals(1603, records.size());
   }

   @Test
   public void testLoadLinux32() throws IOException
   {
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/cmb_0250-linux_32.mlg");
      Assert.assertEquals(4096, records.size());
   }

   @Test
   public void testLoadLinux64() throws IOException
   {
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/cmb_0250-linux_64.mlg");
      Assert.assertEquals(4096, records.size());
   }

   @Test
   public void testLoadHpux() throws IOException
   {
      List<MsgviewRecord> records = MsgLog.load("./src/test/resources/system-hpux.mlg");
      Assert.assertEquals(4096, records.size());
   }

   @Test
   public void testSearchLevel() throws IOException {

      final String logFilePath = "./src/test/resources/cmb_0250-linux_64.mlg";

      List<MsgviewRecord> records = MsgLog.load(logFilePath);

      Map<MsgviewRecord.MsgLevel, Integer> counts = new HashMap<MsgviewRecord.MsgLevel, Integer>();

      for(MsgviewRecord record : records)
      {
         Integer i = counts.get(record.getLevel());
         counts.put(record.getLevel(), i == null ? Integer.valueOf(1) : Integer.valueOf(i+1));
      }

      for(MsgviewRecord.MsgLevel level : MsgviewRecord.MsgLevel.values())
      {
         int expected = counts.get(level) == null ? 0 : counts.get(level);
         List<MsgviewRecord> filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().levels(level).build());
         Assert.assertEquals(expected, filtered.size());

         for(MsgviewRecord record : filtered)
         {
            Assert.assertEquals(level, record.getLevel());
         }
      }

      //test varargs
      List<MsgviewRecord> filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().levels(MsgviewRecord.MsgLevel.values()).build());
      Assert.assertEquals(records.size(), filtered.size());
   }

   @Test
   public void testSearchData() throws IOException
   {
      final String logFilePath = "./src/test/resources/cmb_0250-linux_64.mlg";

      List<MsgviewRecord> records = MsgLog.load(logFilePath);
      Assert.assertEquals(4096, records.size());

      List<MsgviewRecord> filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().data("is not a primitive node").build());
      Assert.assertEquals(636, filtered.size());
   }

   @Test
   public void testSearchEvent() throws IOException
   {
      final String logFilePath = "./src/test/resources/cmb_0250-linux_64.mlg";

      List<MsgviewRecord> records = MsgLog.load(logFilePath);
      Assert.assertEquals(4096, records.size());

      List<MsgviewRecord> filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().event("findPrimitive").build());
      Assert.assertEquals(318, filtered.size());
   }

   @Test
   public void testSearchDate() throws IOException
   {
      final String logFilePath = "./src/test/resources/system-win.mlg";

      List<MsgviewRecord> records = MsgLog.load(logFilePath);
      Assert.assertEquals(1603, records.size());

      Date minDate = new DateTime(2017, 1, 10, 17, 02, 59, DateTimeZone.forID("UTC")).toDate();
      Date maxDate = new DateTime(2017, 1, 10, 17, 03, 11, DateTimeZone.forID("UTC")).toDate();

      List<MsgviewRecord> filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().minDate(minDate).maxDate(maxDate).build());
      Assert.assertEquals(1188, filtered.size());

      filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().maxDate(maxDate).build());
      Assert.assertEquals(1389, filtered.size());

      filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().minDate(minDate).build());
      Assert.assertEquals(1402, filtered.size());
   }

   @Test
   public void testSearchDataHpux() throws IOException
   {
      final String logFilePath = "./src/test/resources/system-hpux.mlg";

      List<MsgviewRecord> filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().data("No entry was found in the scp to java process").build());
      Assert.assertEquals(368, filtered.size());
   }

   @Test
   public void testSearchEventHpux() throws IOException
   {
       final String logFilePath = "./src/test/resources/system-hpux.mlg";

       List<MsgviewRecord> filtered = MsgLog.load(logFilePath, new FilterCriteria.Builder().event("getProcessName").build());
       Assert.assertEquals(368, filtered.size());
   }
}
