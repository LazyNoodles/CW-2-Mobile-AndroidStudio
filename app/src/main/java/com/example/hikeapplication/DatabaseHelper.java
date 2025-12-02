package com.example.hikeapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.List;
import java.util.ArrayList;
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hiking_details";
    private static final int DATABASE_VERSION = 2;

    // Table name and columns
    public static final String TABLE_HIKES = "hikes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PARKING = "parking";
    public static final String COLUMN_LENGTH = "length";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_WEATHER = "weather";
    public static final String COLUMN_HIKERS = "hikers";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String TABLE_OBSERVATIONS = "observations";
    public static final String COLUMN_OBS_ID = "_id";
    public static final String COLUMN_OBS_HIKE_ID = "hike_id";
    public static final String COLUMN_OBS_OBSERVATION = "observation";
    public static final String COLUMN_OBS_TIME = "time";
    public static final String COLUMN_OBS_COMMENTS = "comments";
    public static final String COLUMN_OBS_CREATED_AT = "created_at";

    // Create table SQL
    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_HIKES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_LOCATION + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_PARKING + " TEXT NOT NULL, " +
                    COLUMN_LENGTH + " REAL NOT NULL, " +
                    COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
                    COLUMN_DESCRIPTION + " TEXT, " +
                    COLUMN_WEATHER + " TEXT, " +
                    COLUMN_HIKERS + " INTEGER, " +
                    COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ");";
    private static final String TABLE_OBSERVATIONS_CREATE =
            "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                    COLUMN_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_OBS_HIKE_ID + " INTEGER NOT NULL, " +
                    COLUMN_OBS_OBSERVATION + " TEXT NOT NULL, " +
                    COLUMN_OBS_TIME + " TEXT NOT NULL, " +
                    COLUMN_OBS_COMMENTS + " TEXT, " +
                    COLUMN_OBS_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                    "FOREIGN KEY(" + COLUMN_OBS_HIKE_ID + ") REFERENCES " +
                    TABLE_HIKES + "(" + COLUMN_ID + ")" +
                    ");";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
        db.execSQL(TABLE_OBSERVATIONS_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        onCreate(db);
    }

    // Method to insert a new hike
    public long insertHike(String name, String location, String date, String parking,
                           double length, String difficulty, String description,
                           String weather, String hikers) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_PARKING, parking);
        values.put(COLUMN_LENGTH, length);
        values.put(COLUMN_DIFFICULTY, difficulty);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_WEATHER, weather);

        // Handle optional hikers field
        if (hikers != null && !hikers.isEmpty()) {
            try {
                values.put(COLUMN_HIKERS, Integer.parseInt(hikers));
            } catch (NumberFormatException e) {
                // If not a valid number, don't store it
                values.put(COLUMN_HIKERS, (Integer) null);
            }
        } else {
            values.put(COLUMN_HIKERS, (Integer) null);
        }

        long result = db.insert(TABLE_HIKES, null, values);
        db.close();
        return result;
    }

    // Method to get all hikes
    public Cursor getAllHikes() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_HIKES,
                null, null, null, null, null,
                COLUMN_CREATED_AT + " DESC");
    }

    public List<Hike> getAllHikesAsList() {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_HIKES,
                null, null, null, null, null,
                COLUMN_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Hike hike = new Hike(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER)),
                        cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_HIKERS)) ?
                                null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HIKERS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
                );
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return hikeList;
    }

    public Hike getHikeById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_HIKES, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        Hike hike = null;
        if (cursor.moveToFirst()) {
            hike = new Hike(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER)),
                    cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_HIKERS)) ?
                            null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HIKERS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
            );
        }
        cursor.close();
        db.close();
        return hike;
    }

    public boolean updateHike(int id, String name, String location, String date, String parking,
                              double length, String difficulty, String description,
                              String weather, String hikers) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_PARKING, parking);
        values.put(COLUMN_LENGTH, length);
        values.put(COLUMN_DIFFICULTY, difficulty);
        values.put(COLUMN_DESCRIPTION, description);
        values.put(COLUMN_WEATHER, weather);

        if (hikers != null && !hikers.isEmpty()) {
            try {
                values.put(COLUMN_HIKERS, Integer.parseInt(hikers));
            } catch (NumberFormatException e) {
                values.put(COLUMN_HIKERS, (Integer) null);
            }
        } else {
            values.put(COLUMN_HIKERS, (Integer) null);
        }

        int rowsAffected = db.update(TABLE_HIKES, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    public boolean deleteHike(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_HIKES, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    public boolean resetDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_HIKES, null, null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    public long insertObservation(int hikeId, String observation, String time, String comments) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_OBS_HIKE_ID, hikeId);
        values.put(COLUMN_OBS_OBSERVATION, observation);
        values.put(COLUMN_OBS_TIME, time);
        values.put(COLUMN_OBS_COMMENTS, comments);

        long result = db.insert(TABLE_OBSERVATIONS, null, values);
        db.close();
        return result;
    }

    public List<Observation> getObservationsForHike(int hikeId) {
        List<Observation> observations = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                null,
                COLUMN_OBS_HIKE_ID + " = ?",
                new String[]{String.valueOf(hikeId)},
                null, null,
                COLUMN_OBS_TIME + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Observation obs = new Observation(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_OBS_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_OBSERVATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_CREATED_AT))
                );
                observations.add(obs);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return observations;
    }

    public boolean deleteObservation(int observationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_OBSERVATIONS, COLUMN_OBS_ID + " = ?",
                new String[]{String.valueOf(observationId)});
        db.close();
        return rowsAffected > 0;
    }

    public boolean updateObservation(int id, String observation, String time, String comments) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_OBS_OBSERVATION, observation);
        values.put(COLUMN_OBS_TIME, time);
        values.put(COLUMN_OBS_COMMENTS, comments);

        int rowsAffected = db.update(TABLE_OBSERVATIONS, values, COLUMN_OBS_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected > 0;
    }

    public Observation getObservationById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_OBSERVATIONS, null, COLUMN_OBS_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        Observation observation = null;
        if (cursor.moveToFirst()) {
            observation = new Observation(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_OBS_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_OBS_HIKE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_OBSERVATION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_COMMENTS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OBS_CREATED_AT))
            );
        }
        cursor.close();
        db.close();
        return observation;
    }

    public List<Hike> searchHikesAdvanced(String name, String location, Double minLength, Double maxLength, String date) {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder queryBuilder = new StringBuilder("SELECT * FROM " + TABLE_HIKES + " WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (name != null && !name.isEmpty()) {
            queryBuilder.append(" AND ").append(COLUMN_NAME).append(" LIKE ?");
            params.add("%" + name + "%");
        }

        if (location != null && !location.isEmpty()) {
            queryBuilder.append(" AND ").append(COLUMN_LOCATION).append(" LIKE ?");
            params.add("%" + location + "%");
        }

        if (minLength != null) {
            queryBuilder.append(" AND ").append(COLUMN_LENGTH).append(" >= ?");
            params.add(String.valueOf(minLength));
        }

        if (maxLength != null) {
            queryBuilder.append(" AND ").append(COLUMN_LENGTH).append(" <= ?");
            params.add(String.valueOf(maxLength));
        }

        if (date != null && !date.isEmpty()) {
            queryBuilder.append(" AND ").append(COLUMN_DATE).append(" LIKE ?");
            params.add("%" + date + "%");
        }

        queryBuilder.append(" ORDER BY ").append(COLUMN_NAME);

        Cursor cursor = db.rawQuery(queryBuilder.toString(), params.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                Hike hike = new Hike(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PARKING)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_LENGTH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WEATHER)),
                        cursor.isNull(cursor.getColumnIndexOrThrow(COLUMN_HIKERS)) ?
                                null : cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HIKERS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
                );
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return hikeList;
    }
}
