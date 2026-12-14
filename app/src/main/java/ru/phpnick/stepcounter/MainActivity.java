package ru.phpnick.stepcounter;

import android.app.Activity;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.WindowManager;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener {

    private static final float THRESHOLD = 1.5f;  // lower = more sensitive
    private static final long MIN_STEP_MS = 300;  // shortest time between steps
    private static final long MAX_STEP_MS = 1500; // longer pause = walking stopped
    private static final int STEPS_TO_START = 6;  // steps in a row before counting
    private static final float STEP_METERS = 0.7f; // your step length

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private SharedPreferences prefs;
    private TextView stepText;
    private TextView distanceText;
    private TextView statusText;

    private int steps;
    private float average = SensorManager.GRAVITY_EARTH;
    private boolean abovePeak;
    private long lastStepTime;
    private int streak;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        stepText = findViewById(R.id.stepText);
        statusText = findViewById(R.id.statusText);
        distanceText = findViewById(R.id.distanceText);

        prefs = getSharedPreferences("steps", MODE_PRIVATE);
        steps = prefs.getInt("steps", 0);
        show();

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        findViewById(R.id.resetButton).setOnClickListener(v -> {
            steps = 0;
            save();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean listening = accelerometer != null && sensorManager.registerListener(
                this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        statusText.setText(listening ? "Start walking!" : "No accelerometer available");
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0], y = event.values[1], z = event.values[2];
        float strength = (float) Math.sqrt(x * x + y * y + z * z);
        average = 0.9f * average + 0.1f * strength;
        float change = strength - average;

        long now = SystemClock.elapsedRealtime();
        if (!abovePeak && change > THRESHOLD && now - lastStepTime > MIN_STEP_MS) {
            abovePeak = true;
            streak = (now - lastStepTime <= MAX_STEP_MS) ? streak + 1 : 1;
            lastStepTime = now;
            if (streak == STEPS_TO_START) {
                steps += STEPS_TO_START;  // add the steps we held back
                save();
            } else if (streak > STEPS_TO_START) {
                steps++;
                save();
            }
        } else if (change < 0) {
            abovePeak = false;
        }
    }

    private void show() {
        stepText.setText(String.valueOf(steps));
        float km = steps * STEP_METERS / 1000f;
        distanceText.setText(String.format(Locale.getDefault(), "%.2f km", km));
    }

    private void save() {
        show();
        prefs.edit().putInt("steps", steps).apply();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}