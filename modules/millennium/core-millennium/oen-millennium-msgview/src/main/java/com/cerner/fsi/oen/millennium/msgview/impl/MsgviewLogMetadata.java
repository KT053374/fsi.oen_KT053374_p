
package com.cerner.fsi.oen.millennium.msgview.impl;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.SystemUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;


/*
//meta-data structure - http://codesearch.cerner.com/xref/Solution_Test/WIN32/INCLUDE/Foundations%20--%20Middleware/r_ds/msgapi.h
struct _MsgInfoEx
{
   ulong  m_maxRecs;                         4 bytes
   ulong  m_nextRec;                         4 bytes
   ulong  m_lastRec;                         4 bytes
   ulong  m_reserved;                        4 bytes
   char   m_descrip [Msg_DescripLen + 1];   80 bytes
   ulong  m_wrapCnt;                         4 bytes
};
*/

public class MsgviewLogMetadata {
    private static boolean skipSystemResolving = false;

    private final long maxRecords;
    private final long nextRecord;
    private final long lastRecord;
    private final long reserved; //I know it's not used right now, but going to read it for clarity anyway...
    private final String description;
    private final long wrapCount;
    private final MsgLogFormat format;

    public MsgviewLogMetadata(byte[] record, MsgLogFormat format) {
        this.format = format;

        maxRecords = MsgLogUtils.readUnsignedNumber(record, 0, 4, format);
        nextRecord = MsgLogUtils.readUnsignedNumber(record, 4, 4, format);
        lastRecord = MsgLogUtils.readUnsignedNumber(record, 8, 4, format);
        reserved = MsgLogUtils.readUnsignedNumber(record, 12, 4, format);
        description = MsgLogUtils.readString(record, 16, 80);
        wrapCount = MsgLogUtils.readUnsignedNumber(record, 96, 4, format);
    }

    public byte[] toBytes(MsgLogFormat format) {
        byte[] record = new byte[format.getRecordLength()];

        MsgLogUtils.writeUnsignedNumber(maxRecords, record, 0, 4, format);
        MsgLogUtils.writeUnsignedNumber(nextRecord, record, 4, 4, format);
        MsgLogUtils.writeUnsignedNumber(lastRecord, record, 8, 4, format);
        MsgLogUtils.writeUnsignedNumber(reserved, record, 12, 4, format);
        MsgLogUtils.writeString(description, record, 16, 80);
        MsgLogUtils.writeUnsignedNumber(wrapCount, record, 96, 4, format);

        return record;
    }

    public MsgviewLogMetadata(File file) {
        FileInputStream stream = null;
        try {
            stream = new FileInputStream(file);
            byte[] maxRecordBytes = new byte[4];

            if (stream.read(maxRecordBytes) != 4) {
                throw new RuntimeException("failed to read max length");
            }

            this.format = inferFormat(file.length(), maxRecordBytes);
            maxRecords = MsgLogUtils.readUnsignedNumber(maxRecordBytes, 0, 4, format);


            byte[] record = new byte[format.getRecordLength() - 4];
            stream.read(record);


            //the first 4 bytes were already read above to infer the format, so byte 0 is actually byte 4 in the file
            nextRecord = MsgLogUtils.readUnsignedNumber(record, 0, 4, format);
            lastRecord = MsgLogUtils.readUnsignedNumber(record, 4, 4, format);
            reserved = MsgLogUtils.readUnsignedNumber(record, 8, 4, format);
            description = MsgLogUtils.readString(record, 12, 80);
            wrapCount = MsgLogUtils.readUnsignedNumber(record, 92, 4, format);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            IOUtils.closeQuietly(stream);
        }
    }

    public MsgviewLogMetadata(byte[] bytes) {
        if (bytes.length < 4) {
            throw new RuntimeException("failed to read max length");
        }

        byte[] maxRecordBytes = new byte[4];

        for (int i = 0; i < 4; i++) {
            maxRecordBytes[i] = bytes[i];
        }

        this.format = inferFormat(bytes.length, maxRecordBytes);
        maxRecords = MsgLogUtils.readUnsignedNumber(maxRecordBytes, 0, 4, format);

        byte[] record = new byte[format.getRecordLength() - 4];

        if (bytes.length >= format.getRecordLength()) {
            for (int i = 4; i < format.getRecordLength(); i++) {
                record[i - 4] = bytes[i];
            }
        }

        // the first 4 bytes were already read above to infer the format, so byte 0 is actually byte 4 in the array.
        nextRecord = MsgLogUtils.readUnsignedNumber(record, 0, 4, format);
        lastRecord = MsgLogUtils.readUnsignedNumber(record, 4, 4, format);
        reserved = MsgLogUtils.readUnsignedNumber(record, 8, 4, format);
        description = MsgLogUtils.readString(record, 12, 80);
        wrapCount = MsgLogUtils.readUnsignedNumber(record, 92, 4, format);
    }

    protected static MsgLogFormat inferFormat(long fileLength, byte[] maxRecordBytes) {
        if (!skipSystemResolving) {
            if (SystemUtils.IS_OS_AIX) {
                return MsgLogFormat.Aix;
            } else if (SystemUtils.IS_OS_LINUX) {
                return MsgLogFormat.Linux;
            } else if (SystemUtils.IS_OS_WINDOWS) {
                return MsgLogFormat.Windows;
            } else if (SystemUtils.IS_OS_HP_UX) {
                return MsgLogFormat.HPUX;
            }
        }

        //There is no indicator in the file that explicitly tells the format of which system it was written on.  So the best
        //I can do is read the record count from the meta data in the endian format of each format, and then see if it matches
        //the file length, which should be record count + 1 (for the meta record).  If the numbers match up, assume that's the
        //right format
        for (MsgLogFormat format : MsgLogFormat.values()) {
            if (fileLength / format.getRecordLength() - 1 == MsgLogUtils.readUnsignedNumber(maxRecordBytes, 0, 4, format)) {
                return format;
            }
        }

        throw new RuntimeException("Unknown message log format");
    }

    public long getMaxRecords() {
        return maxRecords;
    }

    public long getNextRecord() {
        return nextRecord;
    }

    public long getLastRecord() {
        return lastRecord;
    }

    public String getDescription() {
        return description;
    }

    public long getWrapCount() {
        return wrapCount;
    }

    public MsgLogFormat getFormat() {
        return this.format;
    }

    /* Only for testing
     * Note: DO NOT skip for production
     */
    protected static void setSkipSystemResolving(boolean skipSystemResolving) {
        MsgviewLogMetadata.skipSystemResolving = skipSystemResolving;
    }

}
