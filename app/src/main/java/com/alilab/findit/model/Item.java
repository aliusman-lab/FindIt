package com.alilab.findit.model;

public class Item {
    public final int id;
    public final String title, type, description, location, date, contact, imageUri;
    public final boolean resolved;

    public Item(int id, String title, String type, String description,
                String location, String date, String contact, String imageUri,
                boolean resolved) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.description = description;
        this.location = location;
        this.date = date;
        this.contact = contact;
        this.imageUri = imageUri;
        this.resolved = resolved;
    }
}
