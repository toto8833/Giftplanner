package com.example.giftplanner;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName = "gifts")
public class Gift {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String itemName;
    public String personName;
    public String category;
    public String occasion;
    public String eventDate;
    public String reminderTime;
    public float rating;
    public boolean purchased;
    public boolean wishlisted;
    public String notes;
    public double budget;
    public String storeHint;
}
