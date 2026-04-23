package rdb;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import store.Entry;
import java.util.HashMap;

public final class RdbLoader {
    private final String filePath;
    private final HashMap<String, Entry> store;

    public RdbLoader(String filePath) {
        this.store = new HashMap<>();
        this.filePath = filePath;
    }

    public HashMap<String, Entry> load() throws IOException {
        try (InputStream in = new FileInputStream(filePath)) {

            load(in);
        } catch (IOException e) {
            System.err.println("Failed to load RDB file: " + e.getMessage());
            return store;
        }
        return store;
    }

    public void load(InputStream in) throws IOException {
        RdbInput rdbInput = new RdbInput(in);
        RdbParser parser = new RdbParser(rdbInput);

        try {
            parser.parse(entry -> {
                if (entry.getExpireAtMillis() > 0) {
                    long ttlSeconds = (entry.getExpireAtMillis() - System.currentTimeMillis()) / 1000;
                    store.put(entry.getKey(), entry.getValue() == null ? null
                            : new Entry(entry.getValue(), System.currentTimeMillis() + ttlSeconds * 1000));
                } else {
                    store.put(entry.getKey(), entry.getValue() == null ? null : new Entry(entry.getValue(), -1));
                }
            });
        } catch (Exception e) {
            System.err.println("Failed to load RDB file: " + e.getMessage());
        }
    }
}