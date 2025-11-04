package metrics;

public interface Metrics {
    void reset();
    void inc(String key);
    long get(String key);
    void setTime(String key, long nanos);
    long time(String key);
}


