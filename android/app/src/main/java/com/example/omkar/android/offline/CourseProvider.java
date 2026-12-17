package com.example.omkar.android.offline;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import com.example.omkar.android.helpers.DatabaseHelper;

public class CourseProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] columns, String selection,
                        String[] args, String order) {
        SQLiteDatabase db = DatabaseHelper.getInstance(getContext())
                .getReadableDatabase();
        return db.query(DatabaseHelper.COURSE_TABLE_NAME, columns, selection,
                args, null, null, order);
    }

    @Override
    public String getType(Uri uri) {
        return "vnd.android.cursor.dir/vnd.courseassistant.course";
    }

    // Read-only: DatabaseHelper still does all the writing
    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        return 0;
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        return 0;
    }
}