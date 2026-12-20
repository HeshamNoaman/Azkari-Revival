package com.dot.azkari;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import com.dot.adapter.database.Azkar_DB_Adapter;

/**
 * Manages Azkari home-screen widget counting sessions using a monotonic
 * {@link SystemClock#elapsedRealtime()} base for RemoteViews Chronometer display
 * and an {@link AlarmManager} idle-commit broadcast so background process freezing
 * on Android 11-16 never stalls the timer or drops uncommitted counts.
 */
public final class WidgetTimerService {
    private static final long IDLE_COMMIT_MS = 5000L;
    private static final int COMMIT_REQUEST_CODE = 5;

    private static final String KEY_START_REALTIME = "widget_start_realtime";
    private static final String KEY_LAST_TAP_REALTIME = "widget_last_tap_realtime";

    private WidgetTimerService() {
    }

    private static PendingIntent createCommitPendingIntent(Context appContext) {
        Intent commitIntent = new Intent(appContext, WidgetProvider.class);
        commitIntent.setAction(WidgetProvider.ACTION_WIDGET_COMMIT);
        return PendingIntent.getBroadcast(
                appContext,
                COMMIT_REQUEST_CODE,
                commitIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void scheduleIdleCommit(Context appContext, long triggerAtRealtime) {
        AlarmManager am = (AlarmManager) appContext.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            PendingIntent pi = createCommitPendingIntent(appContext);
            am.cancel(pi);
            am.set(AlarmManager.ELAPSED_REALTIME, triggerAtRealtime, pi);
        }
    }

    private static void cancelIdleCommit(Context appContext) {
        AlarmManager am = (AlarmManager) appContext.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.cancel(createCommitPendingIntent(appContext));
        }
    }

    private static void clearSessionState(SharedPreferences prefs) {
        prefs.edit()
                .putInt(WidgetProvider.KEY_COUNT, 0)
                .putInt(WidgetProvider.KEY_ELAPSED_SEC, 0)
                .putBoolean(WidgetProvider.KEY_TIMER_RUNNING, false)
                .putLong(KEY_START_REALTIME, 0L)
                .putLong(KEY_LAST_TAP_REALTIME, 0L)
                .apply();
    }

    private static void commitToDatabaseAsync(final Context appContext, final int count, final int elapsedSec, final int catId, final Runnable onDone) {
        if (count <= 0 || catId <= 0) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        final int safeElapsed = Math.max(0, elapsedSec);
        Azkar_DB_Adapter.runAsync(new Runnable() {
            @Override
            public void run() {
                try {
                    Azkar_DB_Adapter.Init(appContext);
                    Azkar_DB_Adapter.open();
                    Azkar_DB_Adapter.increment_Categories_Count_Time(
                            String.valueOf(count),
                            String.valueOf(safeElapsed),
                            String.valueOf(catId));
                } catch (Exception ignored) {
                    // Avoid crashing widget commit on transient DB errors
                } finally {
                    if (onDone != null) {
                        onDone.run();
                    }
                }
            }
        });
    }

    public static boolean isSessionActive(Context context) {
        if (context == null) {
            return false;
        }
        SharedPreferences prefs = WidgetProvider.getWidgetPrefs(context.getApplicationContext());
        if (!prefs.getBoolean(WidgetProvider.KEY_TIMER_RUNNING, false)) {
            return false;
        }
        long lastTap = prefs.getLong(KEY_LAST_TAP_REALTIME, 0L);
        long now = SystemClock.elapsedRealtime();
        return lastTap > 0L && now >= lastTap && (now - lastTap) < IDLE_COMMIT_MS;
    }

    public static long getStartRealtime(Context context) {
        SharedPreferences prefs = WidgetProvider.getWidgetPrefs(context.getApplicationContext());
        return prefs.getLong(KEY_START_REALTIME, SystemClock.elapsedRealtime());
    }

    static void recoverOrphanedSessionIfNeeded(Context context) {
        recoverOrphanedSessionIfNeeded(context, null);
    }

    static void recoverOrphanedSessionIfNeeded(Context context, Runnable onDone) {
        if (context == null) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        Context appContext = context.getApplicationContext();
        SharedPreferences prefs = WidgetProvider.getWidgetPrefs(appContext);
        int persistedCount = prefs.getInt(WidgetProvider.KEY_COUNT, 0);
        int persistedElapsed = prefs.getInt(WidgetProvider.KEY_ELAPSED_SEC, 0);
        boolean persistedRunning = prefs.getBoolean(WidgetProvider.KEY_TIMER_RUNNING, false);
        long startRealtime = prefs.getLong(KEY_START_REALTIME, 0L);
        long lastTapRealtime = prefs.getLong(KEY_LAST_TAP_REALTIME, 0L);
        int persistedCatId = prefs.getInt(WidgetProvider.KEY_CAT_ID, -1);

        if (persistedCount <= 0 && persistedElapsed <= 0 && !persistedRunning) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }

