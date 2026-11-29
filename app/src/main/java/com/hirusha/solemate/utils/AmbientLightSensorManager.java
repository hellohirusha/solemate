package com.hirusha.solemate.utils;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Ambient light sensor that detects environment brightness.
 * Used to suggest dark mode or adjust UI brightness.
 * Integrates with product browsing for optimal viewing.
 */
public class AmbientLightSensorManager implements SensorEventListener {

    public interface OnLightChangeListener {
        void onLightChanged(float lux, boolean isDark);
    }

    private final SensorManager sensorManager;
    private final Sensor lightSensor;
    private OnLightChangeListener listener;

    // Below this lux → considered dark environment
    private static final float DARK_THRESHOLD = 20.0f;
    // Above this lux → considered bright
    private static final float BRIGHT_THRESHOLD = 200.0f;
    // Debounce: minimum ms between callbacks
    private static final long DEBOUNCE_MS = 2000;
    private long lastCallbackTime = 0;
    private boolean lastDarkState = false;
    private boolean stateInitialized = false;

    public AmbientLightSensorManager(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        lightSensor = sensorManager != null
                ? sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
                : null;
    }

    public void setOnLightChangeListener(OnLightChangeListener listener) {
        this.listener = listener;
    }

    public boolean isAvailable() {
        return lightSensor != null;
    }

    public void start() {
        if (sensorManager != null && lightSensor != null) {
            sensorManager.registerListener(this, lightSensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    public void stop() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_LIGHT) return;

        float lux = event.values[0];
        boolean isDark = lux < DARK_THRESHOLD;

        long now = System.currentTimeMillis();

        // Only fire callback on state transitions or first reading, with debounce
        if (!stateInitialized || (isDark != lastDarkState && now - lastCallbackTime > DEBOUNCE_MS)) {
            stateInitialized = true;
            lastDarkState = isDark;
            lastCallbackTime = now;
            if (listener != null) {
                listener.onLightChanged(lux, isDark);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
