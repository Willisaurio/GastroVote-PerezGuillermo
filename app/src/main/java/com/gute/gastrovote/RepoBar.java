package com.gute.gastrovote;


import android.content.Context;
import android.os.Handler;
import android.os.Looper;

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



}
