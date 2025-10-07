
package com.cerner.fsi.oen.millennium.msgview.impl;

public enum MsgLogFormat {
    Aix(true, 485),
    Linux(false, 488),
    Windows(false, 485),
    HPUX(true, 488);

    private final int recordLength;
    private final boolean bigEndian;

    private MsgLogFormat(boolean bigEndian, int recordLength) {
        this.bigEndian = bigEndian;
        this.recordLength = recordLength;
    }

    public boolean isBigEndian() {
        return this.bigEndian;
    }

    public int getRecordLength() {
        return this.recordLength;
    }
}
