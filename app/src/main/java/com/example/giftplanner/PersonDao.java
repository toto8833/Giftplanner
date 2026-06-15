package com.example.giftplanner;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PersonDao {

    @Query("SELECT * FROM people ORDER BY name ASC")
    List<Person> getAll();

    @Query("SELECT name FROM people ORDER BY name ASC")
    List<String> getAllNames();

    @Insert
    void insert(Person person);

    @Update
    void update(Person person);

    @Delete
    void delete(Person person);
}