package com.example.advancedcalculator;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "history_table")
public class HistoryItem {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String expression; // Наприклад: "2+2"
    public String result;     // Наприклад: "4"
    public long timestamp;    // Час створення (щоб сортувати від нових до старих)
}