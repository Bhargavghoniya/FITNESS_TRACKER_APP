package com.example.fitness_tracker;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.fitness_tracker.database.FitnessRepository;
import com.example.fitness_tracker.models.FitnessData;
import com.example.fitness_tracker.services.StepCounterService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private static final int PERMISSION_REQUEST_CODE = 100;

    // UI Components
    private TextView tvSteps, tvDistance, tvCalories, tvGoalProgress, tvDate;
    private ProgressBar progressBar;
    private MaterialButton btnStart, btnStop;
    private FloatingActionButton fabStatistics;
    private CardView cardSteps, cardDistance, cardCalories;

    // Sensor and Service
    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private boolean isTracking = false;

    // Data
    private int totalSteps = 0;
    private int dailyGoal = 10000;
    private SharedPreferences sharedPreferences;
    private FitnessRepository repository;

    private BroadcastReceiver stepUpdateReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupSensor();
        checkPermissions();

        repository = new FitnessRepository(getApplication());
        sharedPreferences = getSharedPreferences("FitnessTrackerPrefs", MODE_PRIVATE);

        loadDailyGoal();
        loadTodayData();
        updateDate();

        setupClickListeners();
    }

    private void initializeViews() {
        tvSteps = findViewById(R.id.tv_steps);
        tvDistance = findViewById(R.id.tv_distance);
        tvCalories = findViewById(R.id.tv_calories);
        tvGoalProgress = findViewById(R.id.tv_goal_progress);
        tvDate = findViewById(R.id.tv_date);

        progressBar = findViewById(R.id.progress_bar);

        btnStart = findViewById(R.id.btn_start);
        btnStop = findViewById(R.id.btn_stop);
        fabStatistics = findViewById(R.id.fab_statistics);

        cardSteps = findViewById(R.id.card_steps);
        cardDistance = findViewById(R.id.card_distance);
        cardCalories = findViewById(R.id.card_calories);
    }

    private void setupSensor() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        if (stepCounterSensor == null) {
            Toast.makeText(this, "Step counter sensor not available", Toast.LENGTH_LONG).show();
        }
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied. App may not function properly.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void setupClickListeners() {
        btnStart.setOnClickListener(v -> startTracking());
        btnStop.setOnClickListener(v -> stopTracking());
        fabStatistics.setOnClickListener(v -> openStatistics());

        // Animate cards on click
        cardSteps.setOnClickListener(v -> animateCard(cardSteps));
        cardDistance.setOnClickListener(v -> animateCard(cardDistance));
        cardCalories.setOnClickListener(v -> animateCard(cardCalories));
    }

    private void animateCard(CardView card) {
        card.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction(() -> card.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start())
                .start();
    }

    private void startTracking() {
        if (!isTracking) {
            isTracking = true;

            // Start service
            Intent serviceIntent = new Intent(this, StepCounterService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }

            // Register sensor listener
            if (stepCounterSensor != null) {
                sensorManager.registerListener(this, stepCounterSensor,
                        SensorManager.SENSOR_DELAY_NORMAL);
            }

            btnStart.setVisibility(View.GONE);
            btnStop.setVisibility(View.VISIBLE);

            Toast.makeText(this, "Tracking started", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopTracking() {
        if (isTracking) {
            isTracking = false;

            // Stop service
            Intent serviceIntent = new Intent(this, StepCounterService.class);
            stopService(serviceIntent);

            // Unregister sensor listener
            sensorManager.unregisterListener(this);

            btnStart.setVisibility(View.VISIBLE);
            btnStop.setVisibility(View.GONE);

            Toast.makeText(this, "Tracking stopped", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            totalSteps = (int) event.values[0];
            updateUI();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed
    }

    private void updateUI() {
        // Calculate values
        double distance = calculateDistance(totalSteps);
        double calories = calculateCalories(totalSteps);
        int progress = (int) ((totalSteps / (float) dailyGoal) * 100);

        // Update UI
        tvSteps.setText(String.valueOf(totalSteps));
        tvDistance.setText(String.format(Locale.getDefault(), "%.2f km", distance));
        tvCalories.setText(String.format(Locale.getDefault(), "%.0f kcal", calories));
        tvGoalProgress.setText(String.format(Locale.getDefault(), "%d%%", Math.min(progress, 100)));
        progressBar.setProgress(Math.min(progress, 100));

        // Save data
        saveTodayData(totalSteps, distance, calories);
    }

    private double calculateDistance(int steps) {
        return (steps * 0.762) / 1000.0;
    }

    private double calculateCalories(int steps) {
        return steps * 0.04;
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
    }

    private void loadTodayData() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        repository.getDataByDate(today, data -> {
            if (data != null) {
                runOnUiThread(() -> {
                    totalSteps = data.getSteps();
                    updateUI();
                });
            }
        });
    }

    private void loadDailyGoal() {
        dailyGoal = sharedPreferences.getInt("daily_goal", 10000);
    }

    private void updateDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault());
        tvDate.setText(dateFormat.format(new Date()));
    }

    private void openStatistics() {
        Intent intent = new Intent(this, StatisticsActivity.class);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDailyGoal();
        if (isTracking && stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isTracking) {
            sensorManager.unregisterListener(this);
        }
    }
}
