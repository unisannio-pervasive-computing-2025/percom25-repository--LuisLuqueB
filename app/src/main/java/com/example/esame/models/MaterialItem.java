package com.example.esame.models;

public class MaterialItem {

    private String title;
    private String description;
    private String type;
    private String url;
    private String date;

    public MaterialItem() {}

    public MaterialItem(String title, String description, String type, String url) {
        this.title = title;
        this.description = description;
        this.type = type;
        this.url = url;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public String getUrl() { return url; }
    public String getDate() { return date; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setType(String type) { this.type = type; }
    public void setUrl(String url) { this.url = url; }
    public void setDate(String date) { this.date = date; }
}