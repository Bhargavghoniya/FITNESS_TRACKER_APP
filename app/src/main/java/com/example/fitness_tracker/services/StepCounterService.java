package com.example.fitness_tracker.services;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import com.example.fitness_tracker.MainActivity;
import com.example.fitness_tracker.R;
import com.example.fitness_tracker.database.FitnessRepository;
import com.example.fitness_tracker.models.FitnessData;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepCounterService extends Service implements SensorEventListener {

    private static final String CHANNEL_ID = "FitnessTrackerChannel";
    private static final int NOTIFICATION_ID = 1;

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private SharedPreferences sharedPreferences;
    private FitnessRepository repository;

    private int totalSteps = 0;
    private int previousSteps = 0;
    private boolean isFirstReading = true;

    @SuppressLint("ForegroundServiceType")
    @Override
    public void onCreate() {
        super.onCreate();

        repository = new FitnessRepository(getApplication());
        sharedPreferences = getSharedPreferences("FitnessTrackerPrefs", MODE_PRIVATE);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        if (stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification(0, 0.0, 0.0));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        loadPreviousSteps();
        return START_STICKY;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            int sensorSteps = (int) event.values[0];

            if (isFirstReading) {
                previousSteps = sensorSteps;
                isFirstReading = false;
            }

            totalSteps = sensorSteps - previousSteps + getTodaySteps();

            // Calculate distance and calories
            double distance = calculateDistance(totalSteps);
            double calories = calculateCalories(totalSteps);

            // Update notification
            Notification notification = createNotification(totalSteps, distance, calories);
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            notificationManager.notify(NOTIFICATION_ID, notification);

            // Save data to database
            saveTodayData(totalSteps, distance, calories);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for this implementation
    }

    private void saveTodayData(int steps, double distance, double calories) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        repository.getDataByDate(today, data -> {
            if (data == null) {
                FitnessData newData = new FitnessData(steps, distance, calories, today);
                repository.insert(newData);
            } else {
                data.setSteps(steps);
                data.setDistance(distance);
                data.setCalories(calories);
                repository.update(data);
            }
        });

        saveTodaySteps(steps);
    }

    private double calculateDistance(int steps) {
        // Average step length is approximately 0.762 meters
        return (steps * 0.762) / 1000.0; // Convert to kilometers
    }

    private double calculateCalories(int steps) {
        // Approximate: 0.04 calories per step for average person
        return steps * 0.04;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Fitness Tracker",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Tracks your steps, distance, and calories");

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private Notification createNotification(int steps, double distance, double calories) {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                notificationIntent,
                PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Fitness Tracker Active")
                .setContentText(String.format(Locale.getDefault(),
                        "Steps: %d | Distance: %.2f km | Calories: %.0f",
                        steps, distance, calories))
                .setSmallIcon(R.drawable.ic_fitness)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }

    private void loadPreviousSteps() {
        previousSteps = sharedPreferences.getInt("previous_steps", 0);
    }

    private void saveTodaySteps(int steps) {
        sharedPreferences.edit().putInt("today_steps", steps).apply();
    }

    private int getTodaySteps() {
        return sharedPreferences.getInt("today_steps", 0);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
