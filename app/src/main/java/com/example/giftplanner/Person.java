package com.example.giftplanner;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "people")
public class Person {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String birthday;
    public String relationship;
}
