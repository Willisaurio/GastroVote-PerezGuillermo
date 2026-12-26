package com.gute.gastrovote;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class RepoAchievement {

    private final AchievementDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler myHandler = new Handler(Looper.getMainLooper());

    public RepoAchievement(Context c) {
        dao = AppDB.getDBInstance(c).achievementDao();
    }

    public void getAchievements(final Consumer<List<Achievement>> callback) {
        executor.execute(() -> {
            final List<Achievement> achievements = dao.getAchievements();
            myHandler.post(() -> callback.accept(achievements));
        });
    }

    public void insertAchievement(final Achievement achievement) {
        executor.execute(() -> dao.insertAchievement(achievement));
    }

    public void updateAchievement(final Achievement achievement) {
        executor.execute(() -> dao.updateAchievement(achievement));
    }
}
