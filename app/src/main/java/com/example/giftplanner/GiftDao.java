package com.example.giftplanner;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface GiftDao {

    @Query("SELECT * FROM gifts ORDER BY eventDate ASC")
    List<Gift> getAll();

    @Query("SELECT * FROM gifts WHERE personName = :person ORDER BY eventDate DESC")
    List<Gift> getByPerson(String person);

    @Query("SELECT * FROM gifts WHERE occasion = :occ")
    List<Gift> getByOccasion(String occ);

    @Query("SELECT * FROM gifts WHERE purchased = 0")
    List<Gift> getPending();

    @Query("SELECT * FROM gifts WHERE wishlisted = 1")
    List<Gift> getWishlist();

    @Query("SELECT * FROM gifts WHERE id = :id LIMIT 1")
    Gift getById(int id);

    @Insert
    void insert(Gift gift);

    @Update
    void update(Gift gift);

    @Delete
    void delete(Gift gift);

    @Query("DELETE FROM gifts WHERE id = :id")
    void deleteById(int id);
}