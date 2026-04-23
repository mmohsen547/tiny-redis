package rdb.model;

public class ParsedContext {
    private int currentDbIndex;
    private long currentExpireAtMillis;
    public ParsedContext(int currentDbIndex) {
        this.currentDbIndex = currentDbIndex;
    }

    public int getCurrentDbIndex() {
        return currentDbIndex;
    }

    public void setCurrentDbIndex(int currentDbIndex) {
        this.currentDbIndex = currentDbIndex;
    }

    public long getCurrentExpireAtMillis() {
        return currentExpireAtMillis;
    }

    public void setCurrentExpireAtMillis(long currentExpireAtMillis) {
        this.currentExpireAtMillis = currentExpireAtMillis;
    }
}
