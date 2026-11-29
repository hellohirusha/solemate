package com.hirusha.solemate.utils;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Gyroscope sensor for tilt-based interactions:
 * - Tilt device left/right to scroll through product image carousel
 * - Tilt detection for parallax effect on product cards
 */
public class GyroscopeSensorManager implements SensorEventListener {

    public interface OnTiltListener {
        void onTiltLeft();
        void onTiltRight();
        void onTiltValues(float x, float y, float z);
    }

    private final SensorManager sensorManager;
    private final Sensor gyroscope;
    private OnTiltListener listener;

    private static final float TILT_THRESHOLD = 1.5f; // rad/s
    private static final long TILT_COOLDOWN_MS = 800;
    private long lastTiltTime = 0;

    public GyroscopeSensorManager(Context context) {
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        gyroscope = sensorManager != null
                ? sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
                : null;
    }

    public void setOnTiltListener(OnTiltListener listener) {
        this.listener = listener;
    }

    public boolean isAvailable() {
        return gyroscope != null;
    }

    public void start() {
        if (sensorManager != null && gyroscope != null) {
            sensorManager.registerListener(this, gyroscope,
                    SensorManager.SENSOR_DELAY_GAME);
        }
    }

    public void stop() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_GYROSCOPE) return;

        float x = event.values[0]; // pitch
        float y = event.values[1]; // roll
        float z = event.values[2]; // yaw

        if (listener != null) {
            listener.onTiltValues(x, y, z);
        }

        long now = System.currentTimeMillis();
        if (now - lastTiltTime < TILT_COOLDOWN_MS) return;

        // Y-axis rotation → left/right tilt
        if (Math.abs(y) > TILT_THRESHOLD) {
            lastTiltTime = now;
            if (listener != null) {
                if (y > 0) {
                    listener.onTiltRight();
                } else {
                    listener.onTiltLeft();
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
