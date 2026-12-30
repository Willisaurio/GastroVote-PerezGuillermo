package com.gute.gastrovote;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AchievementDao {

    @Query("SELECT * FROM achievement")
    List<Achievement> getAchievements();

    @Query("SELECT * FROM achievement WHERE id = :id")
    Achievement getAchievementById(int id);


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAchievement(Achievement achievement);

    @Update
    void updateAchievement(Achievement achievement);

    @Query("UPDATE achievement SET completed = 1, date = :date WHERE id = :id")
    void completeAchievement(int id, String date);
}
