package com.gute.gastrovote;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class BarWithReviews {
    @Embedded
    public Bar bar;

    @Relation(
        parentColumn = "id",
        entityColumn = "barId"
    )
    public List<Review> reviews;

    public BarWithReviews() {}

    public Bar getBar() {
        return bar;
    }

    public void setBar(Bar bar) {
        this.bar = bar;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }
}
