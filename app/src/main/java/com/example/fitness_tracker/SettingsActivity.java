package com.example.fitness_tracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    
    private EditText etDailyGoal;
    private Button btnSaveGoal;
    private SharedPreferences sharedPreferences;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        // Setup toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }
        
        sharedPreferences = getSharedPreferences("FitnessTrackerPrefs", MODE_PRIVATE);
        
        initializeViews();
        loadCurrentGoal();
        
        btnSaveGoal.setOnClickListener(v -> saveGoal());
    }
    
    private void initializeViews() {
        etDailyGoal = findViewById(R.id.et_daily_goal);
        btnSaveGoal = findViewById(R.id.btn_save_goal);
    }
    
    private void loadCurrentGoal() {
        int currentGoal = sharedPreferences.getInt("daily_goal", 10000);
        etDailyGoal.setText(String.valueOf(currentGoal));
    }
    
    private void saveGoal() {
        String goalText = etDailyGoal.getText().toString().trim();
        
        if (goalText.isEmpty()) {
            Toast.makeText(this, "Please enter a goal", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            int goal = Integer.parseInt(goalText);
            
            if (goal <= 0) {
                Toast.makeText(this, "Goal must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (goal > 100000) {
                Toast.makeText(this, "Goal seems too high. Please enter a realistic value",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            
            sharedPreferences.edit().putInt("daily_goal", goal).apply();
            Toast.makeText(this, "Goal saved successfully!", Toast.LENGTH_SHORT).show();
            
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
