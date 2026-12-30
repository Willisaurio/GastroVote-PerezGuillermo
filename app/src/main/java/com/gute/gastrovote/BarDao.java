package com.gute.gastrovote;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BarDao {

    @Query("SELECT * FROM bar")
    List<Bar> getBars();

    @Query("SELECT * FROM bar WHERE fav = 1")
    List<Bar> getFavoriteBars();

    @Query("SELECT * FROM bar WHERE id = :id")
    Bar getBarById(int id);

    @Query("SELECT barName FROM bar")
    List<String> getBarNames();


    @Query("SELECT COUNT(*) FROM bar")
    int getBarNumber();

    @Query("SELECT COUNT(*) FROM bar WHERE done = 1")
    int getDoneBars();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertBar(Bar bar);

    @Update
    void updateBar(Bar bar);

    // complete a done bar
    @Query("UPDATE bar SET done = 1 WHERE id = :id")
    void completeBar(int id);

    @Transaction
    @Query("SELECT * FROM bar")
    List<BarWithReviews> getBarsWithReviews();
}
