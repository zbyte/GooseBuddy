package ru.gs8club.goosebuddy.telemetry;

import java.util.Locale;

import ru.gs8club.goosebuddy.R;

/**
 * Метрики, которые отображаются в разделе «Статистика».
 */
public enum TelemetryMetric {
    RPM(R.string.stat_metric_rpm, R.string.stat_unit_rpm, R.color.stat_accent,
            0f, 8000f, 2000f, 4),
    SPEED(R.string.stat_metric_speed, R.string.stat_unit_speed, R.color.stat_speed,
            0f, 200f, 40f, 5),
    VOLTAGE(R.string.stat_metric_voltage, R.string.stat_unit_voltage, R.color.stat_voltage,
            10f, 15f, 1f, 5),
    COOLANT(R.string.stat_metric_coolant, R.string.stat_unit_coolant, R.color.stat_coolant,
            0f, 120f, 20f, 6);

    private final int titleRes;
    private final int unitRes;
    private final int colorRes;
    private final float min;
    private final float max;
    private final float granularity;
    private final int labelCount;

    TelemetryMetric(int titleRes, int unitRes, int colorRes,
                    float min, float max, float granularity, int labelCount) {
        this.titleRes = titleRes;
        this.unitRes = unitRes;
        this.colorRes = colorRes;
        this.min = min;
        this.max = max;
        this.granularity = granularity;
        this.labelCount = labelCount;
    }

    public int getTitleRes() {
        return titleRes;
    }

    public int getUnitRes() {
        return unitRes;
    }

    public int getColorRes() {
        return colorRes;
    }

    public float getMin() {
        return min;
    }

    public float getMax() {
        return max;
    }

    public float getGranularity() {
        return granularity;
    }

    public int getLabelCount() {
        return labelCount;
    }

    public float value(TelemetrySample sample) {
        switch (this) {
            case RPM:
                return sample.getRpm();
            case SPEED:
                return sample.getSpeed();
            case VOLTAGE:
                return sample.getVoltage();
            case COOLANT:
                return sample.getCoolant();
            default:
                return 0f;
        }
    }

    public String formatValue(float value) {
        if (this == VOLTAGE) {
            return String.format(Locale.US, "%.1f", value);
        }
        return String.format(Locale.US, "%d", Math.round(value));
    }

    public String formatAxis(float value) {
        if (this == VOLTAGE) {
            return String.format(Locale.US, "%.1f", value);
        }
        return String.format(Locale.US, "%d", Math.round(value));
    }
}
