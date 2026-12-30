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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;


public class RepoBar {

    private final BarDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();;

    private final Handler myHandler = new Handler(Looper.getMainLooper());

    public RepoBar(Context c){
        dao = AppDB.getDBInstance(c).barDao();
    }

    // TODO: Why Consumer and not Runnable?
    public void getBars(final Consumer<List<Bar>> callback){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final List<Bar> bars = dao.getBars();
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(bars);
                    }
                });
            }
        });
    }

    public void getBarById(final int barId, final Consumer<Bar> callback){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final Bar bar = dao.getBarById(barId);
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(bar);
                    }
                });
            }
        });
    }

    public void getBarNames(final Consumer<List<String>> callback) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final List<String> bars = dao.getBarNames();
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(bars);
                    }
                });
            }
        });
    }
    public void getFavoriteBars(final Consumer<List<Bar>> callback){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final List<Bar> bars = dao.getFavoriteBars();
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(bars);
                    }
                });
            }
        });
    }

    public void getBarCount(final Consumer<Integer> callback){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final int count = dao.getBarNumber();
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(count);
                    }
                });
            }
        });
    }

    public void getDoneBarsCount(final Consumer<Integer> callback){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final int count = dao.getDoneBars();
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(count);
                    }
                });
            }
        });
    }

    public void insertBar(final Bar bar){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                dao.insertBar(bar);
            }
        });

    }

    public void completeBar(final int id){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                dao.completeBar(id);
            }
        });
    }
    public void updateBar(final Bar bar){
        executor.execute(new Runnable() {
            @Override
            public void run() {
                dao.updateBar(bar);
            }
        });
    }

    public void getBarsWithReviews(final Consumer<List<BarWithReviews>> callback) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final List<BarWithReviews> list = dao.getBarsWithReviews();
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(list);
                    }
                });
            }
        });
    }
    public void getDefaultBars(Context context, final Consumer<List<Bar>> callback) {
        // call readBarsFromJson in a background thread
        executor.execute(new Runnable() {
            @Override
            public void run() {
                List<Bar> bars;
                try {
                    bars = readBarsFromJson(context);
                } catch (IOException | JSONException e) {
                    myHandler.post(() -> Utils.sayShort(context, "Error reading bars from JSON file"));
                    bars = new ArrayList<Bar>();
                    bars.add(new Bar(1,"Bar Paco", "Tortilla de patatas", "Un clásico de la cocina española", 3.25, true, 5f, "649475624", "https://neogute.neocities.org", null));
                    bars.add(new Bar(2,"Bar Stop", "Pulpo", "Una única rodaja de pulpo", 4.50, 2.5f));
                    bars.add(new Bar(3,"3 Espadas", "Calamares a la romana", "Calamares con un rebozado crujiente", 6.40, 4f));
                    bars.add(new Bar(4,"Bar Cobatillas", "Rollito de salmón", "Rollitos de salmón con queso fresco y aguacate", 4.50, 4.5f));
                    bars.add(new Bar(5,"Bar El Guapo", "Croquetas de jamón", "croquetas rellenas de tacos de jamón serrano", 2.80, true, 3.5f, "649475624", "https://video.somoselmundo.es", "geo:0,0?q=Bar%20El%20Guapo"));
                    bars.add(new Bar(6,"Rosarito", "Alcachofas con jamón", "inaudito", 6.00, 3f));
                    bars.add(new Bar(7,"Bar Santomera", "Jamón serrano y parmesano", "tacos o cortes de jamón con queso parmesano rallado", 8.15, 2.0f));
                    bars.add(new Bar(8,"Bar Alquerías", "Almejas a la plancha", "Una esquisitez digna de las playas", 9.50, 4.5f));
                }
                final List<Bar> finalBars = bars;
                myHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.accept(finalBars);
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

    private List<Bar> readBarsFromJson(Context context) throws IOException, JSONException {
        String jsonString = readAssetFile(context, "bars.json");
        List<Bar> bares = new ArrayList<>();
        JSONObject root = new JSONObject(jsonString);
        Iterator<String> keys = root.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            JSONObject o = root.getJSONObject(key);
            int id = o.getInt("id");
            String barName = o.getString("barName");
            String tapaName = o.getString("tapaName");
            String tapaDesc = o.getString("tapaDesc");
            double precio = o.getDouble("precio");
            boolean fav = o.optBoolean("fav", false);
            boolean done = false;
            float rating = (float) o.optDouble("rating", 0.0);
            String review = o.optString("review", "");

            String telf = o.isNull("telf") ? null : o.optString("telf");
            if (telf != null && telf.trim().isEmpty()) telf = null;

            String web = o.isNull("web") ? null : o.optString("web");
            if (web != null && web.trim().isEmpty()) web = null;

            String geo = o.isNull("geo") ? null : o.optString("geo");
            if (geo != null && geo.trim().isEmpty()) geo = null;

            Bar bar = new Bar(id, barName, tapaName, tapaDesc, precio, fav, rating, telf, web, geo);
            bar.setDone(done);
            if (!review.isEmpty()) {
                bar.setReview(review);
            }
            bares.add(bar);
        }
        bares.sort((b1, b2) -> Integer.compare(b1.getId(), b2.getId()));
        return bares;
    }


}
