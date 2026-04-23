package rdb.encoding;

import rdb.RdbInput;

public class LengthDecoder {
    private final RdbInput input;
    public LengthDecoder(RdbInput input) {
        this.input = input;
    }

    public LengthResult readLength() throws Exception {
        int firstByte = input.readUnsignedByte();
        if ((firstByte & 0xC0) == 0x00) {
            // 6-bit length
            return new LengthResult(firstByte & 0x3F, false);
        } else if ((firstByte & 0xC0) == 0x40) {
            // 14-bit length
            int secondByte = input.readUnsignedByte();
            long length = ((firstByte & 0x3F) << 8) | secondByte;
            return new LengthResult(length, false);
        } else if ((firstByte & 0xC0) == 0x80) {
            // 32-bit length
            long length = input.readUInt32LE();
            return new LengthResult(length, false);
        } else {
            // Encoded length
            long length = firstByte & 0x3F;
            return new LengthResult(length, true);
        }
    }
}
