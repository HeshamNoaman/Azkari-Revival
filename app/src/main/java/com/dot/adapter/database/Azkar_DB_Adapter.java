package com.dot.adapter.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.dot.azkari.R;
import com.dot.azkari.Utils;
import com.dot.constants.ApplicationConstants;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes.dex */
public class Azkar_DB_Adapter {
    private static final String CATEGORIES_SCHEMA = "CREATE TABLE CATEGORIES ( CAT_ID INTEGER PRIMARY KEY , CAT_NAME TEXT  , CAT_TYPE INTEGER  , CAT_IS_USER_DEFINED INTEGER  , CAT_COUNT INTEGER  , CAT_TIME TEXT  , LAN_ID INTEGER  , CAT_ICON TEXT   );";
    private static final String CATEGORIES_TABLE = "CATEGORIES";
    private static final String DATABASE_NAME = "AZKAR_DB";
    private static final int DATABASE_VERSION = 3;
    private static final String LANGUAGES_SCHEMA = "CREATE TABLE LANGUAGES  ( LAN_ID INTEGER PRIMARY KEY , LAN_NAME TEXT  ,LAN_LOCALE TEXT, LAN_DIR TEXT  );";
    private static final String LANGUAGES_TABLE = "LANGUAGES";
    private static final String PRAYERS_SCHEMA = "CREATE TABLE PRAYERS    ( PRA_ID INTEGER PRIMARY KEY , CAT_ID INTEGER  , PRA_TEXT TEXT  , PRA_PREFE TEXT  , PRA_REPETITION INTEGER  , PRA_ORDER INTEGER  , LAN_ID INTEGER , PRA_AUD TEXT );";
    private static final String PRAYERS_TABLE = "PRAYERS";
    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();
    private static SQLiteDatabase azkarDB;
    private static Azkar_DB_Factory azkarFactory;

    private Azkar_DB_Adapter() {
    }

    public static void runAsync(Runnable task) {
        if (task != null) {
            DB_EXECUTOR.execute(task);
        }
    }

    public static synchronized void Init(Context ctx) {
        if (azkarFactory == null && ctx != null) {
            azkarFactory = new Azkar_DB_Factory(ctx.getApplicationContext());
        }
    }

    public static synchronized void open() throws SQLException {
        if (azkarFactory == null) {
            throw new IllegalStateException("Azkar_DB_Adapter.Init() must be called before open()");
        }
        if (azkarDB == null || !azkarDB.isOpen()) {
            azkarDB = azkarFactory.getWritableDatabase();
        }
    }

    public static void close() {
        // Keep the singleton SQLiteOpenHelper connection open for the process lifetime
        // so background widget writes and active Activity cursors never close each other.
    }

    public static Cursor select_language_information_by_languageID(int languageID) {
        open();
        return azkarDB.rawQuery(
                "SELECT LAN_LOCALE, LAN_DIR FROM LANGUAGES WHERE LAN_ID = ?",
                new String[]{String.valueOf(languageID)});
    }

