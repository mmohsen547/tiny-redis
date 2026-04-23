package rdb;

import java.io.EOFException;
import java.io.InputStream;

public class RdbInput {
    private final InputStream in;

    public RdbInput(InputStream in) {
        this.in = in;
    }

    public int readUnsignedByte() throws Exception {
        int value = in.read();
        if (value == -1) {
            throw new EOFException();
        }
        return value;
    }

    public byte[] readBytes(int length) throws Exception {
        byte[] buffer = new byte[length];
        int bytesRead = 0;
        while (bytesRead < length) {
            int read = in.read(buffer, bytesRead, length - bytesRead);
            if (read == -1) {
                throw new EOFException();
            }
            bytesRead += read;
        }
        return buffer;
    }

    public int readUInt16LE() throws Exception {
        byte[] bytes = readBytes(2);
        return (bytes[0] & 0xFF) | ((bytes[1] & 0xFF) << 8);
    }

    public long readUInt32LE() throws Exception {
        byte[] bytes = readBytes(4);
        return ((long) (bytes[0] & 0xFF)) |
               ((long) (bytes[1] & 0xFF) << 8) |
               ((long) (bytes[2] & 0xFF) << 16) |
               ((long) (bytes[3] & 0xFF) << 24);
    }

    public long readUInt64LE() throws Exception {
        byte[] bytes = readBytes(8);
        return ((long) (bytes[0] & 0xFF)) |
               ((long) (bytes[1] & 0xFF) << 8) |
               ((long) (bytes[2] & 0xFF) << 16) |
               ((long) (bytes[3] & 0xFF) << 24) |
               ((long) (bytes[4] & 0xFF) << 32) |
               ((long) (bytes[5] & 0xFF) << 40) |
               ((long) (bytes[6] & 0xFF) << 48) |
               ((long) (bytes[7] & 0xFF) << 56);
    }

    public long readUInt32BE() throws Exception {
        byte[] bytes = readBytes(4);
        return ((long) (bytes[3] & 0xFF)) |
               ((long) (bytes[2] & 0xFF) << 8) |
               ((long) (bytes[1] & 0xFF) << 16) |
               ((long) (bytes[0] & 0xFF) << 24);
    }

    public long readUInt64BE() throws Exception {
        byte[] bytes = readBytes(8);
        return ((long) (bytes[7] & 0xFF)) |
               ((long) (bytes[6] & 0xFF) << 8) |
               ((long) (bytes[5] & 0xFF) << 16) |
               ((long) (bytes[4] & 0xFF) << 24) |
               ((long) (bytes[3] & 0xFF) << 32) |
               ((long) (bytes[2] & 0xFF) << 40) |
               ((long) (bytes[1] & 0xFF) << 48) |
               ((long) (bytes[0] & 0xFF) << 56);
    }
}
