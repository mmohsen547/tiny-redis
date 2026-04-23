package rdb.encoding;

public class LengthResult {
    private final long value;
    private final boolean isEncoded;

    public LengthResult(long value, boolean isEncoded) {
        this.value = value;
        this.isEncoded = isEncoded;
    }

    public long getValue() {
        return value;
    }

    public boolean isEncoded() {
        return isEncoded;
    }
}
