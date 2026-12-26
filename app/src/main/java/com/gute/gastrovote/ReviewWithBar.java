package com.gute.gastrovote;

import androidx.room.Embedded;
import androidx.room.Relation;

public class ReviewWithBar {
    @Embedded
    public Review review;

    @Relation(
        parentColumn = "barId",
        entityColumn = "id"
    )
    public Bar bar;

    public ReviewWithBar() {}
}
