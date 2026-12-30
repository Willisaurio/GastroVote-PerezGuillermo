package com.gute.gastrovote;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(entities = {Bar.class, Review.class, Achievement.class}, version = 6) // change log 5: added studient discount
@TypeConverters({Converters.class})
public abstract class AppDB extends RoomDatabase {

    public abstract BarDao barDao();
    public abstract ReviewDao reviewDao();
    public abstract AchievementDao achievementDao();

    private static volatile AppDB INSTANCE;

    public static AppDB getDBInstance(final Context c) {
        if (INSTANCE == null) {
            synchronized (AppDB.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(c.getApplicationContext(), AppDB.class, "GastroVote_DB")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
