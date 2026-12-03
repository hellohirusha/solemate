package com.hirusha.solemate.utils;

import android.app.Activity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.WindowManager;

public class ProximitySensorManager implements SensorEventListener {

    private final SensorManager sensorManager;
    private final Sensor proximitySensor;
    private final Activity activity;
    private float originalScreenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private boolean isRegistered;
    private boolean isScreenDimmed;

    public ProximitySensorManager(Activity activity) {
        this.activity = activity;
        sensorManager = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
        proximitySensor = sensorManager != null
                ? sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
                : null;
    }

    public boolean isAvailable() {
        return sensorManager != null && proximitySensor != null;
    }

    public void start() {
        if (!isAvailable() || isRegistered) return;
        originalScreenBrightness = activity.getWindow().getAttributes().screenBrightness;
        isRegistered = sensorManager.registerListener(this, proximitySensor,
                SensorManager.SENSOR_DELAY_NORMAL);
    }

    public void stop() {
        if (sensorManager != null && isRegistered) {
            sensorManager.unregisterListener(this);
            isRegistered = false;
        }
        restoreScreenBrightness();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() != Sensor.TYPE_PROXIMITY) return;
        float distance = event.values[0];
        dimScreen(distance < proximitySensor.getMaximumRange());
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void dimScreen(boolean dim) {
        if (isScreenDimmed == dim) return;
        WindowManager.LayoutParams params = activity.getWindow().getAttributes();
        params.screenBrightness = dim ? 0.08f : originalScreenBrightness;
        activity.getWindow().setAttributes(params);
        isScreenDimmed = dim;
    }

    private void restoreScreenBrightness() {
        if (!isScreenDimmed) return;
        WindowManager.LayoutParams params = activity.getWindow().getAttributes();
        params.screenBrightness = originalScreenBrightness;
        activity.getWindow().setAttributes(params);
        isScreenDimmed = false;
    }
}
