package com.gute.gastrovote;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "review")
public class Review implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private long id;
    // Foreign key to Bar
    @ColumnInfo(name = "barId")
    private int barId;
    private String date;
    private String size;
    private double finalCost;
    private float rating;
    private byte valueForMoney;
    // tag order is: vegetarian, gluten-free, spicy
    private boolean[] tags;
    private boolean liked;
    private boolean discount;
    private String comment;

    public Review() {}

    public Review(int barID, String date, String size, double finalCost, float rating, byte valueForMoney, boolean[] tags, boolean liked, boolean discount, String comment) {
        this.barId = barID;
        this.date = date;
        this.size = size;
        this.finalCost = finalCost;
        this.rating = rating;
        this.valueForMoney = valueForMoney;
        this.tags = tags;
        this.liked = liked;
        this.discount = discount;
        this.comment = comment;
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }

    public int getBarId() {
        return barId;
    }
    public void setBarId(int barId) {
        this.barId = barId;
    }

    public int getBarID() {
        return barId;
    }
    public void setBarID(int barID) {
        this.barId = barID;
    }

    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }

    public String getSize() {
        return size;
    }
    public void setSize(String size) {
        this.size = size;
    }

    public double getFinalCost() {
        return finalCost;
    }
    public void setFinalCost(double finalCost) {
        this.finalCost = finalCost;
    }

    public float getRating() {
        return rating;
    }
    public void setRating(float rating) {
        this.rating = rating;
    }

    public byte getValueForMoney() {
        return valueForMoney;
    }
    public void setValueForMoney(byte valueForMoney) {
        this.valueForMoney = valueForMoney;
    }

    public boolean[] getTags() {
        return tags;
    }
    public void setTags(boolean[] tags) {
        this.tags = tags;
    }

    public boolean isLiked() {
        return liked;
    }
    public void setLiked(boolean liked) {
        this.liked = liked;
    }

    public String getComment() {
        return comment;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isDiscount() {
        return discount;
    }
    public void setDiscount(boolean discount) {
        this.discount = discount;
    }
}
