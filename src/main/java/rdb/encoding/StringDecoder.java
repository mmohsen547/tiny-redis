package rdb.encoding;

import rdb.RdbInput;

public class StringDecoder {

    private static final int ENC_INT8 = 0;
    private static final int ENC_INT16 = 1;
    private static final int ENC_INT32 = 2;
    private static final int ENC_LZF = 3;

    private final RdbInput input;
    private final LengthDecoder lengthDecoder;

    public StringDecoder(RdbInput input, LengthDecoder lengthDecoder) {
        this.input = input;
        this.lengthDecoder = lengthDecoder;
    }
    
    public String readString() throws Exception {
        LengthResult lengthResult = lengthDecoder.readLength();
        if (lengthResult.isEncoded()) {
            long encType = lengthResult.getValue();
            if (encType == ENC_INT8) {
                return String.valueOf((byte) input.readUnsignedByte());
            } else if (encType == ENC_INT16) {
                return String.valueOf((short) input.readUInt16LE());
            } else if (encType == ENC_INT32) {
                return String.valueOf(input.readUInt32LE());
            } else if (encType == ENC_LZF) {
                throw new UnsupportedOperationException("LZF decompression not implemented");
            } else {
                throw new IllegalStateException("Unknown encoding type: " + encType);
            }
        } else {
            byte[] data = input.readBytes((int) lengthResult.getValue());
            return new String(data, java.nio.charset.StandardCharsets.UTF_8);
        }
    }

}
