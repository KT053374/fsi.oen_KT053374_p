
package com.cerner.fsi.oen.millennium.msgview.impl;

import com.cerner.fsi.oen.controller.millennium.service.msgview.FilterCriteria;
import com.cerner.fsi.oen.controller.millennium.service.msgview.MsgviewRecord;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Utility for loading Msgview records.
 */
public class MsgLog {

    /**
     * Maximum physical limit of msgview file.
     */
    public static final int SENTINEL_MAX = 100000; // one hundred thousand records

    /**
     * Load a list of Msgview records from the given log file. {@link #SENTINEL_MAX} is used as the default maximum
     * number of records to load.
     * @param logFilePath path of the log file to load records from.
     * @return list of {@link MsgviewRecord}s
     * @throws IOException if there is a problem loading or parsing the log file.
     */
    public static List<MsgviewRecord> load(String logFilePath) throws IOException {
        return load(logFilePath, 0, new FilterCriteria.Builder().build());
    }

    /**
     * Load a list of Msgview records from the given log file.
     * @param logFilePath path of the log file to load records from.
     * @param max the default maximum number of records to load.
     * @return list of {@link MsgviewRecord}s
     * @throws IOException if there is a problem loading or parsing the log file.
     */
    public static List<MsgviewRecord> load(String logFilePath, int max) throws IOException {
        return load(logFilePath, max, new FilterCriteria.Builder().build());
    }

    /**
     * Load a list of Msgview records from the given log file.
     * @param logFilePath path of the log file to load records from.
     * @param filterCriteria optional {@link FilterCriteria} to use to filter out records.
     * @return list of {@link MsgviewRecord}s
     * @throws IOException if there is a problem loading or parsing the log file.
     */
    public static List<MsgviewRecord> load(String logFilePath, FilterCriteria filterCriteria) throws IOException {
        return load(logFilePath, 0, filterCriteria);
    }

    /**
     * Load a list of Msgview records from the given log file.
     * @param logFilePath path of the log file to load records from.
     * @param max the default maximum number of records to load, overriding {@link FilterCriteria#getMaxRecords()} if greater than 0.
     * @param filterCriteria optional {@link FilterCriteria} to use to filter out records.
     * @return list of {@link MsgviewRecord}s
     * @throws IOException if there is a problem loading or parsing the log file.
     */
    public static List<MsgviewRecord> load(String logFilePath, int max, FilterCriteria filterCriteria) throws IOException {

        // Use filter criteria max instead of default max if not set.
        if (max <= 0) {
            max = filterCriteria.getMaxRecords();
            if (max <= 0) {
                max = SENTINEL_MAX;
            }
        }

        if (max > SENTINEL_MAX) {
            throw new IllegalArgumentException("max [" + max + "] cannot be larger than " + SENTINEL_MAX);
        }

        try (RandomAccessFile logFile = new RandomAccessFile(logFilePath, "r")) {
            byte[] maxRecordBytes = new byte[4];

            if (logFile.read(maxRecordBytes) != 4) {
                throw new RuntimeException("failed to read max length of log file [" + logFilePath + "]. File may be corrupt.");
            }

            MsgLogFormat format = MsgviewLogMetadata.inferFormat(logFile.length(), maxRecordBytes);
            byte[] record = new byte[format.getRecordLength()];
            logFile.seek(0);
            logFile.read(record);
            MsgviewLogMetadata metadata = new MsgviewLogMetadata(record, format);
            List<MsgviewRecord> records = new ArrayList<>(SENTINEL_MAX);

            // NOTE: the SENTINEL_MAX value is used first here so that we don't stop before reading the most current records.
            // After reading up to the most current records, we prune the list to only return the parameter max.

            // File has never wrapped, so read from record 0 to the last written record (or to the SENTINEL_MAX, whichever comes first).
            if (metadata.getWrapCount() == 0) {
                readRecords(records, logFile, metadata, 0, metadata.getLastRecord() - 1, SENTINEL_MAX, filterCriteria);
            }
            else {
                // File has wrapped at least once, so read from the next record marked to be overwritten, which is the oldest record,
                // to the last written record (or to the SENTINEL_MAX, whichever comes first), then read again from the 0 record to the record
                // right before the next record (or to the SENTINEL_MAX, whichever comes first), completing the wrap.
                readRecords(records, logFile, metadata, metadata.getNextRecord(), metadata.getLastRecord() - 1, SENTINEL_MAX, filterCriteria);

                // On the wrap-around read, it is possible the SENTINEL_MAX is already reached.
                if (records.size() < SENTINEL_MAX) {
                    readRecords(records, logFile, metadata, 0, metadata.getNextRecord() - 1, SENTINEL_MAX, filterCriteria);
                }
            }

            // Prune the records so that only the most current records up to the max parameter are retained.
            records = new ArrayList<>(records.subList(Math.max(0, records.size() - max), records.size()));
            return records;
        }
    }

