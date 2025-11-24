package com.example.securilearn;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;
import android.util.Log;

public class SecuriContentProvider extends ContentProvider {
    private static final String TAG = "ContentProvider";
    private static final String AUTHORITY = "com.example.securilearn.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/data");

    private static final int DATA = 1;
    private static final UriMatcher sUriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        sUriMatcher.addURI(AUTHORITY, "data", DATA);
    }

    private DatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        Log.d(TAG, "ContentProvider created");
        dbHelper = new DatabaseHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        Log.d(TAG, "Query requested: " + uri.toString());

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.query("secure_data", projection, selection, selectionArgs,
                null, null, sortOrder);
    }

    @Override
    public String getType(Uri uri) {
        return "vnd.android.cursor.dir/vnd.com.example.securilearn.data";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        Log.d(TAG, "Insert requested with values: " + values.toString());

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert("secure_data", null, values);

        if (id > 0) {
            return Uri.withAppendedPath(CONTENT_URI, String.valueOf(id));
        }
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("secure_data", selection, selectionArgs);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.update("secure_data", values, selection, selectionArgs);
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {
        private static final String DATABASE_NAME = "securilearn.db";
        private static final int DATABASE_VERSION = 1;

        public DatabaseHelper(android.content.Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE secure_data (" +
                    "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT," +
                    "email TEXT," +
                    "sensitive_data TEXT)");

            // Insert some demo data
            db.execSQL("INSERT INTO secure_data (username, email, sensitive_data) VALUES " +
                    "('john_doe', 'john@example.com', 'credit_card:4111-1111-1111-1111')");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS secure_data");
            onCreate(db);
        }
    }
}