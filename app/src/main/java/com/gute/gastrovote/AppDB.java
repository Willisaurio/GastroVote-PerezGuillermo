package com.gute.gastrovote;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Bar.class}, version = 1)
public abstract class AppDB extends RoomDatabase{

    public abstract BarDao barDao();

    private static volatile AppDB INSTANCE;

    public static AppDB getDBInstance(final Context c) {
        if (INSTANCE == null) {
            synchronized (AppDB.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(c.getApplicationContext(), AppDB.class, "GastroVote_DB").build();
                }
            }
        }
        return INSTANCE;
    }
}