    private static void readRecords(List<MsgviewRecord> records, RandomAccessFile file, MsgviewLogMetadata metadata, long startRecord, long endRecord, int max, FilterCriteria filterCriteria) throws IOException {

        // Seek to the starting record position, plus 1 to seek past the metadata block.
        file.seek((startRecord + 1) * metadata.getFormat().getRecordLength());

        // Initialize record number and memory block.
        long number = startRecord;
        byte[] record = new byte[metadata.getFormat().getRecordLength()];

        // Read record blocks until EOF, the end record number, or reaching the desired max.
        while (file.read(record) != -1 && number <= endRecord && records.size() < max) {
            MsgviewRecord msgviewRecord = extractMsgviewRecord(record, metadata, number++);
            if (qualifies(msgviewRecord, filterCriteria)) {
                records.add(msgviewRecord);
            }
        }
    }

    private static MsgviewRecord extractMsgviewRecord(byte[] record, MsgviewLogMetadata metadata, long number) {
        String dateStr = pad(record[0]) + pad(record[1]) + "-" + pad(record[2]) + "-" + pad(record[3]) + " " + pad(record[4]) + ":" + pad(record[5]) + ":" + pad(record[6]) + "." + pad(record[7]);
        String user = MsgLogUtils.readString(record, 8, 32);
        String location = MsgLogUtils.readString(record, 40, 24);
        String source = MsgLogUtils.readString(record, 64, 64);
        String sourceRef = MsgLogUtils.readString(record, 128, 64);
        String event = MsgLogUtils.readString(record, 192, 32);
        MsgviewRecord.MsgLevel level = MsgviewRecord.MsgLevel.valueOf((int) MsgLogUtils.readUnsignedNumber(record, 224, 4, metadata.getFormat()));
        String data = MsgLogUtils.readString(record, 228, 256);

        Date date = parseDate(dateStr, TimeZone.getTimeZone("UTC")); // msgview logs are always UTC.
        //final byte is continuation...don't think this is used

        return new MsgviewRecord(number, date.getTime(), user, location, source, sourceRef, event, level, data);
    }

    private static String pad(byte b) {
        return StringUtils.leftPad(String.valueOf(b), 2, '0');
    }

    private static Date parseDate(String dateStr, TimeZone logTimeZone) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SS");
        format.setTimeZone(logTimeZone);
        try {
            return format.parse(dateStr);
        } catch (ParseException e) {
            throw new RuntimeException("failed to parse log record date of " + dateStr);
        }
    }

    /**
     * Returns true if the passed msgview record qualifies against all the filter criteria, meaning the record
     * should not be filtered.
     *
     * All {@link FilterCriteria} are optional, so if any criteria are null or empty, they are not considered (i.e.
     * if all criteria are missing, the record will automatically qualify).
     *
     * @param msgviewRecord record to qualify during filtering
     * @param filterCriteria criteria used to qualify the record.
     * @return true if the record qualifies and should not be filtered.
     */
    private static boolean qualifies(MsgviewRecord msgviewRecord, FilterCriteria filterCriteria) {
        return (filterCriteria.getLevels() == null || filterCriteria.getLevels().length == 0
                || ArrayUtils.contains(filterCriteria.getLevels(), msgviewRecord.getLevel()))
                && (filterCriteria.getData() == null || filterCriteria.getData().length() == 0
                || msgviewRecord.getData().contains(filterCriteria.getData()))
                && (filterCriteria.getEvent() == null || filterCriteria.getEvent().length() == 0
                || msgviewRecord.getEvent().contains(filterCriteria.getEvent()))
                && (filterCriteria.getMinDate() == null || msgviewRecord.getDate() >= filterCriteria.getMinDate().getTime())
                && (filterCriteria.getMaxDate() == null || msgviewRecord.getDate() <= filterCriteria.getMaxDate().getTime());
    }
}
