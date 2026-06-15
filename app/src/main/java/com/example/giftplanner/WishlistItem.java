package com.example.giftplanner;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "wishlist")
public class WishlistItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String itemName;
    public double price;
    public String storeHint;
    public String priority;
    public float rating;
    public boolean obtained;
    public String addedDate;
}
