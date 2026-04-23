package rdb.encoding;

import rdb.RdbInput;

public class LengthDecoder {
    private final RdbInput input;

    public LengthDecoder(RdbInput input) {
        this.input = input;
    }

    public LengthResult readLength() throws Exception {
        int firstByte = input.readUnsignedByte();
        int type = (firstByte & 0xC0) >> 6;

        if (type == 0) {
            return new LengthResult(firstByte & 0x3F, false);
        }

        if (type == 1) {
            int secondByte = input.readUnsignedByte();
            long length = ((firstByte & 0x3F) << 8) | secondByte;
            return new LengthResult(length, false);
        }

        if (type == 2) {
            int encType = firstByte & 0x3F;

            if (encType == 0) {
                return new LengthResult(input.readUInt32BE(), false);
            } else if (encType == 1) {
                return new LengthResult(input.readUInt64BE(), false);
            } else {
                throw new IllegalStateException("Unsupported length encoding: " + encType);
            }
        }

        return new LengthResult(firstByte & 0x3F, true);
    }
}