    public static Cursor selectCategoryLog() {
        open();
        return azkarDB.rawQuery(
                "SELECT CAT_ID AS _id, CAT_NAME, CAT_COUNT, CAT_TIME, CAT_TYPE FROM CATEGORIES WHERE LAN_ID = ? ORDER BY CAT_TYPE ASC",
                new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID)});
    }

    public static Cursor select_categories() {
        open();
        return azkarDB.rawQuery(
                "SELECT CAT_ID AS _id, CAT_NAME, CAT_ICON FROM CATEGORIES WHERE CAT_TYPE = 'A' AND LAN_ID = ?",
                new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID)});
    }

    public static Cursor select_prayers_by_catid(String categoryId) {
        open();
        return azkarDB.rawQuery(
                "SELECT PRA_ID, PRA_TEXT, PRA_REPETITION, PRA_PREFE, PRA_AUD FROM PRAYERS WHERE LAN_ID = ? AND CAT_ID = ? ORDER BY PRA_ORDER ASC",
                new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID), String.valueOf(categoryId)});
    }

    public static int select_prayers_repetition_count(String categoryId) {
        open();
        Cursor tmp_cursor = null;
        int count = 0;
        try {
            tmp_cursor = azkarDB.rawQuery(
                    "SELECT COUNT(PRA_ID) FROM PRAYERS WHERE LAN_ID = ? AND CAT_ID = ?",
                    new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID), String.valueOf(categoryId)});
            if (tmp_cursor != null && tmp_cursor.moveToFirst()) {
                count = tmp_cursor.getInt(0);
            }
        } finally {
            if (tmp_cursor != null) {
                tmp_cursor.close();
            }
        }
        return count;
    }

    public static String select_prayer_prefer_by_prayerId(String prayerID) {
        open();
        Cursor tmp_cursor = null;
        String txt = XmlPullParser.NO_NAMESPACE;
        try {
            tmp_cursor = azkarDB.rawQuery(
                    "SELECT PRA_PREFE FROM PRAYERS WHERE LAN_ID = ? AND PRA_ID = ?",
                    new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID), String.valueOf(prayerID)});
            if (tmp_cursor != null && tmp_cursor.moveToFirst()) {
                String value = tmp_cursor.getString(0);
                txt = value != null ? value : XmlPullParser.NO_NAMESPACE;
            }
        } finally {
            if (tmp_cursor != null) {
                tmp_cursor.close();
            }
        }
        return txt;
    }

    public static int select_prayers_repetition_sum(String categoryId) {
        open();
        Cursor tmp_cursor = null;
        int sum = 0;
        try {
            tmp_cursor = azkarDB.rawQuery(
                    "SELECT SUM(PRA_REPETITION) FROM PRAYERS WHERE LAN_ID = ? AND CAT_ID = ?",
                    new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID), String.valueOf(categoryId)});
            if (tmp_cursor != null && tmp_cursor.moveToFirst() && !tmp_cursor.isNull(0)) {
                sum = tmp_cursor.getInt(0);
            }
        } finally {
            if (tmp_cursor != null) {
                tmp_cursor.close();
            }
        }
        return sum;
    }

    public static void increment_Categories_Count_Time(String timeIncrementInSeconds, String catID) {
        increment_Categories_Count_Time("1", timeIncrementInSeconds, catID);
    }

    public static void increment_Categories_Count_Time(String count, String timeIncrementInSeconds, String catID) {
        open();
        int countDelta = parseIntSafe(count, 0);
        int timeDelta = parseIntSafe(timeIncrementInSeconds, 0);
        int id = parseIntSafe(catID, -1);
        if (countDelta <= 0 || id <= 0) {
            return;
        }
        azkarDB.execSQL(
                "UPDATE CATEGORIES SET CAT_COUNT = CAT_COUNT + ?, CAT_TIME = CAT_TIME + ? WHERE CAT_ID = ?",
                new Object[]{Integer.valueOf(countDelta), Integer.valueOf(Math.max(0, timeDelta)), Integer.valueOf(id)});
    }

    private static int parseIntSafe(String raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static void insert_Tasbeeh_Categories(String name, String time, String icon, int count, int isUserDefined) {
        open();
        ContentValues values = new ContentValues();
        values.put("CAT_NAME", name != null ? name : "");
        values.put("CAT_TYPE", "T");
        values.put("CAT_IS_USER_DEFINED", Integer.valueOf(isUserDefined));
        values.put("CAT_COUNT", Integer.valueOf(count));
        values.put("CAT_TIME", time != null ? time : "0");
        values.put("LAN_ID", Integer.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID));
        values.put("CAT_ICON", icon != null ? icon : "");
        azkarDB.insert(CATEGORIES_TABLE, null, values);
    }

    public static Cursor select_Language() {
        open();
        return azkarDB.rawQuery("SELECT * FROM LANGUAGES", null);
    }

    public static Cursor select_tasbeehName_Categories(int id) {
        open();
        return azkarDB.rawQuery(
                "SELECT CAT_NAME FROM " + CATEGORIES_TABLE + " WHERE CAT_ID = ? AND LAN_ID = ?",
                new String[]{String.valueOf(id), String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID)});
    }

    public static Cursor select_tasbeehCount_Categories(int id) {
        open();
        return azkarDB.rawQuery(
                "SELECT CAT_COUNT FROM " + CATEGORIES_TABLE + " WHERE CAT_ID = ? AND LAN_ID = ?",
                new String[]{String.valueOf(id), String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID)});
    }

    public static Cursor select_tasbeehTime_Categories(int id) {
        open();
        return azkarDB.rawQuery(
                "SELECT CAT_TIME FROM " + CATEGORIES_TABLE + " WHERE CAT_ID = ? AND LAN_ID = ?",
                new String[]{String.valueOf(id), String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID)});
    }

    public static void update_Categories_CountAndTime(int id, int count, String time) {
        open();
        ContentValues values = new ContentValues();
        values.put("CAT_COUNT", Integer.valueOf(count));
        values.put("CAT_TIME", time != null ? time : "0");
        azkarDB.update(CATEGORIES_TABLE, values, "CAT_ID = ?", new String[]{String.valueOf(id)});
    }

    public static Cursor select_ifUserDefined_Categories(int id) {
        open();
        return azkarDB.rawQuery(
                "SELECT CAT_IS_USER_DEFINED FROM " + CATEGORIES_TABLE + " WHERE CAT_ID = ? AND LAN_ID = ?",
                new String[]{String.valueOf(id), String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID)});
    }

    public static Cursor selectAll_Tasabeeh_Categories() {
        open();
        return azkarDB.rawQuery(
                "SELECT CAT_ID AS _id, CAT_NAME, CAT_IS_USER_DEFINED, CAT_ICON FROM " + CATEGORIES_TABLE + " WHERE CAT_TYPE = 'T' AND LAN_ID = ?",
                new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID)});
    }

    public static void delete_Tasbeeh_Categories(int id) {
        open();
        azkarDB.delete(CATEGORIES_TABLE, "CAT_ID = ?", new String[]{String.valueOf(id)});
    }

    public static void reset_Categories_TimeAndCount(int id) {
        open();
        ContentValues values = new ContentValues();
        values.put("CAT_COUNT", Integer.valueOf(0));
        values.put("CAT_TIME", Integer.valueOf(0));
        azkarDB.update(
                CATEGORIES_TABLE,
                values,
                "LAN_ID = ? AND CAT_ID = ?",
                new String[]{String.valueOf(ApplicationConstants.APPLICATION_LANGUAGE_ID), String.valueOf(id)});
    }

    public static void reset_all_scores() {
        open();
        ContentValues values = new ContentValues();
        values.put("CAT_COUNT", Integer.valueOf(0));
        values.put("CAT_TIME", Integer.valueOf(0));
        azkarDB.update(CATEGORIES_TABLE, values, null, null);
    }

    private static class Azkar_DB_Factory extends SQLiteOpenHelper {
        private final Context appContext;

        Azkar_DB_Factory(Context context) {
            super(context.getApplicationContext(), Azkar_DB_Adapter.DATABASE_NAME, (SQLiteDatabase.CursorFactory) null, 3);
            this.appContext = context.getApplicationContext();
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(Azkar_DB_Adapter.LANGUAGES_SCHEMA);
            db.execSQL(Azkar_DB_Adapter.CATEGORIES_SCHEMA);
            db.execSQL(Azkar_DB_Adapter.PRAYERS_SCHEMA);
            db.execSQL("INSERT INTO LANGUAGES (LAN_NAME,LAN_LOCALE,LAN_DIR) VALUES ('Arabic','ar','RTL')");
            db.execSQL("INSERT INTO LANGUAGES (LAN_NAME,LAN_LOCALE,LAN_DIR) VALUES ('English','en','LTR')");
            String[] data = this.appContext.getResources().getStringArray(R.array.arr_fillData);
            for (String str : data) {
                try {
                    db.execSQL(str);
                } catch (SQLException e) {
                    Utils.AzkariLog("SQLException", e.getMessage());
                } catch (IllegalArgumentException e2) {
                    Utils.AzkariLog("exception", String.valueOf(str) + "**" + e2.getMessage());
                }
            }
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS PRAYERS");
            db.execSQL("DROP TABLE IF EXISTS CATEGORIES");
            db.execSQL("DROP TABLE IF EXISTS LANGUAGES");
            onCreate(db);
        }
    }

    public static String select_category_name_by_category_ID(String catID) {
        open();
        Cursor tmp_cursor = null;
        String txt = XmlPullParser.NO_NAMESPACE;
        try {
            tmp_cursor = azkarDB.rawQuery(
                    "SELECT CAT_NAME FROM CATEGORIES WHERE CAT_ID = ?",
                    new String[]{String.valueOf(catID)});
            if (tmp_cursor != null && tmp_cursor.moveToFirst()) {
                String value = tmp_cursor.getString(0);
                txt = value != null ? value : XmlPullParser.NO_NAMESPACE;
            }
        } finally {
            if (tmp_cursor != null) {
                tmp_cursor.close();
            }
        }
        return txt;
    }

    public static Cursor selectAll_Lanaguages() {
        open();
        return azkarDB.rawQuery("SELECT * FROM " + LANGUAGES_TABLE, null);
    }
}
