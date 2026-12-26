package com.gute.gastrovote;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName="achievement")
public class Achievement implements Serializable {
    @PrimaryKey
    private int id;
    private String name, description;
    private boolean completed;
    private String date;

    public Achievement() {}

    public Achievement(int id, String name, String description, boolean completed, String date){
        this.id = id;
        this.name = name;
        this.description = description;
        this.completed = completed;
        this.date = date;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }
}
