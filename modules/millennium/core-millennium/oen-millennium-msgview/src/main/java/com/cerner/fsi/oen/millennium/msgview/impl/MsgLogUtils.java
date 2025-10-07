
package com.cerner.fsi.oen.millennium.msgview.impl;

import org.apache.commons.lang3.StringUtils;

public class MsgLogUtils {
    static long readUnsignedNumber(byte[] record, int start, int bytes, MsgLogFormat format) {
        assert record.length >= start + bytes : "record with length " + record.length + " does not exceed seek bytes of " + start + bytes + ".";
        //there's probably a better way...
        String bits = "";
        for (int i = 0; i < bytes; i++) {
            bits = format.isBigEndian() ? bits + toBits(record[start + i]) : toBits(record[start + i]) + bits;
        }

        return Long.parseLong(bits, 2);
    }

    static void writeUnsignedNumber(long value, byte[] record, int start, int bytes, MsgLogFormat format) {
        assert record.length >= start + bytes : "record with length " + record.length + " does not exceed seek bytes of " + start + bytes + ".";
        //there's probably a better way
        String bits = Long.toBinaryString(value);

        bits = StringUtils.leftPad(bits, bytes * 8, '0');

        for (int i = 0; i < bytes; i++) {
            String byteBits = format.isBigEndian() ? bits.substring(8 * i, 8 * (i + 1)) : bits.substring(bits.length() - ((i + 1) * 8), bits.length() - ((i) * 8));
            record[start + i] = (byte) Integer.parseInt(byteBits, 2);
        }
    }

    static String toBits(byte b) {
        return String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0');
    }

    static String readString(byte[] record, int start, int length) {
        StringBuilder builder = new StringBuilder();

        for (int i = start; i < start + length; i++) {
            if (record[i] == 0) {
                break;
            }

            builder.append(toChar(record[i]));
        }

        return builder.toString();
    }

    static void writeString(String value, byte[] record, int start, int length) {
        if (value.length() + 1 > length) {
            throw new RuntimeException("unable to write string \"" + value + "\" of to buffer of length " + length);
        }

        for (int i = 0; i < length; i++) {
            if (i < value.length()) {
                record[start + i] = (byte) value.charAt(i);
            } else {
                record[start + i] = 0;
            }
        }
    }

    static char toChar(byte b) {
        return (char) b;
    }
}
