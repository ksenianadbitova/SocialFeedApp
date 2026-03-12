package com.example.socialfeedapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class MyDB extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "SocialFeed.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    private static final String TABLE_POSTS = "posts";
    private static final String TABLE_COMMENTS = "comments";

    // Posts columns
    private static final String COLUMN_POST_ID = "id";
    private static final String COLUMN_POST_TEXT = "text";
    private static final String COLUMN_POST_IMAGE = "imagePath";
    private static final String COLUMN_POST_LIKES = "likes";

    // Comments columns
    private static final String COLUMN_COMMENT_ID = "id";
    private static final String COLUMN_COMMENT_POST_ID = "postId";
    private static final String COLUMN_COMMENT_TEXT = "text";

    public MyDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create posts table
        String CREATE_POSTS_TABLE = "CREATE TABLE " + TABLE_POSTS + "("
                + COLUMN_POST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_POST_TEXT + " TEXT,"
                + COLUMN_POST_IMAGE + " TEXT,"
                + COLUMN_POST_LIKES + " INTEGER DEFAULT 0" + ")";
        db.execSQL(CREATE_POSTS_TABLE);

        // Create comments table
        String CREATE_COMMENTS_TABLE = "CREATE TABLE " + TABLE_COMMENTS + "("
                + COLUMN_COMMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_COMMENT_POST_ID + " INTEGER,"
                + COLUMN_COMMENT_TEXT + " TEXT,"
                + "FOREIGN KEY(" + COLUMN_COMMENT_POST_ID + ") REFERENCES "
                + TABLE_POSTS + "(" + COLUMN_POST_ID + ")" + ")";
        db.execSQL(CREATE_COMMENTS_TABLE);

        // Insert sample data
        insertSamplePosts(db);
    }

    private void insertSamplePosts(SQLiteDatabase db) {
        ContentValues values = new ContentValues();

        values.put(COLUMN_POST_TEXT, "Привет всем! Это мой первый пост!");
        values.put(COLUMN_POST_IMAGE, "");
        values.put(COLUMN_POST_LIKES, 5);
        db.insert(TABLE_POSTS, null, values);

        values.clear();
        values.put(COLUMN_POST_TEXT, "Как вам погода сегодня?");
        values.put(COLUMN_POST_IMAGE, "");
        values.put(COLUMN_POST_LIKES, 3);
        db.insert(TABLE_POSTS, null, values);

        values.clear();
        values.put(COLUMN_POST_TEXT, "Новый рецепт пиццы!");
        values.put(COLUMN_POST_IMAGE, "");
        values.put(COLUMN_POST_LIKES, 8);
        db.insert(TABLE_POSTS, null, values);

        values.clear();
        values.put(COLUMN_POST_TEXT, "Собираюсь в путешествие");
        values.put(COLUMN_POST_IMAGE, "");
        values.put(COLUMN_POST_LIKES, 12);
        db.insert(TABLE_POSTS, null, values);

        values.clear();
        values.put(COLUMN_POST_TEXT, "Фото с концерта");
        values.put(COLUMN_POST_IMAGE, "");
        values.put(COLUMN_POST_LIKES, 15);
        db.insert(TABLE_POSTS, null, values);

        // Add comments to first post
        values.clear();
        values.put(COLUMN_COMMENT_POST_ID, 1);
        values.put(COLUMN_COMMENT_TEXT, "Отличный пост!");
        db.insert(TABLE_COMMENTS, null, values);

        values.clear();
        values.put(COLUMN_COMMENT_POST_ID, 1);
        values.put(COLUMN_COMMENT_TEXT, "Добро пожаловать!");
        db.insert(TABLE_COMMENTS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_POSTS);
        onCreate(db);
    }

    // Add new post
    public long addPost(String text, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_POST_TEXT, text);
        values.put(COLUMN_POST_IMAGE, imagePath);
        values.put(COLUMN_POST_LIKES, 0);

        long id = db.insert(TABLE_POSTS, null, values);
        db.close();
        return id;
    }

    // Get all posts
    public List<Post> getAllPosts() {
        List<Post> postList = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_POSTS + " ORDER BY " + COLUMN_POST_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Post post = new Post(
                        cursor.getInt(cursor.getColumnIndex(COLUMN_POST_ID)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_POST_TEXT)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_POST_IMAGE)),
                        cursor.getInt(cursor.getColumnIndex(COLUMN_POST_LIKES))
                );

                // Get comments count
                post.setCommentsCount(getCommentsCount(post.getId()));

                postList.add(post);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return postList;
    }

    // Update likes
    public void incrementLikes(int postId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "UPDATE " + TABLE_POSTS + " SET " + COLUMN_POST_LIKES + " = "
                + COLUMN_POST_LIKES + " + 1 WHERE " + COLUMN_POST_ID + " = " + postId;
        db.execSQL(query);
        db.close();
    }

    // Add comment
    public long addComment(int postId, String comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMMENT_POST_ID, postId);
        values.put(COLUMN_COMMENT_TEXT, comment);

        long id = db.insert(TABLE_COMMENTS, null, values);
        db.close();
        return id;
    }

    // Get comments for post
    public List<String> getComments(int postId) {
        List<String> comments = new ArrayList<>();
        String query = "SELECT " + COLUMN_COMMENT_TEXT + " FROM " + TABLE_COMMENTS
                + " WHERE " + COLUMN_COMMENT_POST_ID + " = " + postId;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                comments.add(cursor.getString(cursor.getColumnIndex(COLUMN_COMMENT_TEXT)));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return comments;
    }

    // Get comments count
    public int getCommentsCount(int postId) {
        int count = 0;
        String query = "SELECT COUNT(*) FROM " + TABLE_COMMENTS + " WHERE "
                + COLUMN_COMMENT_POST_ID + " = " + postId;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();
        db.close();
        return count;
    }
}