package com.example.assignment2;

import androidx.annotation.NonNull;

import java.io.Serializable; // import serializable to convert object into byte stream
// useful when saving objects to SP as strings
// and passing via Intent
public class Note implements Serializable {

    // initialize attributes
    private String id, title, desc, category, status;
    private long dueDate; // timestamps in milliseconds

    // constructor
    public Note(String id, String title, String desc, long dueDate, String category, String status){
        this.id = id;
        this.title = title;
        this.desc = desc;
        this.dueDate = dueDate;
        this.category = category;
        this.status = status;
    }

    // getters and setters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getDesc() {
        return desc;
    }
    public void setDesc(String desc) {
        this.desc = desc;
    }

    public long getDueDate() {
        return dueDate;
    }

    public void setDueDate(long dueDate) {
        this.dueDate = dueDate;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    // defines how the note appears as String in list view
    @NonNull // a note can never be null
    @Override
    public String toString() {
        return String.format("%s\n%s", title, desc);
    }

}
