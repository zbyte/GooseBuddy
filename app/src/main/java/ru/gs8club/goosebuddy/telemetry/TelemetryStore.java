package ru.gs8club.goosebuddy.telemetry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Кольцевой буфер телеметрии. Живёт в процессе приложения и переживает
 * пересоздание фрагментов, но не перезапуск процесса.
 */
public final class TelemetryStore {
    /** Час истории при частоте 1 Гц. */
    private static final int MAX_SAMPLES = 3600;

    private static final TelemetryStore INSTANCE = new TelemetryStore();

    private final ArrayDeque<TelemetrySample> samples = new ArrayDeque<>();

    private TelemetryStore() {
    }

    public static TelemetryStore get() {
        return INSTANCE;
    }

    public synchronized void add(TelemetrySample sample) {
        samples.addLast(sample);
        while (samples.size() > MAX_SAMPLES) {
            samples.removeFirst();
        }
    }

    public synchronized TelemetrySample getLatest() {
        return samples.peekLast();
    }

    public synchronized int size() {
        return samples.size();
    }

    /**
     * Снимок истории. Возвращает копию, чтобы UI мог спокойно обходить
     * данные, пока сэмплер пишет в буфер.
     */
    public synchronized List<TelemetrySample> snapshot() {
        return new ArrayList<>(samples);
    }

    public synchronized void clear() {
        samples.clear();
    }
}
