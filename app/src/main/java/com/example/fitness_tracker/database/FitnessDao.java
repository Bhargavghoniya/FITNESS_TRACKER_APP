package com.example.fitness_tracker.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.fitness_tracker.models.FitnessData;

import java.util.List;

@Dao
public interface FitnessDao {
    
    @Insert
    void insert(FitnessData fitnessData);
    
    @Update
    void update(FitnessData fitnessData);
    
    @Query("SELECT * FROM fitness_data WHERE date = :date LIMIT 1")
    FitnessData getDataByDate(String date);
    
    @Query("SELECT * FROM fitness_data ORDER BY timestamp DESC")
    LiveData<List<FitnessData>> getAllData();
    
    @Query("SELECT * FROM fitness_data ORDER BY timestamp DESC LIMIT 7")
    LiveData<List<FitnessData>> getLastSevenDays();
    
    @Query("SELECT SUM(steps) FROM fitness_data WHERE date = :date")
    int getTotalStepsByDate(String date);
    
    @Query("SELECT SUM(distance) FROM fitness_data WHERE date = :date")
    double getTotalDistanceByDate(String date);
    
    @Query("SELECT SUM(calories) FROM fitness_data WHERE date = :date")
    double getTotalCaloriesByDate(String date);
    
    @Query("DELETE FROM fitness_data")
    void deleteAll();
}
