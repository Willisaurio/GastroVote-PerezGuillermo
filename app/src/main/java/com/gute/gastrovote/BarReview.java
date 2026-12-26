package com.gute.gastrovote;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class BarReview {
    @Embedded
    public Bar bar;

    @Relation(
        parentColumn = "id",
        entityColumn = "barId"
    )
    public List<Review> reviews;

    public BarReview() {}
}
