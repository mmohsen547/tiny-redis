package rdb.model;

public class ParsedEntry {
    private final int dbIndex;
    private final String key;
    private final String value;
    private final long expireAtMillis;

    public ParsedEntry(int dbIndex, String key, String value, long expireAtMillis) {
        this.dbIndex = dbIndex;
        this.key = key;
        this.value = value;
        this.expireAtMillis = expireAtMillis;
    }

    public int getDbIndex() {
        return dbIndex;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public long getExpireAtMillis() {
        return expireAtMillis;
    }

}
