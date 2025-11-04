package metrics;

import java.util.HashMap;
import java.util.Map;

public class SimpleMetrics implements Metrics {
    private final Map<String, Long> counters = new HashMap<>();
    private final Map<String, Long> times = new HashMap<>();

    public void reset() {
        counters.clear();
        times.clear();
    }

    public void inc(String key) {
        counters.put(key, counters.getOrDefault(key, 0L) + 1);
    }

    public long get(String key) {
        return counters.getOrDefault(key, 0L);
    }

    public void setTime(String key, long nanos) {
        times.put(key, nanos);
    }

    public long time(String key) {
        return times.getOrDefault(key, 0L);
    }
}


