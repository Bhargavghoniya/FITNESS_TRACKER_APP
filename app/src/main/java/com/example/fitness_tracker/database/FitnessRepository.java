package com.example.fitness_tracker.database;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.fitness_tracker.models.FitnessData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FitnessRepository {
    
    private FitnessDao fitnessDao;
    private LiveData<List<FitnessData>> allData;
    private LiveData<List<FitnessData>> lastSevenDays;
    private ExecutorService executorService;
    
    public FitnessRepository(Application application) {
        FitnessDatabase database = FitnessDatabase.getInstance(application);
        fitnessDao = database.fitnessDao();
        allData = fitnessDao.getAllData();
        lastSevenDays = fitnessDao.getLastSevenDays();
        executorService = Executors.newSingleThreadExecutor();
    }
    
    public void insert(FitnessData fitnessData) {
        executorService.execute(() -> fitnessDao.insert(fitnessData));
    }
    
    public void update(FitnessData fitnessData) {
        executorService.execute(() -> fitnessDao.update(fitnessData));
    }
    
    public LiveData<List<FitnessData>> getAllData() {
        return allData;
    }
    
    public LiveData<List<FitnessData>> getLastSevenDays() {
        return lastSevenDays;
    }
    
    public void getDataByDate(String date, OnDataLoadedListener listener) {
        executorService.execute(() -> {
            FitnessData data = fitnessDao.getDataByDate(date);
            listener.onDataLoaded(data);
        });
    }
    
    public interface OnDataLoadedListener {
        void onDataLoaded(FitnessData data);
    }
}
