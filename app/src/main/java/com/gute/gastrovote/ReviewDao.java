package com.gute.gastrovote;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ReviewDao {

    @Query("SELECT * FROM review")
    List<Review> getReviews();

    @Query("SELECT * FROM review WHERE id = :id")
    Review getReviewById(long id);

    @Query("SELECT * FROM review WHERE barID = :barId")
    List<Review> getReviewsByBarId(int barId);

    @Insert
    void insertReview(Review review);

    @Update
    void updateReview(Review review);

    @Delete
    void deleteReview(Review review);

    @Transaction
    @Query("SELECT * FROM review")
    List<ReviewWithBar> getReviewsWithBar();
}
