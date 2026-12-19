package com.alilab.findit.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.alilab.findit.model.Item;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "findit.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "items";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL, type TEXT NOT NULL," +
                "description TEXT, location TEXT, date TEXT," +
                "contact TEXT, image_uri TEXT, resolved INTEGER DEFAULT 0)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Add database migrations here when the schema changes.
    }

    public long insertItem(String title, String type, String description,
                           String location, String date, String contact, String imageUri) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("type", type);
        values.put("description", description);
        values.put("location", location);
        values.put("date", date);
        values.put("contact", contact);
        values.put("image_uri", imageUri);
        values.put("resolved", 0);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public List<Item> getItems(String filter, String search) {
        List<Item> items = new ArrayList<>();
        StringBuilder selection = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();
        if (!"All".equals(filter)) {
            selection.append(" AND type=?");
            args.add(filter);
        }
        if (search != null && !search.trim().isEmpty()) {
            selection.append(" AND (title LIKE ? OR location LIKE ? OR description LIKE ?)");
            String term = "%" + search.trim() + "%";
            args.add(term); args.add(term); args.add(term);
        }
        Cursor c = getReadableDatabase().query(TABLE, null, selection.toString(),
                args.toArray(new String[0]), null, null, "id DESC");
        try {
            while (c.moveToNext()) {
                items.add(new Item(c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("type")),
                        c.getString(c.getColumnIndexOrThrow("description")),
                        c.getString(c.getColumnIndexOrThrow("location")),
                        c.getString(c.getColumnIndexOrThrow("date")),
                        c.getString(c.getColumnIndexOrThrow("contact")),
                        c.getString(c.getColumnIndexOrThrow("image_uri")),
                        c.getInt(c.getColumnIndexOrThrow("resolved")) == 1));
            }
        } finally { c.close(); }
        return items;
    }

    public Item getItem(int id) {
        Cursor c = getReadableDatabase().query(TABLE, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (!c.moveToFirst()) return null;
            return new Item(c.getInt(c.getColumnIndexOrThrow("id")),
                    c.getString(c.getColumnIndexOrThrow("title")),
                    c.getString(c.getColumnIndexOrThrow("type")),
                    c.getString(c.getColumnIndexOrThrow("description")),
                    c.getString(c.getColumnIndexOrThrow("location")),
                    c.getString(c.getColumnIndexOrThrow("date")),
                    c.getString(c.getColumnIndexOrThrow("contact")),
                    c.getString(c.getColumnIndexOrThrow("image_uri")),
                    c.getInt(c.getColumnIndexOrThrow("resolved")) == 1);
        } finally { c.close(); }
    }

    public int markResolved(int id) {
        ContentValues values = new ContentValues();
        values.put("resolved", 1);
        return getWritableDatabase().update(TABLE, values, "id=?",
                new String[]{String.valueOf(id)});
    }
}
