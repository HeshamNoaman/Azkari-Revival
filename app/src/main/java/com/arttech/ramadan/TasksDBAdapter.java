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
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public class TasksDBAdapter extends SQLiteOpenHelper {
    public static class CategoryProgress {
        public int percent;
        public int startedCount;
        public int totalCount;
    }

    private static final String DB_NAME = "RamadanTasks.db";
    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();
    private static TasksDBAdapter mTasksDBAdapter = null;
    private final String TAG;

    public static void runAsync(Runnable task) {
        if (task != null) {
            DB_EXECUTOR.execute(task);
        }
    }

    public void copyDataBase(Context Ctx) {
        File dbFile = Ctx.getDatabasePath(DB_NAME);
        if (!dbFile.exists() || dbFile.length() == 0L) {
            File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            File tmpFile = new File(parentDir, DB_NAME + ".tmp");
            try (InputStream myInput = Ctx.getAssets().open(DB_NAME);
                 OutputStream myOutput = new FileOutputStream(tmpFile)) {
                byte[] buffer = new byte[4096];
                int length;
                while ((length = myInput.read(buffer)) > 0) {
                    myOutput.write(buffer, 0, length);
                }
                myOutput.flush();
                if (!tmpFile.renameTo(dbFile)) {
                    throw new IOException("Failed to rename temp database file");
                }
                Log.i("Database", "New database has been copied to device!");
            } catch (IOException e) {
                if (tmpFile.exists()) {
                    tmpFile.delete();
                }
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
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            try {
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_dtp_day_task ON DailyTasksProgress(Day, TaskID)");
            } catch (Exception e) {
                Log.w(this.TAG, "Could not create DailyTasksProgress index", e);
            }
        }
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
                    int TypeID = mCur.getInt(mCur.getColumnIndexOrThrow("TypeID"));
                    String TextAr = mCur.getString(mCur.getColumnIndexOrThrow("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndexOrThrow("TextEn"));
                    String Icon = mCur.getString(mCur.getColumnIndexOrThrow("Icon"));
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
                    int TypeID = mCur.getInt(mCur.getColumnIndexOrThrow("TypeID"));
                    int TaskID = mCur.getInt(mCur.getColumnIndexOrThrow("TaskID"));
                    int Weight = mCur.getInt(mCur.getColumnIndexOrThrow("Weight"));
                    String TextAr = mCur.getString(mCur.getColumnIndexOrThrow("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndexOrThrow("TextEn"));
                    String OptionAr = mCur.getString(mCur.getColumnIndexOrThrow("OptionAr"));
                    String OptionEn = mCur.getString(mCur.getColumnIndexOrThrow("OptionEn"));
                    Boolean isNumeric = Boolean.valueOf(mCur.getInt(mCur.getColumnIndexOrThrow("isNumeric")) != 0);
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
        String sql = "SELECT TypeID,TextAr,TextEn,isNumeric,TaskID,Weight,OptionAr,OptionEn FROM Tasks WHERE TypeID = ?";
        Cursor mCur = null;
        try {
            mCur = db.rawQuery(sql, new String[]{String.valueOf(TypeID)});
            if (mCur != null && mCur.moveToFirst()) {
                do {
                    int TypeID2 = mCur.getInt(mCur.getColumnIndexOrThrow("TypeID"));
                    int TaskID = mCur.getInt(mCur.getColumnIndexOrThrow("TaskID"));
                    int Weight = mCur.getInt(mCur.getColumnIndexOrThrow("Weight"));
                    String TextAr = mCur.getString(mCur.getColumnIndexOrThrow("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndexOrThrow("TextEn"));
                    String OptionAr = mCur.getString(mCur.getColumnIndexOrThrow("OptionAr"));
                    String OptionEn = mCur.getString(mCur.getColumnIndexOrThrow("OptionEn"));
                    Boolean isNumeric = Boolean.valueOf(mCur.getInt(mCur.getColumnIndexOrThrow("isNumeric")) != 0);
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
        String sql = "SELECT TypeID,TextAr,TextEn,isNumeric,tasks.TaskID,Weight,OptionAr,OptionEn,Day,WeightAnswer,DailyTaskID,CalculatedWeight FROM Tasks INNER JOIN dailytasksprogress ON tasks.taskid = dailytasksprogress.taskid WHERE day = ? AND Tasks.TypeID = ?";
        Cursor mCur = null;
        try {
            mCur = db.rawQuery(sql, new String[]{String.valueOf(Day), String.valueOf(TypeID)});
            if (mCur != null && mCur.moveToFirst()) {
                do {
                    int TypeID2 = mCur.getInt(mCur.getColumnIndexOrThrow("TypeID"));
                    int TaskID = mCur.getInt(mCur.getColumnIndexOrThrow("TaskID"));
                    int Weight = mCur.getInt(mCur.getColumnIndexOrThrow("Weight"));
                    String TextAr = mCur.getString(mCur.getColumnIndexOrThrow("TextAr"));
                    String TextEn = mCur.getString(mCur.getColumnIndexOrThrow("TextEn"));
                    String OptionAr = mCur.getString(mCur.getColumnIndexOrThrow("OptionAr"));
                    String OptionEn = mCur.getString(mCur.getColumnIndexOrThrow("OptionEn"));
                    Boolean isNumeric = Boolean.valueOf(mCur.getInt(mCur.getColumnIndexOrThrow("isNumeric")) != 0);
                    int day = mCur.getInt(mCur.getColumnIndexOrThrow("Day"));
                    int answerweight = mCur.getInt(mCur.getColumnIndexOrThrow("WeightAnswer"));
                    int CalculatedWeight = mCur.getInt(mCur.getColumnIndexOrThrow("CalculatedWeight"));
                    int DailyTaskID = mCur.getInt(mCur.getColumnIndexOrThrow("DailyTaskID"));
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
            cursor = db.rawQuery(
                    "SELECT SUM(CalculatedWeight) FROM DailyTasksProgress WHERE day = ?",
                    new String[]{String.valueOf(master.getID())});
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
            cursor = db.rawQuery(
                    "SELECT COUNT(*) FROM DailyTasksProgress WHERE day = ?",
                    new String[]{String.valueOf(master.getID())});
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
                    int ID = mCur.getInt(mCur.getColumnIndexOrThrow("ID"));
                    String NameAr = mCur.getString(mCur.getColumnIndexOrThrow("NameAr"));
                    String NameEn = mCur.getString(mCur.getColumnIndexOrThrow("NameEn"));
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

    /**
     * Computes an individual task's completion percentage (0..100) from a raw string answer value.
     */
    public static int computeTaskPercent(Task task, String rawValue) {
        int parsed = 0;
        if (rawValue != null) {
            String trimmed = rawValue.trim();
            if (!trimmed.isEmpty()) {
                try {
                    parsed = Integer.parseInt(trimmed);
                } catch (NumberFormatException ignored) {
                    parsed = 0;
                }
            }
        }
        return computeTaskPercent(task, parsed);
    }

    /**
     * Computes an individual task's completion percentage (0..100), including partial dropdown progress.
     */
    public static int computeTaskPercent(Task task, int weightAnswer) {
        if (task == null || weightAnswer <= 0) {
            return 0;
        }
        boolean isNumeric = task.getIsNumeric() != null && task.getIsNumeric().booleanValue();
        if (isNumeric) {
            return weightAnswer > 0 ? 100 : 0;
        }
        String[] options = task.getOption();
        if (options != null && options.length >= 2) {
            int maxIndex = options.length - 1;
            int clamped = Math.max(0, Math.min(maxIndex, weightAnswer));
            return Math.round((clamped * 100.0f) / maxIndex);
        }
        return weightAnswer > 0 ? 100 : 0;
    }

    /**
     * Computes weighted CategoryProgress (0..100) from an in-memory list of DailyTask items.
     */
    public static CategoryProgress computeCategoryProgress(List<DailyTask> dailyTasks) {
        CategoryProgress cp = new CategoryProgress();
        if (dailyTasks == null || dailyTasks.isEmpty()) {
            return cp;
        }
        long weightedSum = 0L;
        long weightSum = 0L;
        long simpleSum = 0L;
        for (DailyTask dTask : dailyTasks) {
            if (dTask == null || dTask.getTask() == null) {
                continue;
            }
            Task task = dTask.getTask();
            int taskPercent = computeTaskPercent(task, dTask.getWeightAnswer());
            cp.totalCount++;
            if (taskPercent > 0) {
                cp.startedCount++;
            }
            int weight = task.getWeight();
            if (weight > 0) {
                weightedSum += (long) taskPercent * weight;
                weightSum += weight;
            }
            simpleSum += taskPercent;
        }
        if (cp.totalCount > 0) {
            int pct = weightSum > 0
                    ? Math.round((float) weightedSum / (float) weightSum)
                    : Math.round((float) simpleSum / (float) cp.totalCount);
            pct = Math.max(0, Math.min(100, pct));
            if (pct == 0 && cp.startedCount > 0) {
                pct = 1;
            }
            cp.percent = pct;
        }
        return cp;
    }

    /**
     * Batch-loads per-category progress (including partial dropdown progress) for a single Ramadan day.
     */
    public Map<Integer, CategoryProgress> getCategoryProgressForDay(int dayId) {
        Map<Integer, CategoryProgress> result = new HashMap<>();
        Map<Integer, long[]> accum = new HashMap<>(); // [0]=weightedSum, [1]=weightSum, [2]=simpleSum
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT t.TypeID, t.Weight, t.isNumeric, t.OptionAr, t.OptionEn, COALESCE(p.WeightAnswer, 0) "
                            + "FROM Tasks t "
                            + "LEFT JOIN DailyTasksProgress p ON t.TaskID = p.TaskID AND p.Day = ?",
                    new String[]{String.valueOf(dayId)});
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int typeId = cursor.getInt(0);
                    int weight = cursor.getInt(1);
                    boolean isNumeric = cursor.getInt(2) != 0;
                    String optionAr = cursor.getString(3);
                    String optionEn = cursor.getString(4);
                    int weightAnswer = cursor.getInt(5);

                    Task task = new Task();
                    task.setTypeID(typeId);
                    task.setWeight(weight);
                    task.setIsNumeric(Boolean.valueOf(isNumeric));
                    task.setOptionAr(optionAr);
                    task.setOptionEn(optionEn);

                    int taskPercent = computeTaskPercent(task, weightAnswer);

                    Integer key = Integer.valueOf(typeId);
                    CategoryProgress cp = result.get(key);
                    long[] sums = accum.get(key);
                    if (cp == null) {
                        cp = new CategoryProgress();
                        result.put(key, cp);
                    }
                    if (sums == null) {
                        sums = new long[3];
                        accum.put(key, sums);
                    }

                    cp.totalCount++;
                    if (taskPercent > 0) {
                        cp.startedCount++;
                    }
                    if (weight > 0) {
                        sums[0] += (long) taskPercent * weight;
                        sums[1] += weight;
                    }
                    sums[2] += taskPercent;
                } while (cursor.moveToNext());
            }

            for (Map.Entry<Integer, CategoryProgress> entry : result.entrySet()) {
                CategoryProgress cp = entry.getValue();
                long[] sums = accum.get(entry.getKey());
                if (cp.totalCount > 0 && sums != null) {
                    int pct = sums[1] > 0
                            ? Math.round((float) sums[0] / (float) sums[1])
                            : Math.round((float) sums[2] / (float) cp.totalCount);
                    pct = Math.max(0, Math.min(100, pct));
                    if (pct == 0 && cp.startedCount > 0) {
                        pct = 1;
                    }
                    cp.percent = pct;
                }
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to load category progress for day " + dayId, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return result;
    }

    /**
     * Loads overall day progress percentage (0..100), matching getAllDaysProgress().
     */
    public int getDayProgressPercent(int dayId) {
        int rawSum = 0;
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT COALESCE(SUM(CalculatedWeight), 0) FROM DailyTasksProgress WHERE Day = ?",
                    new String[]{String.valueOf(dayId)});
            if (cursor != null && cursor.moveToFirst()) {
                rawSum = cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to load day progress percent for day " + dayId, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return Math.max(0, Math.min(100, (int) (rawSum / 10.0f)));
    }

    public Day getDayById(int dayId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT ID, NameAr, NameEn FROM Days WHERE ID = ?",
                    new String[]{String.valueOf(dayId)});
            if (cursor != null && cursor.moveToFirst()) {
                Day day = new Day();
                day.setID(cursor.getInt(0));
                day.setNameAr(cursor.getString(1));
                day.setNameEn(cursor.getString(2));
                return day;
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to load day " + dayId, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public TaskType getTaskTypeById(int typeId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT TypeID, TextAr, TextEn, Icon FROM TaskTypes WHERE TypeID = ?",
                    new String[]{String.valueOf(typeId)});
            if (cursor != null && cursor.moveToFirst()) {
                TaskType tType = new TaskType();
                tType.setID(cursor.getInt(0));
                tType.setTextAr(cursor.getString(1));
                tType.setTextEn(cursor.getString(2));
                tType.setIconName(cursor.getString(3));
                return tType;
            }
        } catch (Exception e) {
            Log.e(this.TAG, "Failed to load task type " + typeId, e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }
}
