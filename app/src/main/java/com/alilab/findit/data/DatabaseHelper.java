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
    private static final int DB_VERSION = 2;
    private static final String TABLE = "items";
    private static final String TABLE_REPORTS = "reports";
    private static final String TABLE_RECENTLY_VIEWED = "recently_viewed";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL, type TEXT NOT NULL," +
                "description TEXT, location TEXT, date TEXT," +
                "contact TEXT, image_uri TEXT, resolved INTEGER DEFAULT 0," +
                "favorite INTEGER DEFAULT 0, category TEXT DEFAULT 'Others'," +
                "is_my_post INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_REPORTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "item_id INTEGER, reason TEXT, timestamp TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_RECENTLY_VIEWED + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "item_id INTEGER UNIQUE, viewed_at INTEGER)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN favorite INTEGER DEFAULT 0");
            } catch (Exception ignored) {}
            try {
                db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN category TEXT DEFAULT 'Others'");
            } catch (Exception ignored) {}
            try {
                db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN is_my_post INTEGER DEFAULT 0");
            } catch (Exception ignored) {}

            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_REPORTS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "item_id INTEGER, reason TEXT, timestamp TEXT)");

            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_RECENTLY_VIEWED + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "item_id INTEGER UNIQUE, viewed_at INTEGER)");
        }
    }

    public long insertItem(String title, String type, String category, String description,
                           String location, String date, String contact, String imageUri, boolean isMyPost) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("type", type);
        values.put("category", category != null ? category : "Others");
        values.put("description", description);
        values.put("location", location);
        values.put("date", date);
        values.put("contact", contact);
        values.put("image_uri", imageUri);
        values.put("resolved", 0);
        values.put("favorite", 0);
        values.put("is_my_post", isMyPost ? 1 : 0);
        return getWritableDatabase().insert(TABLE, null, values);
    }

    public int updateItem(int id, String title, String type, String category, String description,
                          String location, String date, String contact, String imageUri) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("type", type);
        values.put("category", category != null ? category : "Others");
        values.put("description", description);
        values.put("location", location);
        values.put("date", date);
        values.put("contact", contact);
        if (imageUri != null) {
            values.put("image_uri", imageUri);
        }
        return getWritableDatabase().update(TABLE, values, "id=?", new String[]{String.valueOf(id)});
    }

    public int deleteItem(int id) {
        getWritableDatabase().delete(TABLE_RECENTLY_VIEWED, "item_id=?", new String[]{String.valueOf(id)});
        getWritableDatabase().delete(TABLE_REPORTS, "item_id=?", new String[]{String.valueOf(id)});
        return getWritableDatabase().delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }

    public List<Item> getItems(String filter, String categoryFilter, String search, String sortOrder) {
        List<Item> items = new ArrayList<>();
        StringBuilder selection = new StringBuilder("1=1");
        List<String> args = new ArrayList<>();

        if (filter != null && !"All".equals(filter)) {
            if ("Favorites".equals(filter)) {
                selection.append(" AND favorite=1");
            } else if ("MyPosts".equals(filter)) {
                selection.append(" AND is_my_post=1");
            } else {
                selection.append(" AND type=?");
                args.add(filter);
            }
        }

        if (categoryFilter != null && !"All Categories".equals(categoryFilter)) {
            selection.append(" AND category=?");
            args.add(categoryFilter);
        }

        if (search != null && !search.trim().isEmpty()) {
            selection.append(" AND (title LIKE ? OR location LIKE ? OR description LIKE ? OR category LIKE ?)");
            String term = "%" + search.trim() + "%";
            args.add(term); args.add(term); args.add(term); args.add(term);
        }

        String orderBy = "id DESC";
        if ("Oldest First".equals(sortOrder)) {
            orderBy = "id ASC";
        }

        Cursor c = getReadableDatabase().query(TABLE, null, selection.toString(),
                args.toArray(new String[0]), null, null, orderBy);
        try {
            while (c.moveToNext()) {
                items.add(cursorToItem(c));
            }
        } finally { c.close(); }
        return items;
    }

    public List<Item> getFavorites() {
        return getItems("Favorites", "All Categories", "", "Newest First");
    }

    public List<Item> getMyPosts() {
        return getItems("MyPosts", "All Categories", "", "Newest First");
    }

    public List<Item> getRecentlyViewedItems() {
        List<Item> items = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT t.* FROM " + TABLE + " t JOIN " + TABLE_RECENTLY_VIEWED + " r ON t.id = r.item_id ORDER BY r.viewed_at DESC", null);
        try {
            while (c.moveToNext()) {
                items.add(cursorToItem(c));
            }
        } finally { c.close(); }
        return items;
    }

    public void addRecentlyViewed(int itemId) {
        ContentValues values = new ContentValues();
        values.put("item_id", itemId);
        values.put("viewed_at", System.currentTimeMillis());
        getWritableDatabase().insertWithOnConflict(TABLE_RECENTLY_VIEWED, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public Item getItem(int id) {
        Cursor c = getReadableDatabase().query(TABLE, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (!c.moveToFirst()) return null;
            return cursorToItem(c);
        } finally { c.close(); }
    }

    public int toggleFavorite(int id) {
        Item item = getItem(id);
        if (item == null) return 0;
        int newFav = item.favorite ? 0 : 1;
        ContentValues values = new ContentValues();
        values.put("favorite", newFav);
        getWritableDatabase().update(TABLE, values, "id=?", new String[]{String.valueOf(id)});
        return newFav;
    }

    public int markResolved(int id) {
        ContentValues values = new ContentValues();
        values.put("resolved", 1);
        return getWritableDatabase().update(TABLE, values, "id=?",
                new String[]{String.valueOf(id)});
    }

    public void addReport(int itemId, String reason) {
        ContentValues values = new ContentValues();
        values.put("item_id", itemId);
        values.put("reason", reason);
        values.put("timestamp", String.valueOf(System.currentTimeMillis()));
        getWritableDatabase().insert(TABLE_REPORTS, null, values);
    }

    private Item cursorToItem(Cursor c) {
        return new Item(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("title")),
                c.getString(c.getColumnIndexOrThrow("type")),
                c.getString(c.getColumnIndexOrThrow("category")),
                c.getString(c.getColumnIndexOrThrow("description")),
                c.getString(c.getColumnIndexOrThrow("location")),
                c.getString(c.getColumnIndexOrThrow("date")),
                c.getString(c.getColumnIndexOrThrow("contact")),
                c.getString(c.getColumnIndexOrThrow("image_uri")),
                c.getInt(c.getColumnIndexOrThrow("resolved")) == 1,
                c.getInt(c.getColumnIndexOrThrow("favorite")) == 1,
                c.getInt(c.getColumnIndexOrThrow("is_my_post")) == 1
        );
    }
}
