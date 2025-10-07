package com.cerner.fsi.oen.millennium.msgview.impl;

import com.cerner.fsi.oen.controller.millennium.service.msgview.FilterCriteria;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewAccess;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;
import com.cerner.fsi.oen.legacy.OenFetchServerDelegate;
import com.cerner.fsi.oen.legacy.OenProcInfo;
import com.cerner.fsi.oen.millennium.common.MillenniumInfo;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;

/**
 * Uses System Middleware to search MSGVIEW.
 */
public class MsgviewAccessImpl implements MsgviewAccess {

    private static String separator = System.getProperty("file.separator");
    private static final Logger log = LoggerFactory.getLogger(MsgviewAccessImpl.class);

    static {
        if (separator == null) {
            separator = "/";
        }
    }

    private static String cerLog = System.getenv("cer_log");

    private int max = DEFAULT_MAX_RECORDS;
    private MillenniumInfo millenniumInfo;
  
    public MsgviewAccessImpl(MillenniumInfo millenniumInfo) {
        this.millenniumInfo = millenniumInfo;
        log.info("cerlog = " + cerLog);
    }

    private String getDomain() {
        return millenniumInfo.getValueForKey(MillenniumInfo.MILLENNIUM_DOMAIN_NAME);
    }

    @Override
    public List<MsgviewRecord> listAllForServers(int[] scpEntryIds) {
        return listAllForServers(scpEntryIds,
                // default null object criteria with no filter values.
                new FilterCriteria.Builder().build());
    }

    @Override
    public List<MsgviewRecord> listAllForServers(int[] scpEntryIds, FilterCriteria filterCriteria) {

        if (scpEntryIds == null || scpEntryIds.length == 0) {
            return listAllForLogName("cmb_0000");
        }

        List<OenProcInfo> procInfos = getProcInfos(scpEntryIds);

        final int totalMax = filterCriteria.getMaxRecords() > 0 ? filterCriteria.getMaxRecords() : max;

        int perServerMax = totalMax / scpEntryIds.length;

        List<MsgviewRecord> records = new ArrayList<>(perServerMax * procInfos.size());
        for (OenProcInfo procInfo : procInfos) {
            if (!StringUtils.isBlank(procInfo.getCmbLogfile())) {

                List<MsgviewRecord> loaded = msgFindAll(
                        procInfo.getProcName(),
                        (short) procInfo.getScpEid(),
                        procInfo.getCmbLogfile(),
                        perServerMax,
                        filterCriteria);

                records.addAll(loaded);
            }
        }

        Collections.sort(records);
        Collections.reverse(records);
        return records;
    }

    @Override
    public List<MsgviewRecord> listAllForLogName(String logName) {
        return msgFindAll(logName, max,
                // default null object criteria with no filter values.
                new FilterCriteria.Builder().build());
    }

    @Override
    public int getMaxRecords() {
        return max;
    }

    @Override
    public void setMaxRecords(int max) {
        this.max = max;
    }

    private List<OenProcInfo> getProcInfos(int[] scpEntryIds) {
        Map<String, OenProcInfo> procInfos = OenFetchServerDelegate.getProcInfo(getDomain());
        List<OenProcInfo> prunedProcInfos = new ArrayList<>(procInfos.size());
        for (OenProcInfo procInfo : procInfos.values()) {
            if (ArrayUtils.contains(scpEntryIds, (int) procInfo.getScpEid())) {
                prunedProcInfos.add(procInfo);
            }
        }
        return prunedProcInfos;
    }

    private List<MsgviewRecord> msgFindAll(String logName, int max, FilterCriteria filterCriteria) {
        return msgFindAll(null, (short) 0, logName, max, filterCriteria);
    }

    private List<MsgviewRecord> msgFindAll(String serverName, short serverId, String logName, int max, FilterCriteria filterCriteria) {
        try {
            // Ensure 0 padding
            if (logName != null) {
                // Separate "CMB" from the server entry ID
                String[] parts = logName.split("_");
                if (parts.length == 2) {
                    String cmbServerId = parts[1];
                    try {
                        cmbServerId = String.format("%04d", Integer.valueOf(cmbServerId));
                        logName = "cmb_" + cmbServerId; // with 4-digit padding.
                    } catch (NumberFormatException nfe) {
                    }
                }
            }

            // Set server name and ID on all records before any sorting.

            List<MsgviewRecord> records = MsgLog.load(ensureTrailingSeparator(cerLog, separator) + logName + ".mlg", max, filterCriteria);

            for (MsgviewRecord record : records) {
                record.setServerName(serverName != null ? serverName : "");
                record.setServerId(serverId);
            }

            return records;
        } catch (IOException e) {
            log.error(ensureTrailingSeparator(cerLog, separator) + logName + ".mlg", e);
            return new ArrayList<>(0);
        }
    }

    private static String ensureTrailingSeparator(String path, String separator) {
        if (path.charAt(path.length() - 1) != separator.charAt(0)) {
            path += separator;
        }

        return path;
    }

    // Only for testing
    void setCerLog(String cerLog) {
        this.cerLog = cerLog;
    }

}
