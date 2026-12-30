package com.gute.gastrovote;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.ArrayList;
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

    public void completeAchievement(final int id) {
        // check if the Achievement is already completed
        executor.execute(() -> {
            final Achievement achievement = dao.getAchievementById(id);
            if (!achievement.isCompleted()) {
                dao.completeAchievement(id, Utils.formatDateSQLtoEU(new Date(System.currentTimeMillis()).toString()));
                // TODO notification with the achievement
            }
        });
    }

    public void getDefaultAchievements(Context context, final Consumer<List<Achievement>> callback) {
        // call readAchievementsFromJson in a background thread
        executor.execute(new Runnable() {
            @Override
            public void run() {
                List<Achievement> achievements;
                try {
                    achievements = readAchievementsFromJson(context);
                } catch (IOException | JSONException e) {
                    myHandler.post(() -> Utils.sayShort(context, "Error reading achievements from JSON file"));
                    achievements = new ArrayList<Achievement>();
                }
                final List<Achievement> finalAchievements = achievements;
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(finalAchievements);
                    }
                });
            }
        });
    }

    private String readAssetFile(Context context, String fileName) throws IOException {
        try (InputStream is = context.getAssets().open(fileName)) {
            byte[] buffer = new byte[1024];
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toString(StandardCharsets.UTF_8.name());
        }
    }

    private List<Achievement> readAchievementsFromJson(Context context) throws IOException, JSONException {
        String jsonString = readAssetFile(context, "Achievements.json");
        JSONArray array = new JSONArray(jsonString);
        List<Achievement> achievements = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject o = array.getJSONObject(i);
            int id = o.getInt("id");
            String name = o.getString("name");
            String desc = o.getString("desc");
            // date and completed are default values for achievements
            achievements.add(new Achievement(id, name, desc, false, null));
        }
        return achievements;
    }


    public static int getDrawableResIdFromAchievementId(int id){

        switch (id){
            case 0:
                return R.drawable.ach_ic_0;
            case 1:
                return R.drawable.ach_ic_1;
            case 2:
                return R.drawable.ic_heart;
            case 3:
                return R.drawable.trophy_ic;
            case 4:
                return R.drawable.stonks;
            case 5:
                return R.drawable.pablo_detective;
            default:
                return R.drawable.file_not_found_round_ic;
        }


    }
}
