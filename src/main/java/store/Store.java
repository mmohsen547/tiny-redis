package store;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Store {
    private final Map<String, Entry> store = new HashMap<>();

    public void Load(Map<String, Entry> entries) {
        store.putAll(entries);
    }

    public void set(String key, String value) {
        store.put(key, new Entry(value, -1));
    }

    public void setex(String key, String value, int seconds) {
        long expireAtMillis = System.currentTimeMillis() + seconds * 1000L;
        store.put(key, new Entry(value, expireAtMillis));
    }

    public void setpx(String key, String value, int milliseconds) {
        long expireAtMillis = System.currentTimeMillis() + milliseconds;
        store.put(key, new Entry(value, expireAtMillis));
    }

    public String get(String key) {
        Entry entry = store.get(key);
        if (entry == null || entry.isExpired()) {
            store.remove(key);
            return null;
        }
        return entry.getValue();
    }

    public List<String> keys(String pattern) {
        String regex = pattern.replace("*", ".*");
        return store.keySet().stream()
                .filter(key -> key.matches(regex))
                .collect(Collectors.toList());
    }
}
