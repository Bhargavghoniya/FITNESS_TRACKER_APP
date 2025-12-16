package com.example.fitness_tracker.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.fitness_tracker.models.FitnessData;

@Database(entities = {FitnessData.class}, version = 1, exportSchema = false)
public abstract class FitnessDatabase extends RoomDatabase {
    
    private static FitnessDatabase instance;
    
    public abstract FitnessDao fitnessDao();
    
    public static synchronized FitnessDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    FitnessDatabase.class,
                    "fitness_database"
            )
            .fallbackToDestructiveMigration()
            .build();
        }
        return instance;
    }
}
