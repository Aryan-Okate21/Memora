package com.example.memora;

import java.io.Serializable;

public class Entry implements Serializable {
    // FIX: Add the 'final' keyword to make the fields immutable.
    private final long id;
    private final String title;
    private final String content;
    private final String date;

    public Entry(long id, String title, String content, String date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.date = date;
    }

    // Getters remain the same
    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getDate() { return date; }
}