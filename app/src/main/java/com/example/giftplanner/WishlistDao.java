package com.example.giftplanner;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface WishlistDao {

    @Query("SELECT * FROM wishlist ORDER BY CASE priority WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 ELSE 3 END, itemName ASC")
    List<WishlistItem> getAll();

    @Query("SELECT COALESCE(SUM(price), 0) FROM wishlist WHERE obtained = 0")
    double getTotalPending();

    @Insert
    void insert(WishlistItem item);

    @Update
    void update(WishlistItem item);

    @Delete
    void delete(WishlistItem item);
}