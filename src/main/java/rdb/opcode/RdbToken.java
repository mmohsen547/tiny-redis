package rdb.opcode;

public class RdbToken {
    private final RdbTokenType type;
    private final int valueType;

    public RdbToken(RdbTokenType type, int valueType) {
        this.type = type;
        this.valueType = valueType;
    }

    public RdbTokenType getType() {
        return type;
    }

    public int getValueType() {
        return valueType;
    }

    public static RdbToken selectDb() {
        return new RdbToken(RdbTokenType.SELECT_DB, -1);
    }

     public static RdbToken expireMs() {
        return new RdbToken(RdbTokenType.EXPIRE_TIME_MS, -1);
    }

    public static RdbToken expireSec() {
        return new RdbToken(RdbTokenType.EXPIRE_TIME_SEC, -1);
    }

    public static RdbToken eof() {
        return new RdbToken(RdbTokenType.EOF, -1);
    }

    public static RdbToken valueType(int type) {
        return new RdbToken(RdbTokenType.VALUE_TYPE, type);
    }

    public static RdbToken resizeDb() {
        return new RdbToken(RdbTokenType.RESIZE_DB, -1);
    }

    public static RdbToken aux() {
        return new RdbToken(RdbTokenType.AUX, -1);
    }
}
