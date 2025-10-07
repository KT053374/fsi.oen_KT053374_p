package com.cerner.fsi.oen.controller.millennium.service.msgview;

import java.util.Arrays;
import java.util.Date;

/**
 * Optional criteria used to filter {@link MsgviewRecord}s when invoking the {@link MsgviewAccess} service.
 *
 * <p>Criteria include:
 * <ol>
 *     <li>max records - maximum number of records, starting with the most current.</li>
 *     <li>min date - minimum qualifying date on which record was logged, inclusive</li>
 *     <li>max date - maximum qualifying date on which record was logged, inclusive</li>
 *     <li>levels - qualifying log levels of record</li>
 *     <li>data - qualifying string pattern to find within the record's data field</li>
 *     <li>event - qualifying event pattern to find within the record's event field</li>
 * </ol>
 */
public class FilterCriteria {

    private final int maxRecords;
    private final Date minDate;
    private final Date maxDate;
    private final MsgviewRecord.MsgLevel[] levels;
    private final String data;
    private final String event;

    private FilterCriteria(int maxRecords, Date minDate, Date maxDate, MsgviewRecord.MsgLevel[] levels, String data, String event) {
        this.maxRecords = maxRecords;
        this.minDate = minDate;
        this.maxDate = maxDate;
        this.levels = levels;
        this.data = data;
        this.event = event;
    }

    public int getMaxRecords() {
        return maxRecords;
    }

    public Date getMinDate() {
        return minDate;
    }

    public Date getMaxDate() {
        return maxDate;
    }

    public MsgviewRecord.MsgLevel[] getLevels() {
        return levels;
    }

    public String getData() {
        return data;
    }

    public String getEvent() {
        return event;
    }

    @Override
    public String toString() {
        return "FilterCriteria{" +
                "maxRecords=" + maxRecords +
                ", minDate=" + minDate +
                ", maxDate=" + maxDate +
                ", levels=" + Arrays.toString(levels) +
                ", data='" + data + '\'' +
                ", event='" + event + '\'' +
                '}';
    }

    public static final class Builder {
        private int maxRecords;
        private Date minDate;
        private Date maxDate;
        private MsgviewRecord.MsgLevel[] levels;
        private String data;
        private String event;

        public Builder maxRecords(int maxRecords) {
            this.maxRecords = maxRecords;
            return this;
        }

        public Builder minDate(Date minDate) {
            this.minDate = minDate;
            return this;
        }

        public Builder maxDate(Date maxDate) {
            this.maxDate = maxDate;
            return this;
        }

        public Builder levels(MsgviewRecord.MsgLevel... levels) {
            this.levels = levels;
            return this;
        }

        public Builder data(String data) {
            this.data = data;
            return this;
        }

        public Builder event(String event) {
            this.event = event;
            return this;
        }

        public FilterCriteria build() {
            return new FilterCriteria(maxRecords, minDate, maxDate, levels, data, event);
        }
    }
}
