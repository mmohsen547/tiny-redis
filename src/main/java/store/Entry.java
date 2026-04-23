package store;

public class Entry {

    private String value;
    private long expireAtMillis;
    
    public Entry(String value, long expireAtMillis) {
        this.value = value;
        this.expireAtMillis = expireAtMillis;
    }

    public String getValue() {
        return value;
    }

    public long getExpireAtMillis() {
        return expireAtMillis;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expireAtMillis && expireAtMillis != -1;
    }
}