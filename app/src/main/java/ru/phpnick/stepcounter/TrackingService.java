package ru.phpnick.stepcounter;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;

public class TrackingService extends Service implements LocationListener {

    private static final float MAX_ACCURACY = 20f; // ignore fixes worse than this (m)
    private static final float MIN_MOVE = 8f;      // ignore GPS jitter below this (m)
    private static final String CHANNEL = "tracking";

    static boolean running;

    private LocationManager locationManager;
    private SharedPreferences prefs;
    private Location lastLocation;

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("distance", MODE_PRIVATE);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (running) return START_NOT_STICKY;
        startForeground(1, buildNotification());
        try {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 1000, 0, this);
            running = true;
            setStatus(locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    ? getString(R.string.waiting) : getString(R.string.turn_on));
        } catch (SecurityException | IllegalArgumentException e) {
            setStatus(getString(R.string.unavailable));
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private Notification buildNotification() {
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager.class).createNotificationChannel(
                    new NotificationChannel(CHANNEL, getString(R.string.tracking),
                            NotificationManager.IMPORTANCE_LOW));
            builder = new Notification.Builder(this, CHANNEL);
        } else {
            builder = new Notification.Builder(this);
        }
        PendingIntent open = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        return builder.setContentTitle(getString(R.string.measuring))
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentIntent(open)
                .build();
    }

    @Override
    public void onLocationChanged(Location location) {
        if (!location.hasAccuracy() || location.getAccuracy() > MAX_ACCURACY) {
            setStatus(getString(R.string.weak));
            return;
        }
        setStatus(getString(R.string.tracking));
        if (lastLocation == null) {
            lastLocation = location;
            return;
        }
        float moved = lastLocation.distanceTo(location);
        if (moved >= MIN_MOVE) {
            lastLocation = location;
            prefs.edit().putFloat("meters", prefs.getFloat("meters", 0f) + moved).apply();
        }
    }

    // These three are required on Android 10
    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
    }

    @Override
    public void onProviderEnabled(String provider) {
        setStatus(getString(R.string.waiting));
    }

    @Override
    public void onProviderDisabled(String provider) {
        setStatus(getString(R.string.turn_on));
        lastLocation = null;
    }

    private void setStatus(String status) {
        prefs.edit().putString("status", status).apply();
    }

    @Override
    public void onDestroy() {
        locationManager.removeUpdates(this);
        running = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}