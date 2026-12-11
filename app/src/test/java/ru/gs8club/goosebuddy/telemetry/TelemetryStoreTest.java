package ru.gs8club.goosebuddy.telemetry;

import org.junit.After;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class TelemetryStoreTest {

    @After
    public void tearDown() {
        TelemetryStore.get().clear();
    }

    @Test
    public void keepsOnlyTheNewestSamples() {
        TelemetryStore store = TelemetryStore.get();
        store.clear();

        for (int i = 0; i < 3605; i++) {
            store.add(new TelemetrySample(i, i, i, 0f, 12.6f, 90f, 20f));
        }

        assertEquals(3600, store.size());
        assertNotNull(store.getLatest());
        assertEquals(3604f, store.getLatest().getRpm(), 0.001f);

        List<TelemetrySample> snapshot = store.snapshot();
        assertEquals(3600, snapshot.size());
        assertEquals(5L, snapshot.get(0).getElapsedMs());
    }

    @Test
    public void formatsMetricValues() {
        assertEquals("1234", TelemetryMetric.RPM.formatValue(1234.4f));
        assertEquals("12.6", TelemetryMetric.VOLTAGE.formatValue(12.64f));
    }
}
