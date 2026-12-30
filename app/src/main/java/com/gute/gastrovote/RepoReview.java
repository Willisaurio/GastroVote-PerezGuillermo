package com.gute.gastrovote;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class RepoReview {

    private final ReviewDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler myHandler = new Handler(Looper.getMainLooper());

    public RepoReview(Context c) {
        dao = AppDB.getDBInstance(c).reviewDao();
    }

    public void getReviews(final Consumer<List<Review>> callback) {
        executor.execute(() -> {
            final List<Review> reviews = dao.getReviews();
            myHandler.post(() -> callback.accept(reviews));
        });
    }

    public void getReviewsByBarId(int barId, final Consumer<List<Review>> callback) {
        executor.execute(() -> {
            final List<Review> reviews = dao.getReviewsByBarId(barId);
            myHandler.post(() -> callback.accept(reviews));
        });
    }

    public void getReviewById(long id, final Consumer<Review> callback) {
        executor.execute(() -> {
            final Review review = dao.getReviewById(id);
            myHandler.post(() -> callback.accept(review));
        });
    }

    public void insertReview(final Review review) {
        executor.execute(() -> dao.insertReview(review));
    }

    public void updateReview(final Review review) {
        executor.execute(() -> dao.updateReview(review));
    }

    public void deleteReview(final Review review) {
        executor.execute(() -> dao.deleteReview(review));
    }

    public void getReviewsWithBar(final Consumer<List<ReviewWithBar>> callback) {
        executor.execute(() -> {
            final List<ReviewWithBar> list = dao.getReviewsWithBar();
            myHandler.post(() -> callback.accept(list));
        });
    }
}
