package rdb.opcode;

import rdb.RdbInput;

public class RdbOpCoder {

    public static final int OPCODE_EXPIRETIME_MS = 0xFC;
    public static final int OPCODE_EXPIRETIME = 0xFD;
    public static final int OPCODE_SELECTDB = 0xFE;
    public static final int OPCODE_EOF = 0xFF;
    private static final int OPCODE_RESIZE_DB = 0xFB;
    private static final int OPCODE_AUX = 0xFA;

    private final RdbInput input;

    public RdbOpCoder(RdbInput input) {
        this.input = input;
    }

    public RdbToken nextToken() throws Exception {
        int opcode = input.readUnsignedByte();
        switch (opcode) {
            case OPCODE_SELECTDB:
                return RdbToken.selectDb();
            case OPCODE_EXPIRETIME_MS:
                return RdbToken.expireMs();
            case OPCODE_EXPIRETIME:
                return RdbToken.expireSec();
            case OPCODE_EOF:
                return RdbToken.eof();
            case OPCODE_RESIZE_DB:
                return RdbToken.resizeDb();
            case OPCODE_AUX:
                return RdbToken.aux();
            default:
                return RdbToken.valueType(opcode);
        }
    }

}
