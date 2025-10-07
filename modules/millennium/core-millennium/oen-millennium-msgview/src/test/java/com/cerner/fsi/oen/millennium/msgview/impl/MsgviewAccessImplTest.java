package com.cerner.fsi.oen.millennium.msgview.impl;

import com.cerner.fsi.oen.common.util.TimeZoneRetriever;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewAccess;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;
import com.cerner.fsi.oen.millennium.common.MillenniumInfo;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.TimeZone;

public class MsgviewAccessImplTest {
    private MillenniumInfo info = Mockito.mock(MillenniumInfo.class);

    @Test
    public void testLoad() {
        MsgviewAccessImpl access = new MsgviewAccessImpl(info);
        access.setCerLog("./src/test/resources/");
        List<MsgviewRecord> records = access.listAllForLogName("cmb_0250");

        Assert.assertEquals(1000, records.size());
        Assert.assertEquals(191, records.get(0).getNumber());
        Assert.assertEquals("SetIsNotPrimitive: \"AutodwkNumericValid\" is not a primitive node, \n" +
                " Code display :\"AutodwkNumericValid1\"", records.get(0).getData());
        Assert.assertEquals(1190, records.get(999).getNumber());
        Assert.assertEquals("SetIsNotPrimitive: \"AUTODWKNUMERICVALID\" is not a primitive node, \n" +
                " Code display :\"AutodwkNumericValid\"", records.get(999).getData());
    }

    @Test
    public void testSetMax() {
        MsgviewAccessImpl access = new MsgviewAccessImpl(info);
        access.setMaxRecords(200);
        access.setCerLog("./src/test/resources/");
        List<MsgviewRecord> records = access.listAllForLogName("cmb_0250");

        Assert.assertEquals(200, records.size());
        Assert.assertEquals(991, records.get(0).getNumber());
        Assert.assertEquals("SetIsNotPrimitive: \"BLADDER SCAN\" is not a primitive node, \n" +
                " Code display :\"Bladder Scan\"", records.get(0).getData());
        Assert.assertEquals(1190, records.get(199).getNumber());
        Assert.assertEquals("SetIsNotPrimitive: \"AUTODWKNUMERICVALID\" is not a primitive node, \n" +
                " Code display :\"AutodwkNumericValid\"", records.get(199).getData());
    }

}
