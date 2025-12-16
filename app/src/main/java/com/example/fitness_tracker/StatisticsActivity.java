package com.example.fitness_tracker;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;

import com.example.fitness_tracker.database.FitnessRepository;
import com.example.fitness_tracker.models.FitnessData;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {
    
    private LineChart lineChartSteps;
    private BarChart barChartCalories;
    private TextView tvTotalSteps, tvTotalDistance, tvTotalCalories, tvAverageSteps;
    
    private FitnessRepository repository;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);
        
        // Setup toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Statistics");
        }
        
        initializeViews();
        
        repository = new FitnessRepository(getApplication());
        
        loadStatistics();
    }
    
    private void initializeViews() {
        lineChartSteps = findViewById(R.id.line_chart_steps);
        barChartCalories = findViewById(R.id.bar_chart_calories);
        
        tvTotalSteps = findViewById(R.id.tv_total_steps);
        tvTotalDistance = findViewById(R.id.tv_total_distance);
        tvTotalCalories = findViewById(R.id.tv_total_calories);
        tvAverageSteps = findViewById(R.id.tv_average_steps);
    }
    
    private void loadStatistics() {
        repository.getLastSevenDays().observe(this, new Observer<List<FitnessData>>() {
            @Override
            public void onChanged(List<FitnessData> fitnessDataList) {
                if (fitnessDataList != null && !fitnessDataList.isEmpty()) {
                    updateStatistics(fitnessDataList);
                    setupLineChart(fitnessDataList);
                    setupBarChart(fitnessDataList);
                }
            }
        });
    }
    
    private void updateStatistics(List<FitnessData> dataList) {
        int totalSteps = 0;
        double totalDistance = 0;
        double totalCalories = 0;
        
        for (FitnessData data : dataList) {
            totalSteps += data.getSteps();
            totalDistance += data.getDistance();
            totalCalories += data.getCalories();
        }
        
        int averageSteps = dataList.size() > 0 ? totalSteps / dataList.size() : 0;
        
        tvTotalSteps.setText(String.valueOf(totalSteps));
        tvTotalDistance.setText(String.format(Locale.getDefault(), "%.2f km", totalDistance));
        tvTotalCalories.setText(String.format(Locale.getDefault(), "%.0f kcal", totalCalories));
        tvAverageSteps.setText(String.valueOf(averageSteps));
    }
    
    private void setupLineChart(List<FitnessData> dataList) {
        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        
        // Reverse the list to show oldest to newest
        for (int i = dataList.size() - 1; i >= 0; i--) {
            FitnessData data = dataList.get(i);
            entries.add(new Entry(dataList.size() - 1 - i, data.getSteps()));
            
            // Format date label
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd", Locale.getDefault());
                Date date = inputFormat.parse(data.getDate());
                labels.add(outputFormat.format(date));
            } catch (Exception e) {
                labels.add(data.getDate());
            }
        }
        
        LineDataSet dataSet = new LineDataSet(entries, "Daily Steps");
        dataSet.setColor(Color.parseColor("#FF6B35"));
        dataSet.setCircleColor(Color.parseColor("#FF6B35"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleRadius(5f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(10f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#FFE5D9"));
        
        LineData lineData = new LineData(dataSet);
        lineChartSteps.setData(lineData);
        
        // Customize chart
        lineChartSteps.getDescription().setEnabled(false);
        lineChartSteps.setDrawGridBackground(false);
        lineChartSteps.animateX(1000);
        
        // X-axis
        XAxis xAxis = lineChartSteps.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        
        // Y-axis
        lineChartSteps.getAxisLeft().setDrawGridLines(true);
        lineChartSteps.getAxisRight().setEnabled(false);
        
        lineChartSteps.invalidate();
    }
    
    private void setupBarChart(List<FitnessData> dataList) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        
        // Reverse the list to show oldest to newest
        for (int i = dataList.size() - 1; i >= 0; i--) {
            FitnessData data = dataList.get(i);
            entries.add(new BarEntry(dataList.size() - 1 - i, (float) data.getCalories()));
            
            // Format date label
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("MM/dd", Locale.getDefault());
                Date date = inputFormat.parse(data.getDate());
                labels.add(outputFormat.format(date));
            } catch (Exception e) {
                labels.add(data.getDate());
            }
        }
        
        BarDataSet dataSet = new BarDataSet(entries, "Calories Burned");
        dataSet.setColor(Color.parseColor("#4ECDC4"));
        dataSet.setValueTextSize(10f);
        
        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);
        barChartCalories.setData(barData);
        
        // Customize chart
        barChartCalories.getDescription().setEnabled(false);
        barChartCalories.setDrawGridBackground(false);
        barChartCalories.animateY(1000);
        
        // X-axis
        XAxis xAxis = barChartCalories.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        
        // Y-axis
        barChartCalories.getAxisLeft().setDrawGridLines(true);
        barChartCalories.getAxisRight().setEnabled(false);
        
        barChartCalories.invalidate();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
