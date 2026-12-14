package ru.phpnick.stepcounter;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity
        implements SharedPreferences.OnSharedPreferenceChangeListener {

    private static final int REQUEST_LOCATION = 1;

    private SharedPreferences prefs;
    private TextView distanceText;
    private TextView statusText;
    private Button startButton;
    private boolean tracking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        distanceText = findViewById(R.id.distanceText);
        statusText = findViewById(R.id.statusText);
        startButton = findViewById(R.id.startButton);
        prefs = getSharedPreferences("distance", MODE_PRIVATE);

        startButton.setOnClickListener(v -> {
            if (tracking) {
                stopService(new Intent(this, TrackingService.class));
                tracking = false;
                show();
            } else if (hasPermission()) {
                startTracking();
            } else {
                requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_LOCATION);
            }
        });

        findViewById(R.id.resetButton).setOnClickListener(v ->
                prefs.edit().putFloat("meters", 0f).apply());
    }

    private boolean hasPermission() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void startTracking() {
        Intent intent = new Intent(this, TrackingService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
        tracking = true;
        show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode != REQUEST_LOCATION) return;
        if (hasPermission()) {
            startTracking();
        } else {
            statusText.setText(R.string.allow_location);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        tracking = TrackingService.running;
        prefs.registerOnSharedPreferenceChangeListener(this);
        show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        prefs.unregisterOnSharedPreferenceChangeListener(this);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences p, String key) {
        show();
    }

    private void show() {
        distanceText.setText(String.format(Locale.getDefault(), getString(R.string.distance),
                prefs.getFloat("meters", 0f) / 1000f));
        statusText.setText(tracking ? prefs.getString("status", getString(R.string.starting))
                : getString(R.string.press_start));
        startButton.setText(tracking ? R.string.stop : R.string.start);
    }
}