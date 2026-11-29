package com.hirusha.solemate.utils;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.PowerManager;
import android.view.WindowManager;

public class ProximitySensorManager implements SensorEventListener {

    private final SensorManager sensorManager;
    private final Sensor proximitySensor;
    private final PowerManager powerManager;
    private PowerManager.WakeLock wakeLock;
    private final Activity activity;

    public ProximitySensorManager(Activity activity) {
        this.activity = activity;
        sensorManager = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
        proximitySensor = sensorManager != null
                ? sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
                : null;
        powerManager = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
    }

    public void start() {
        if (sensorManager != null && proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    public void stop() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        releaseWakeLock();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_PROXIMITY) return;
        float distance = event.values[0];
        if (distance < proximitySensor.getMaximumRange()) {
            // Near — dim screen
            dimScreen(true);
        } else {
            // Far — restore screen
            dimScreen(false);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void dimScreen(boolean dim) {
        WindowManager.LayoutParams params = activity.getWindow().getAttributes();
        params.screenBrightness = dim ? 0.0f : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        activity.getWindow().setAttributes(params);
    }

    private void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            wakeLock = null;
        }
    }
}
