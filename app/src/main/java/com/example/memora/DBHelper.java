package com.example.memora;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Memora.db";
    private static final int DATABASE_VERSION = 2;

    // Entries Table
    private static final String TABLE_ENTRIES = "entries";
    private static final String KEY_ID = "id";
    private static final String KEY_TITLE = "title";
    private static final String KEY_CONTENT = "content";
    private static final String KEY_DATE = "date";
    private static final String KEY_USER_ID = "user_id";

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String KEY_USER_PK_ID = "id";
    private static final String KEY_USER_NAME = "name";
    private static final String KEY_USER_EMAIL = "email";
    private static final String KEY_USER_PASSWORD = "password";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_PK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USER_NAME + " TEXT,"
                + KEY_USER_EMAIL + " TEXT UNIQUE," // Prevents duplicate emails
                + KEY_USER_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_ENTRIES_TABLE = "CREATE TABLE " + TABLE_ENTRIES + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USER_ID + " INTEGER,"
                + KEY_TITLE + " TEXT,"
                + KEY_CONTENT + " TEXT,"
                + KEY_DATE + " TEXT" + ")";
        db.execSQL(CREATE_ENTRIES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENTRIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- User Methods ---
    public boolean addUser(String name, String email, String password) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(KEY_USER_NAME, name);
            values.put(KEY_USER_EMAIL, email);
            values.put(KEY_USER_PASSWORD, password); // Note: In a production app, hash this password.
            return db.insert(TABLE_USERS, null, values) != -1;
        }
    }

    public long checkUser(String email, String password) {
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_USER_PK_ID},
                     KEY_USER_EMAIL + " = ? AND " + KEY_USER_PASSWORD + " = ?",
                     new String[]{email, password}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }
        return -1;
    }

    public User getUser(long userId) {
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_USER_PK_ID, KEY_USER_NAME, KEY_USER_EMAIL},
                     KEY_USER_PK_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return new User(cursor.getLong(0), cursor.getString(1), cursor.getString(2));
            }
        }
        return null;
    }

    public boolean resetPassword(String email, String newPassword) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(KEY_USER_PASSWORD, newPassword);
            int rowsAffected = db.update(TABLE_USERS, values, KEY_USER_EMAIL + " = ?", new String[]{email});
            return rowsAffected == 1;
        }
    }

    // --- Entry Methods ---
    public long addEntry(long userId, String title, String content) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(KEY_USER_ID, userId);
            values.put(KEY_TITLE, title);
            values.put(KEY_CONTENT, content);
            values.put(KEY_DATE, getFormattedDate());
            return db.insert(TABLE_ENTRIES, null, values);
        }
    }

    public Entry getEntry(long entryId) {
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.query(TABLE_ENTRIES, new String[]{KEY_ID, KEY_USER_ID, KEY_TITLE, KEY_CONTENT, KEY_DATE},
                     KEY_ID + "=?", new String[]{String.valueOf(entryId)}, null, null, null)) {
            if (cursor.moveToFirst()) {
                return new Entry(cursor.getLong(0), cursor.getString(2), cursor.getString(3), cursor.getString(4));
            }
        }
        return null;
    }

    public List<Entry> getAllEntries(long userId) {
        List<Entry> entryList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ENTRIES + " WHERE " + KEY_USER_ID + " = ? ORDER BY " + KEY_ID + " DESC";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)})) {
            if (cursor.moveToFirst()) {
                do {
                    entryList.add(new Entry(cursor.getLong(0), cursor.getString(2), cursor.getString(3), cursor.getString(4)));
                } while (cursor.moveToNext());
            }
        }
        return entryList;
    }

    public int updateEntry(long entryId, String title, String content) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            ContentValues values = new ContentValues();
            values.put(KEY_TITLE, title);
            values.put(KEY_CONTENT, content);
            return db.update(TABLE_ENTRIES, values, KEY_ID + " = ?", new String[]{String.valueOf(entryId)});
        }
    }

    public void deleteEntry(long entryId) {
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            db.delete(TABLE_ENTRIES, KEY_ID + " = ?", new String[]{String.valueOf(entryId)});
        }
    }

    // --- Statistics and Insights Methods ---
    public int getEntriesCount(long userId) {
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_ENTRIES + " WHERE " + KEY_USER_ID + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.rawQuery(countQuery, new String[]{String.valueOf(userId)})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getUniqueDaysCount(long userId) {
        String countQuery = "SELECT COUNT(DISTINCT " + KEY_DATE + ") FROM " + TABLE_ENTRIES + " WHERE " + KEY_USER_ID + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.rawQuery(countQuery, new String[]{String.valueOf(userId)})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalWordsCount(long userId) {
        int wordCount = 0;
        for (Entry entry : getAllEntries(userId)) {
            if (entry.getContent() != null && !entry.getContent().isEmpty()) {
                wordCount += entry.getContent().split("\\s+").length;
            }
        }
        return wordCount;
    }

    public int getEntriesThisWeekCount(long userId) {
        int count = 0;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.clear(Calendar.MINUTE);
        cal.clear(Calendar.SECOND);
        cal.clear(Calendar.MILLISECOND);
        Date weekStart = cal.getTime();

        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        for (Entry entry : getAllEntries(userId)) {
            try {
                Date entryDate = dateFormat.parse(entry.getDate());
                if (entryDate != null && !entryDate.before(weekStart)) {
                    count++;
                }
            } catch (ParseException e) {
                Log.e("DBHelper", "Date parsing error", e);
            }
        }
        return count;
    }

    public int getEntriesTodayCount(long userId) {
        String todayDate = getFormattedDate();
        String countQuery = "SELECT COUNT(*) FROM " + TABLE_ENTRIES + " WHERE " + KEY_USER_ID + " = ? AND " + KEY_DATE + " = ?";
        try (SQLiteDatabase db = this.getReadableDatabase();
             Cursor cursor = db.rawQuery(countQuery, new String[]{String.valueOf(userId), todayDate})) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getLongestEntryWordCount(long userId) {
        int maxWords = 0;
        for (Entry entry : getAllEntries(userId)) {
            if (entry.getContent() != null && !entry.getContent().isEmpty()) {
                int currentWords = entry.getContent().split("\\s+").length;
                if (currentWords > maxWords) {
                    maxWords = currentWords;
                }
            }
        }
        return maxWords;
    }

    public int getAverageWordsPerEntry(long userId) {
        int entryCount = getEntriesCount(userId);
        if (entryCount == 0) return 0;
        return getTotalWordsCount(userId) / entryCount;
    }

    public String getMostFrequentDay(long userId) {
        List<Entry> allEntries = getAllEntries(userId);
        if (allEntries.isEmpty()) return "N/A";

        Map<String, Integer> dayCounts = new HashMap<>();
        SimpleDateFormat parser = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        SimpleDateFormat formatter = new SimpleDateFormat("EEEE", Locale.US);

        for (Entry entry : allEntries) {
            try {
                Date date = parser.parse(entry.getDate());
                if (date != null) {
                    String dayOfWeek = formatter.format(date);
                    dayCounts.put(dayOfWeek, dayCounts.getOrDefault(dayOfWeek, 0) + 1);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }

        if (dayCounts.isEmpty()) return "N/A";

        String mostFrequentDay = "";
        int maxCount = -1;
        for (Map.Entry<String, Integer> mapEntry : dayCounts.entrySet()) {
            if (mapEntry.getValue() > maxCount) {
                maxCount = mapEntry.getValue();
                mostFrequentDay = mapEntry.getKey();
            }
        }
        return mostFrequentDay;
    }

    // --- Private Helper ---
    private String getFormattedDate() {
        return new SimpleDateFormat("MMM dd, yyyy", Locale.US).format(new Date());
    }
}