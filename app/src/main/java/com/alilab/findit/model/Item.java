package com.alilab.findit.model;

public class Item {
    public final int id;
    public final String title, type, category, description, location, date, contact, imageUri;
    public final boolean resolved, favorite, isMyPost;

    public Item(int id, String title, String type, String category, String description,
                String location, String date, String contact, String imageUri,
                boolean resolved, boolean favorite, boolean isMyPost) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.category = category != null ? category : "Others";
        this.description = description;
        this.location = location;
        this.date = date;
        this.contact = contact;
        this.imageUri = imageUri;
        this.resolved = resolved;
        this.favorite = favorite;
        this.isMyPost = isMyPost;
    }
}
