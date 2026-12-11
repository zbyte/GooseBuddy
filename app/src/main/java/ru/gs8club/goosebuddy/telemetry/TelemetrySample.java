package ru.gs8club.goosebuddy.telemetry;

/**
 * Одно измерение телеметрии автомобиля.
 */
public final class TelemetrySample {
    private final long elapsedMs;
    private final long epochMs;
    private final float rpm;
    private final float speed;
    private final float voltage;
    private final float coolant;
    private final float ambient;

    public TelemetrySample(long elapsedMs, long epochMs,
                           float rpm, float speed, float voltage,
                           float coolant, float ambient) {
        this.elapsedMs = elapsedMs;
        this.epochMs = epochMs;
        this.rpm = rpm;
        this.speed = speed;
        this.voltage = voltage;
        this.coolant = coolant;
        this.ambient = ambient;
    }

    public long getElapsedMs() {
        return elapsedMs;
    }

    public long getEpochMs() {
        return epochMs;
    }

    public float getRpm() {
        return rpm;
    }

    public float getSpeed() {
        return speed;
    }

    public float getVoltage() {
        return voltage;
    }

    public float getCoolant() {
        return coolant;
    }

    public float getAmbient() {
        return ambient;
    }
}
