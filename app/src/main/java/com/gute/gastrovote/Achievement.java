package com.gute.gastrovote;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.sql.Date;

@Entity(tableName="achievement")
public class Achievement {
    @PrimaryKey
    private int id;
    private String name, description;

    private boolean completed;
    private Date date;

    public Achievement(int id, String name, String description){
        this.id = id;
        this.name = name;
        this.description = description;
        this.completed = false;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void complete(){
        this.completed = true;
        this.date = new Date(System.currentTimeMillis());
    }

    public Date getDate() {
        return date;
    }
}
