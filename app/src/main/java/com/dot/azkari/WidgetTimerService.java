package com.dot.azkari;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import com.dot.adapter.database.Azkar_DB_Adapter;

/* JADX INFO: loaded from: classes.dex */
public class WidgetTimerService extends Service {
    private static final long TICK_INTERVAL_MS = 1000L;
    private static final long IDLE_COMMIT_MS = 4900L;

    private static final Handler tickHandler = new Handler(Looper.getMainLooper());
    private static Long startTime;
    private static long lastTapTimeMs = 0L;
    public static boolean isStarted = false;
    public static int tsbeehCount = 0;

    private static void persistSessionState(Context appContext, int count, int elapsedSec, boolean running) {
        WidgetProvider.getWidgetPrefs(appContext)
                .edit()
                .putInt(WidgetProvider.KEY_COUNT, Math.max(0, count))
                .putInt(WidgetProvider.KEY_ELAPSED_SEC, Math.max(0, elapsedSec))
                .putBoolean(WidgetProvider.KEY_TIMER_RUNNING, running)
                .apply();
    }

    private static void commitToDatabase(Context appContext, int count, int elapsedSec, int catId) {
        if (count <= 0 || catId <= 0) {
            return;
        }
        int safeElapsed = Math.max(0, elapsedSec);
        try {
            Azkar_DB_Adapter.Init(appContext);
            Azkar_DB_Adapter.open();
            Azkar_DB_Adapter.increment_Categories_Count_Time(
                    String.valueOf(count),
                    String.valueOf(safeElapsed),
                    String.valueOf(catId)
            );
        } catch (Exception ignored) {
            // Avoid crashing widget timer on transient DB errors
        } finally {
            try {
                Azkar_DB_Adapter.close();
            } catch (Exception ignored) {
            }
        }
    }

    static void recoverOrphanedSessionIfNeeded(Context context) {
        if (context == null || isStarted) {
            return;
        }
        Context appContext = context.getApplicationContext();
        SharedPreferences prefs = WidgetProvider.getWidgetPrefs(appContext);
        int persistedCount = prefs.getInt(WidgetProvider.KEY_COUNT, 0);
        int persistedElapsed = prefs.getInt(WidgetProvider.KEY_ELAPSED_SEC, 0);
        boolean persistedRunning = prefs.getBoolean(WidgetProvider.KEY_TIMER_RUNNING, false);
        int persistedCatId = prefs.getInt(WidgetProvider.KEY_CAT_ID, -1);

        if (persistedCount > 0 || persistedElapsed > 0 || persistedRunning) {
            if (persistedCount > 0 && persistedCatId > 0) {
                commitToDatabase(appContext, persistedCount, persistedElapsed, persistedCatId);
            }
            tsbeehCount = 0;
            startTime = null;
            lastTapTimeMs = 0L;
            persistSessionState(appContext, 0, 0, false);
        }
    }

    static void flushAndStop(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        tickHandler.removeCallbacksAndMessages(null);
        SharedPreferences prefs = WidgetProvider.getWidgetPrefs(appContext);
        int catId = prefs.getInt(WidgetProvider.KEY_CAT_ID, WidgetProvider.catID);
        int countToCommit = isStarted ? tsbeehCount : prefs.getInt(WidgetProvider.KEY_COUNT, 0);
        int elapsedToCommit;
        if (isStarted && startTime != null) {
            elapsedToCommit = Math.max(0, (int) ((System.currentTimeMillis() - startTime.longValue()) / 1000L));
        } else {
            elapsedToCommit = Math.max(0, prefs.getInt(WidgetProvider.KEY_ELAPSED_SEC, 0));
        }

        isStarted = false;
        tsbeehCount = 0;
        startTime = null;
        lastTapTimeMs = 0L;

        if (countToCommit > 0 && catId > 0) {
            commitToDatabase(appContext, countToCommit, elapsedToCommit, catId);
        }
        persistSessionState(appContext, 0, 0, false);
    }

    private static Runnable createTimerRunnable(final Context appContext) {
        return new Runnable() {
            @Override
            public void run() {
                if (!isStarted) {
                    return;
                }
                long now = System.currentTimeMillis();
                long baseStart = startTime != null ? startTime.longValue() : now;
                int elapsedSec = Math.max(1, (int) ((now - baseStart) / 1000L));
                long idleMs = now - lastTapTimeMs;

                if (idleMs >= IDLE_COMMIT_MS) {
                    isStarted = false;
                    tickHandler.removeCallbacksAndMessages(null);
                    SharedPreferences prefs = WidgetProvider.getWidgetPrefs(appContext);
                    int catId = prefs.getInt(WidgetProvider.KEY_CAT_ID, WidgetProvider.catID);
                    int finalCount = tsbeehCount;
                    commitToDatabase(appContext, finalCount, elapsedSec, catId);
                    tsbeehCount = 0;
                    startTime = null;
                    lastTapTimeMs = 0L;
                    persistSessionState(appContext, 0, 0, false);
                    WidgetProvider.renderAllWidgets(appContext);
                    return;
                }

                persistSessionState(appContext, tsbeehCount, elapsedSec, true);
                WidgetProvider.renderAllWidgets(appContext);
                if (isStarted) {
                    tickHandler.postDelayed(this, TICK_INTERVAL_MS);
                }
            }
        };
    }

    public static void handleAdd(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        WidgetProvider.ensureCategoryLoaded(appContext);

        long now = System.currentTimeMillis();
        lastTapTimeMs = now;

        if (!isStarted) {
            SharedPreferences prefs = WidgetProvider.getWidgetPrefs(appContext);
            int persistedCount = Math.max(0, prefs.getInt(WidgetProvider.KEY_COUNT, 0));
            int persistedElapsed = Math.max(0, prefs.getInt(WidgetProvider.KEY_ELAPSED_SEC, 0));
            tsbeehCount = persistedCount + 1;
            startTime = now - (persistedElapsed * 1000L);
            isStarted = true;
            persistSessionState(appContext, tsbeehCount, persistedElapsed, true);
            tickHandler.removeCallbacksAndMessages(null);
            tickHandler.postDelayed(createTimerRunnable(appContext), TICK_INTERVAL_MS);
        } else {
            tsbeehCount++;
            int elapsedSec = startTime != null
                    ? Math.max(0, (int) ((now - startTime.longValue()) / 1000L))
                    : 0;
            persistSessionState(appContext, tsbeehCount, elapsedSec, true);
        }

        WidgetProvider.renderAllWidgets(appContext);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        handleAdd(getApplicationContext());
        stopSelf(startId);
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent arg0) {
        return null;
    }
}
