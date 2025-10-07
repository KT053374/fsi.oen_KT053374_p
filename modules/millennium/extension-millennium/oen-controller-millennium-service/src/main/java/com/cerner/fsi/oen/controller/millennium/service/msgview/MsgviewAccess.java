package com.cerner.fsi.oen.controller.millennium.service.msgview;

import java.util.List;

/**
 * Abstraction for retrieving MSGVIEW records from Millennium.
 */
public interface MsgviewAccess {

    int DEFAULT_MAX_RECORDS = 1000;

    /**
     * @param scpEntryIds set of SCP entry IDs to list records for.
     * @return list of records from server logs for identified servers.
     */
    List<MsgviewRecord> listAllForServers(int[] scpEntryIds);

    /**
     * @param scpEntryIds set of SCP entry IDs to list records for.
     * @param filterCriteria criteria to use to qualify records so that non-qualifying records are filtered out.
     * @return list of filtered records from server logs for identified servers.
     */
    List<MsgviewRecord> listAllForServers(int[] scpEntryIds, FilterCriteria filterCriteria);

    /**
     * @param logName specific server log name to use.
     * @return list of all records from a specific server log name.
     */
    List<MsgviewRecord> listAllForLogName(String logName);

    /**
     * @return max records to search/list per requested server log. Defaults to {@link #DEFAULT_MAX_RECORDS}.
     */
    int getMaxRecords();

    /**
     * @param max set the max records to search/list per requested server log.
     */
    void setMaxRecords(int max);
}