        long now = SystemClock.elapsedRealtime();
        boolean rebooted = (lastTapRealtime > 0L && now < lastTapRealtime)
                || (startRealtime > 0L && now < startRealtime);
        boolean invalidRunning = persistedRunning && lastTapRealtime <= 0L;
        boolean idleExpired = persistedRunning && lastTapRealtime > 0L && (now - lastTapRealtime) >= IDLE_COMMIT_MS;

        if (!persistedRunning || rebooted || invalidRunning || idleExpired) {
            cancelIdleCommit(appContext);
            int elapsedToCommit;
            if (!rebooted && startRealtime > 0L && lastTapRealtime >= startRealtime) {
                elapsedToCommit = Math.max(persistedElapsed, (int) ((lastTapRealtime - startRealtime) / 1000L));
            } else {
                elapsedToCommit = Math.max(0, persistedElapsed);
            }
            clearSessionState(prefs);
            commitToDatabaseAsync(appContext, persistedCount, elapsedToCommit, persistedCatId, onDone);
        } else if (onDone != null) {
            onDone.run();
        }
    }

    static void flushAndStop(final Context context, final Runnable onDone) {
        if (context == null) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        final Context appContext = context.getApplicationContext();
        cancelIdleCommit(appContext);
        SharedPreferences prefs = WidgetProvider.getWidgetPrefs(appContext);
        int catId = prefs.getInt(WidgetProvider.KEY_CAT_ID, WidgetProvider.catID);
        int countToCommit = prefs.getInt(WidgetProvider.KEY_COUNT, 0);
        int persistedElapsed = Math.max(0, prefs.getInt(WidgetProvider.KEY_ELAPSED_SEC, 0));
        long startRealtime = prefs.getLong(KEY_START_REALTIME, 0L);
        long lastTapRealtime = prefs.getLong(KEY_LAST_TAP_REALTIME, 0L);
        long now = SystemClock.elapsedRealtime();
        boolean rebooted = (lastTapRealtime > 0L && now < lastTapRealtime)
                || (startRealtime > 0L && now < startRealtime);
        int elapsedToCommit;
        if (!rebooted && startRealtime > 0L && lastTapRealtime >= startRealtime) {
            elapsedToCommit = Math.max(persistedElapsed, (int) ((lastTapRealtime - startRealtime) / 1000L));
        } else {
            elapsedToCommit = persistedElapsed;
        }

        clearSessionState(prefs);
        commitToDatabaseAsync(appContext, countToCommit, elapsedToCommit, catId, new Runnable() {
            @Override
            public void run() {
                WidgetProvider.renderAllWidgets(appContext);
                if (onDone != null) {
                    onDone.run();
                }
            }
        });
    }

    public static void handleAdd(Context context) {
        handleAdd(context, null);
    }

    public static void handleAdd(Context context, Runnable onDone) {
        if (context == null) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        Context appContext = context.getApplicationContext();
        WidgetProvider.ensureCategoryLoaded(appContext);
        recoverOrphanedSessionIfNeeded(appContext, onDone);

        SharedPreferences prefs = WidgetProvider.getWidgetPrefs(appContext);
        long now = SystemClock.elapsedRealtime();
        boolean active = isSessionActive(appContext);
        int currentCount = active ? Math.max(0, prefs.getInt(WidgetProvider.KEY_COUNT, 0)) : 0;
        int nextCount = currentCount + 1;
        long startRealtime = active
                ? prefs.getLong(KEY_START_REALTIME, now)
                : now;
        int elapsedSec = Math.max(0, (int) ((now - startRealtime) / 1000L));

        prefs.edit()
                .putInt(WidgetProvider.KEY_COUNT, nextCount)
                .putInt(WidgetProvider.KEY_ELAPSED_SEC, elapsedSec)
                .putBoolean(WidgetProvider.KEY_TIMER_RUNNING, true)
                .putLong(KEY_START_REALTIME, startRealtime)
                .putLong(KEY_LAST_TAP_REALTIME, now)
                .apply();

        scheduleIdleCommit(appContext, now + IDLE_COMMIT_MS);
        WidgetProvider.renderAllWidgets(appContext);
    }

    public static void handleCommit(Context context, Runnable onDone) {
        if (context == null) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        Context appContext = context.getApplicationContext();
        if (isSessionActive(appContext)) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        flushAndStop(appContext, onDone);
    }
}
