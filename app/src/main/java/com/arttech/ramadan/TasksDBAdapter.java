package com.arttech.ramadan;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class TasksDBAdapter extends SQLiteOpenHelper {
    private static final String DB_NAME = "RamadanTasks.db";
    private static final String DB_PATH = "/data/data/com.dot.azkari/databases/";
    private static TasksDBAdapter mTasksDBAdapter = null;
    private final String TAG;

    public void copyDataBase(Context Ctx) {
        File dbFile = Ctx.getDatabasePath(DB_NAME);
        if (!dbFile.exists()) {
            File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            try (InputStream myInput = Ctx.getAssets().open(DB_NAME);
                 OutputStream myOutput = new FileOutputStream(dbFile)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = myInput.read(buffer)) > 0) {
                    myOutput.write(buffer, 0, length);
                }
                myOutput.flush();
                Log.i("Database", "New database has been copied to device!");
            } catch (IOException e) {
                Log.e("Database", "Failed to copy database: " + e.getMessage(), e);
            }
        }
    }

    public TasksDBAdapter(Context context) {
        super(context, DB_NAME, (SQLiteDatabase.CursorFactory) null, 1);
        this.TAG = "Tasks Db Adapter";
    }

    public static synchronized TasksDBAdapter getInstance(Context ctx) {
        if (mTasksDBAdapter == null) {
            mTasksDBAdapter = new TasksDBAdapter(ctx.getApplicationContext());
            mTasksDBAdapter.copyDataBase(ctx.getApplicationContext());
        }
        return mTasksDBAdapter;
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase db) {
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public synchronized SQLiteDatabase getWritableDatabase() {
        return super.getWritableDatabase();
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public synchronized SQLiteDatabase getReadableDatabase() {
        return super.getReadableDatabase();
    }

    public ArrayList<TaskType> getTaskTypes() {
        ArrayList<TaskType> list_items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor mCur = null;
        try {
            mCur = db.rawQuery("SELECT TypeID,TextAr,TextEn,Icon  FROM TaskTypes", null);
            if (mCur != null && mCur.moveToFirst()) {
                do {
                    int TypeID = mCur.getInt(mCur.getColumnIndex("TypeID"));
                    String TextAr = mCur.getString(mCur.getColumnIndex("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndex("TextEn"));
                    String Icon = mCur.getString(mCur.getColumnIndex("Icon"));
                    TaskType tType = new TaskType();
                    tType.setID(TypeID);
                    tType.setTextAr(TextAr);
                    tType.setTextEn(TextEn);
                    tType.setIconName(Icon);
                    list_items.add(tType);
                } while (mCur.moveToNext());
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Table Not Found", e);
        } finally {
            if (mCur != null) {
                mCur.close();
            }
        }
        return list_items;
    }

    public ArrayList<Task> getTasks() {
        ArrayList<Task> list_items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor mCur = null;
        try {
            mCur = db.rawQuery("SELECT TypeID,TextAr,TextEn,isNumeric,TaskID ,Weight,OptionAr,OptionEn  FROM Tasks   ", null);
            if (mCur != null && mCur.moveToFirst()) {
                do {
                    int TypeID = mCur.getInt(mCur.getColumnIndex("TypeID"));
                    int TaskID = mCur.getInt(mCur.getColumnIndex("TaskID"));
                    int Weight = mCur.getInt(mCur.getColumnIndex("Weight"));
                    String TextAr = mCur.getString(mCur.getColumnIndex("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndex("TextEn"));
                    String OptionAr = mCur.getString(mCur.getColumnIndex("OptionAr"));
                    String OptionEn = mCur.getString(mCur.getColumnIndex("OptionEn"));
                    Boolean isNumeric = Boolean.valueOf(mCur.getInt(mCur.getColumnIndex("isNumeric")) != 0);
                    Task task = new Task();
                    task.setTaskID(TaskID);
                    task.setTypeID(TypeID);
                    task.setTextAr(TextAr);
                    task.setTextEn(TextEn);
                    task.setIsNumeric(isNumeric);
                    task.setWeight(Weight);
                    task.setOptionAr(OptionAr);
                    task.setOptionEn(OptionEn);
                    list_items.add(task);
                } while (mCur.moveToNext());
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Table Not Found", e);
        } finally {
            if (mCur != null) {
                mCur.close();
            }
        }
        return list_items;
    }

    public ArrayList<Task> getTasks(int TypeID) {
        ArrayList<Task> list_items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT TypeID,TextAr,TextEn,isNumeric,TaskID ,Weight,OptionAr,OptionEn  FROM Tasks Where TypeID =" + TypeID;
        Cursor mCur = null;
        try {
            mCur = db.rawQuery(sql, null);
            if (mCur != null && mCur.moveToFirst()) {
                do {
                    int TypeID2 = mCur.getInt(mCur.getColumnIndex("TypeID"));
                    int TaskID = mCur.getInt(mCur.getColumnIndex("TaskID"));
                    int Weight = mCur.getInt(mCur.getColumnIndex("Weight"));
                    String TextAr = mCur.getString(mCur.getColumnIndex("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndex("TextEn"));
                    String OptionAr = mCur.getString(mCur.getColumnIndex("OptionAr"));
                    String OptionEn = mCur.getString(mCur.getColumnIndex("OptionEn"));
                    Boolean isNumeric = Boolean.valueOf(mCur.getInt(mCur.getColumnIndex("isNumeric")) != 0);
                    Task task = new Task();
                    task.setTaskID(TaskID);
                    task.setTypeID(TypeID2);
                    task.setTextAr(TextAr);
                    task.setTextEn(TextEn);
                    task.setIsNumeric(isNumeric);
                    task.setWeight(Weight);
                    task.setOptionAr(OptionAr);
                    task.setOptionEn(OptionEn);
                    list_items.add(task);
                } while (mCur.moveToNext());
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Table Not Found", e);
        } finally {
            if (mCur != null) {
                mCur.close();
            }
        }
        return list_items;
    }

    public ArrayList<DailyTask> getDailyTasks(int TypeID, int Day) {
        ArrayList<DailyTask> list_items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT TypeID,TextAr,TextEn,isNumeric,tasks.TaskID ,Weight,OptionAr,OptionEn,Day,WeightAnswer,DailyTaskID,CalculatedWeight  FROM Tasks  inner join dailytasksprogress on tasks.taskid = dailytasksprogress.taskid   Where day  = " + Day + " and Tasks.TypeID =" + TypeID;
        Cursor mCur = null;
        try {
            mCur = db.rawQuery(sql, null);
            if (mCur != null && mCur.moveToFirst()) {
                do {
                    int TypeID2 = mCur.getInt(mCur.getColumnIndex("TypeID"));
                    int TaskID = mCur.getInt(mCur.getColumnIndex("TaskID"));
                    int Weight = mCur.getInt(mCur.getColumnIndex("Weight"));
                    String TextAr = mCur.getString(mCur.getColumnIndex("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndex("TextEn"));
                    String OptionAr = mCur.getString(mCur.getColumnIndex("OptionAr"));
                    String OptionEn = mCur.getString(mCur.getColumnIndex("OptionEn"));
                    Boolean isNumeric = Boolean.valueOf(mCur.getInt(mCur.getColumnIndex("isNumeric")) != 0);
                    int day = mCur.getInt(mCur.getColumnIndex("Day"));
                    int answerweight = mCur.getInt(mCur.getColumnIndex("WeightAnswer"));
                    int CalculatedWeight = mCur.getInt(mCur.getColumnIndex("CalculatedWeight"));
                    int DailyTaskID = mCur.getInt(mCur.getColumnIndex("DailyTaskID"));
                    Task task = new Task();
                    task.setTaskID(TaskID);
                    task.setTypeID(TypeID2);
                    task.setTextAr(TextAr);
                    task.setTextEn(TextEn);
                    task.setIsNumeric(isNumeric);
                    task.setWeight(Weight);
                    task.setOptionAr(OptionAr);
                    task.setOptionEn(OptionEn);
                    DailyTask dTask = new DailyTask();
                    dTask.setDailyTaskID(DailyTaskID);
                    dTask.setCalculatedWeight(CalculatedWeight);
                    dTask.setWeightAnswer(answerweight);
                    dTask.setTask(task);
                    dTask.setDay(day);
                    list_items.add(dTask);
                } while (mCur.moveToNext());
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Table Not Found", e);
        } finally {
            if (mCur != null) {
                mCur.close();
            }
        }
        return list_items;
    }

    public void InsertRows(int day) {
        ArrayList<Task> list = getTasks();
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (Task task : list) {
                db.execSQL(
                        "INSERT INTO DailyTasksProgress (day, TaskID, WeightAnswer, CalculatedWeight) VALUES (?, ?, 0, 0)",
                        new Object[]{Integer.valueOf(day), Integer.valueOf(task.getTaskID())});
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to insert daily task rows", e);
        } finally {
            db.endTransaction();
        }
    }

    public void UpdateDailyTask(DailyTask dailyTask) {
        SQLiteDatabase db = getWritableDatabase();
        int cal = dailyTask.getTask().getWeight() * dailyTask.getWeightAnswer();
        db.execSQL(
                "UPDATE DailyTasksProgress SET WeightAnswer = ?, CalculatedWeight = ? WHERE DailyTaskID = ?",
                new Object[]{
                        Integer.valueOf(dailyTask.getWeightAnswer()),
                        Integer.valueOf(cal),
                        Integer.valueOf(dailyTask.getDailyTaskID())
                });
    }

    /**
     * Batch-loads all days' progress percentages (clamped to [0, 100]) in a single SQLite query.
     */
    public Map<Integer, Integer> getAllDaysProgress() {
        Map<Integer, Integer> progressByDay = new HashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT Day, SUM(CalculatedWeight) FROM DailyTasksProgress GROUP BY Day",
                    null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int dayId = cursor.getInt(0);
                    int rawSum = cursor.getInt(1);
                    int percentage = Math.max(0, Math.min(100, (int) (rawSum / 10.0f)));
                    progressByDay.put(Integer.valueOf(dayId), Integer.valueOf(percentage));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to load all days progress", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return progressByDay;
    }

    public int GetDayProgress(Day master) {
        int sum = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("Select Sum (CalculatedWeight) from DailyTasksProgress where day =" + master.getID(), null);
            if (cursor != null && cursor.moveToFirst()) {
                sum = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to query day progress", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return sum;
    }

    public int GetNumOfRows(Day master) {
        int sum = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("Select Count (*) from DailyTasksProgress where day =" + master.getID(), null);
            if (cursor != null && cursor.moveToFirst()) {
                sum = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to count day rows", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return sum;
    }

    public ArrayList<Day> getDays() {
        ArrayList<Day> list_items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor mCur = null;
        try {
            mCur = db.rawQuery("SELECT NameAr,NameEn,ID  FROM Days  ", null);
            if (mCur != null && mCur.moveToFirst()) {
                do {
                    int ID = mCur.getInt(mCur.getColumnIndex("ID"));
                    String NameAr = mCur.getString(mCur.getColumnIndex("NameAr"));
                    String NameEn = mCur.getString(mCur.getColumnIndex("NameEn"));
                    Day day = new Day();
                    day.setID(ID);
                    day.setNameAr(NameAr);
                    day.setNameEn(NameEn);
                    list_items.add(day);
                } while (mCur.moveToNext());
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Table Not Found", e);
        } finally {
            if (mCur != null) {
                mCur.close();
            }
        }
        return list_items;
    }
}
