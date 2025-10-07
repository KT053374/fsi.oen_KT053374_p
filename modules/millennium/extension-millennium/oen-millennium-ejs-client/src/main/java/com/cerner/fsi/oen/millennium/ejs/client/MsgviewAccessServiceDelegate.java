package com.cerner.fsi.oen.millennium.ejs.client;

import com.cerner.fsi.oen.millennium.ejs.client.msgview.MsgviewRecord;
import com.cerner.system.enterprise.client.Connection;
import com.cerner.system.enterprise.client.ConnectionFactory;
import com.cerner.system.enterprise.client.ServiceCall;
import com.cerner.system.enterprise.client.ServiceDelegate;
import com.cerner.system.enterprise.data.Instance;
import com.cerner.system.enterprise.data.Sequence;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

public class MsgviewAccessServiceDelegate implements ServiceDelegate {

    private static final String REQUEST_NUMBER = "1244009";

    private final int[] scpEntryIds;
    private final int maxRecords;
    private final Date minDate;
    private final Date maxDate;
    private final MsgviewRecord.MsgLevel[] levels;
    private final String data;
    private final String event;

    private MsgviewAccessServiceDelegate(int[] scpEntryIds, int maxRecords, Date minDate, Date maxDate, MsgviewRecord.MsgLevel[] levels, String data, String event) {
        super();
        this.scpEntryIds = scpEntryIds;
        this.maxRecords = maxRecords;
        this.minDate = minDate;
        this.maxDate = maxDate;
        this.levels = levels;
        this.data = data;
        this.event = event;
    }

    @SuppressWarnings("unchecked")
    public static List<MsgviewRecord> call(String domain, int[] scpEntryIds)
    {
        Connection connection = ConnectionFactory.getInstance().getConnection(domain);
        return (List<MsgviewRecord>) connection.getServiceCall(REQUEST_NUMBER, new MsgviewAccessServiceDelegate(scpEntryIds, 0, null, null, null, null, null)).call();
    }

    @SuppressWarnings("unchecked")
    public static List<MsgviewRecord> call(String domain, int[] scpEntryIds, int maxRecords, Date minDate, Date maxDate, MsgviewRecord.MsgLevel[] levels, String data, String event)
    {
        Connection connection = ConnectionFactory.getInstance().getConnection(domain);
        return (List<MsgviewRecord>) connection.getServiceCall(REQUEST_NUMBER, new MsgviewAccessServiceDelegate(scpEntryIds, maxRecords, minDate, maxDate, levels, data, event)).call();
    }

    @Override
    public void begin(ServiceCall call) {
    }

    @Override
    public void prepare(Instance req) {

        if (scpEntryIds != null && scpEntryIds.length > 0) {
            Sequence seqScp = req.getList(I_OenControl.retrieveMsgviewRecordsRequest.SCP_ENTRIES);
            for (int scpEntryId : scpEntryIds) {
                Instance instScp = seqScp.add();
                instScp.setShort(I_OenControl.retrieveMsgviewRecordsRequest.SCP_ENTRIES_.SCP_ENTRY_ID, scpEntryId);
            }
        }

        if (maxRecords > 0) {
            req.setShort(I_OenControl.retrieveMsgviewRecordsRequest.MAX_RECORDS, maxRecords);
        }
        if (minDate != null) {
            req.setDate(I_OenControl.retrieveMsgviewRecordsRequest.MIN_DATE, minDate);
        }
        if (maxDate != null) {
            req.setDate(I_OenControl.retrieveMsgviewRecordsRequest.MAX_DATE, maxDate);
        }

        if (levels != null && levels.length > 0) {
            Sequence seqLevels = req.getList(I_OenControl.retrieveMsgviewRecordsRequest.LOG_LEVELS);
            for (MsgviewRecord.MsgLevel level : levels) {
                Instance instLevel = seqLevels.add();
                instLevel.setShort(I_OenControl.retrieveMsgviewRecordsRequest.LOG_LEVELS_.LEVEL, level.getVal());
            }
        }

        if (data != null && data.trim().length() > 0) {
            req.setString(I_OenControl.retrieveMsgviewRecordsRequest.DATA, data);
        }
        if (event != null && event.trim().length() > 0) {
            req.setString(I_OenControl.retrieveMsgviewRecordsRequest.EVENT, event);
        }
    }

    @Override
    public Object translate(Instance rep) {
        Sequence seq = rep.getList(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS);
        List<MsgviewRecord> records = new ArrayList<>(seq.size());

        for (Iterator<Instance> seqIt = seq.iterator(); seqIt.hasNext(); ) {
            Instance inst = seqIt.next();
            records.add(new MsgviewRecord(
                    (int) inst.getLong(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.NUMBER),
                    inst.getDate(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.DATE).getTime(),
                    inst.getString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.USER),
                    inst.getString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.LOCATION),
                    inst.getString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SOURCE),
                    inst.getString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SOURCE_REF),
                    inst.getString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.EVENT),
                    MsgviewRecord.MsgLevel.valueOf(inst.getShort(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.LEVEL)),
                    inst.getString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.DATA),
                    inst.getString(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SERVER_NAME),
                    (short) inst.getShort(I_OenControl.retrieveMsgviewRecordsReply.MSGVIEW_RECORDS_.SCP_ENTRY_ID)
            ));
        }
        return records;
    }

    @Override
    public void error(Exception e) {
    }

    @Override
    public void end() {
    }
}
