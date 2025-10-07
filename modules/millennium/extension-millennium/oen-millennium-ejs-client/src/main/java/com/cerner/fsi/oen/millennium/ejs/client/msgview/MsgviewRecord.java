package com.cerner.fsi.oen.millennium.ejs.client.msgview;

/**
 * meta-data structure - http://codesearch.cerner.com/xref/Solution_Test/WIN32/INCLUDE/Foundations%20--%20Middleware/r_ds/msgapi.h
 * struct _MsgRecord
 * {
 * Date      m_date;                                       8 bytes
 * char      m_user [Msg_UserLen + 1];                     32 bytes
 * char      m_location [Msg_LocationLen + 1];             24 bytes
 * char      m_source [Msg_SourceLen + 1];                 64 bytes
 * char      m_sourceRef [Msg_SourceLen + 1];              64 bytes
 * char      m_event [Msg_EventLen + 1];                   32 bytes
 * MsgLevel  m_level;                                      4 bytes
 * char      m_data [Msg_DataLen + 1];                     256 bytes
 * uchar     m_cont;                                       1 byte
 * }
 */
public class MsgviewRecord implements Comparable<MsgviewRecord> {

    public enum MsgLevel {
        ERROR(0),
        WARNING(1),
        AUDIT(2),
        INFO(3),
        DEBUG(4);

        private final int val;

        MsgLevel(int val) {
            this.val = val;
        }

        public static MsgLevel valueOf(int level) {
            for (MsgLevel l : values()) {
                if (l.val == level) {
                    return l;
                }
            }

            return null;
        }

        public int getVal() {
            return this.val;
        }
    }

    private final long date;
    private final String user;
    private final String location;
    private final String source;
    private final String sourceRef;
    private final String event;
    private final MsgLevel level;
    private final String data;
    private final String serverName;
    private final short serverId;

    private final int number;

    public MsgviewRecord(int number, long date, String user, String location, String source, String sourceRef, String event, MsgLevel level, String data, String serverName, short serverId) {
        this.number = number;
        this.date = date;
        this.user = user;
        this.location = location;
        this.source = source;
        this.sourceRef = sourceRef;
        this.event = event;
        this.level = level;
        this.data = data;
        this.serverName = serverName;
        this.serverId = serverId;
    }

    public int getNumber() {
        return this.number;
    }

    public long getDate() {
        return date;
    }

    public String getUser() {
        return user;
    }

    public String getLocation() {
        return location;
    }

    public String getSource() {
        return source;
    }

    public String getSourceRef() {
        return sourceRef;
    }

    public String getEvent() {
        return event;
    }

    public MsgLevel getLevel() {
        return level;
    }

    public String getData() {
        return data;
    }

    public String getServerName() {
        return serverName;
    }

    public short getServerId() {
        return serverId;
    }

    @Override
    public int compareTo(MsgviewRecord o) {
        return Long.compare(date, o.date);
    }

    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append(String.valueOf(number));
        builder.append(level.toString());
        builder.append(date).append(" ");
        builder.append(event);
        builder.append(data);
        builder.append(user);
        builder.append(location);
        builder.append(source);
        builder.append(sourceRef);

        return builder.toString();
    }
}
