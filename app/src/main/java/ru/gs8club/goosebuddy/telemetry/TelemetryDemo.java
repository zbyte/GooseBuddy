package ru.gs8club.goosebuddy.telemetry;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.os.SystemClock;
import android.provider.Settings;

/**
 * Debug-режим для эмулятора: если в Settings.Global включён флаг
 * {@code goosebuddy_demo_telemetry}, графики получают синтетические данные.
 * В release-сборке и без флага ничего не делает.
 */
public final class TelemetryDemo {
    private static final String SETTING = "goosebuddy_demo_telemetry";
    private static final int SEED_SAMPLES = 900;
    private static final long SAMPLE_INTERVAL_MS = 1000L;

    private TelemetryDemo() {
    }

    public static void maybeGenerate(Context context) {
        if ((context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) == 0) {
            return;
        }
        if (Settings.Global.getInt(context.getContentResolver(), SETTING, 0) != 1) {
            return;
        }

        TelemetryStore store = TelemetryStore.get();
        long now = SystemClock.elapsedRealtime();

        if (store.size() == 0) {
            for (int i = SEED_SAMPLES; i >= 0; i--) {
                long elapsed = now - i * SAMPLE_INTERVAL_MS;
                store.add(createSample(elapsed, now));
            }
            return;
        }

        TelemetrySample latest = store.getLatest();
        if (latest != null && now - latest.getElapsedMs() >= SAMPLE_INTERVAL_MS) {
            store.add(createSample(now, now));
        }
    }

    private static TelemetrySample createSample(long elapsedMs, long nowElapsedMs) {
        double t = elapsedMs / 1000.0;
        float rpm = (float) (900 + 900 * (0.5 + 0.5 * Math.sin(t / 6.0))
                + 120 * Math.sin(t / 1.7));
        float speed = (float) (55 + 45 * Math.sin(t / 20.0) + 4 * Math.sin(t / 3.0));
        float voltage = (float) (13.7 + 0.35 * Math.sin(t / 11.0));
        float coolant = (float) (88 + 4 * Math.sin(t / 30.0));

        long epoch = System.currentTimeMillis() - (nowElapsedMs - elapsedMs);
        return new TelemetrySample(elapsedMs, epoch, rpm, speed, voltage, coolant, 21f);
    }
}
