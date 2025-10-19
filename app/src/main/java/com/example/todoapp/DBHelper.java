package com.example.todoapp;import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.util.Log;

public class DBHelper extends SQLiteOpenHelper {

    private static final String TAG = "DBHelper";
    public static final String DATABASE_NAME = "tasks.db";
    public static final int DATABASE_VERSION = 2;
    public static final String TABLE_NAME = "tasks";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                    "_id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "title TEXT NOT NULL, " +
                    "description TEXT, " +
                    "status INTEGER DEFAULT 0, " +
                    "created_at TEXT NOT NULL)");
            Log.d(TAG, "Table " + TABLE_NAME + " created successfully");
        } catch (SQLiteException e) {
            Log.e(TAG, "Failed to create table: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "Upgrading database from version " + oldVersion + " to " + newVersion);
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
            onCreate(db);
        } catch (SQLiteException e) {
            Log.e(TAG, "Failed to upgrade database: " + e.getMessage());
            throw e;
        }
    }

    public boolean insertTask(String title, String description, String createdAt) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("title", title);
            cv.put("description", description);
            cv.put("status", 0);
            cv.put("created_at", createdAt);
            long result = db.insertOrThrow(TABLE_NAME, null, cv);
            Log.d(TAG, "Inserted task: " + title + ", result: " + result);
            return result != -1;
        } catch (SQLiteException e) {
            Log.e(TAG, "Failed to insert task: " + e.getMessage());
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public boolean updateTaskStatus(int id, int status) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("status", status);
            long result = db.update(TABLE_NAME, cv, "_id=?", new String[]{String.valueOf(id)});
            Log.d(TAG, "Updated task id " + id + " status to " + status + ", result: " + result);
            return result > 0; // Check for affected rows
        } catch (SQLiteException e) {
            Log.e(TAG, "Failed to update task status: " + e.getMessage());
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public boolean deleteTask(int id) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            // Verify task exists before deletion
            Cursor cursor = db.rawQuery("SELECT _id FROM " + TABLE_NAME + " WHERE _id=?", new String[]{String.valueOf(id)});
            boolean exists = cursor.moveToFirst();
            cursor.close();
            if (!exists) {
                Log.e(TAG, "Task with id " + id + " does not exist");
                return false;
            }
            long result = db.delete(TABLE_NAME, "_id=?", new String[]{String.valueOf(id)});
            Log.d(TAG, "Deleted task id " + id + ", affected rows: " + result);
            return result > 0; // Check for affected rows
        } catch (SQLiteException e) {
            Log.e(TAG, "Failed to delete task id " + id + ": " + e.getMessage());
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    public Cursor getAllTasks() {
        SQLiteDatabase db = null;
        try {
            db = this.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY _id DESC", null);
            Log.d(TAG, "Fetched " + cursor.getCount() + " tasks");
            return cursor;
        } catch (SQLiteException e) {
            Log.e(TAG, "Failed to fetch tasks: " + e.getMessage());
            return null;
        }
    }

    public boolean doesTableExist() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{TABLE_NAME});
            boolean exists = cursor.moveToFirst();
            Log.d(TAG, "Table " + TABLE_NAME + " exists: " + exists);
            return exists;
        } catch (SQLiteException e) {
            Log.e(TAG, "Error checking table existence: " + e.getMessage());
            return false;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
    }
}