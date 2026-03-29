package com.example.advancedcalculator;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface HistoryDao {

    @Insert
    void insert(HistoryItem item);

    // Отримати всю історію, відсортовану за часом (спочатку найновіші)
    @Query("SELECT * FROM history_table ORDER BY timestamp DESC")
    List<HistoryItem> getAllHistory();

    // Очистити історію
    @Query("DELETE FROM history_table")
    void deleteAll();
}