package com.dot.azkari;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.database.Cursor;
import android.os.SystemClock;
import android.widget.RemoteViews;
import com.dot.adapter.database.Azkar_DB_Adapter;
import com.dot.constants.ApplicationConstants;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class WidgetProvider extends AppWidgetProvider {
    public static final String ACTION_WIDGET_ADD = "com.dot.azkari.WIDGET_ADD";
    public static final String ACTION_WIDGET_NEXT = "com.dot.azkari.WIDGET_NEXT";
    public static final String ACTION_WIDGET_PREV = "com.dot.azkari.WIDGET_PREV";
    public static final String ACTION_WIDGET_COMMIT = "com.dot.azkari.WIDGET_COMMIT";

    public static final String PREF_WIDGET = "AZKARI_WIDGET_PREF";
    public static final String KEY_SELECTED_INDEX = "widget_selected_index";
    public static final String KEY_CAT_ID = "widget_cat_id";
    public static final String KEY_CAT_NAME = "widget_cat_name";
    public static final String KEY_COUNT = "widget_count";
    public static final String KEY_ELAPSED_SEC = "widget_elapsed_sec";
    public static final String KEY_TIMER_RUNNING = "widget_timer_running";

    private static final int NAV_ALPHA_ENABLED = 255;
    private static final int NAV_ALPHA_DISABLED = 90;

    public static int selectedTsbeehIndex = -1;
    public static int catID = -1;

    static SharedPreferences getWidgetPrefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREF_WIDGET, Context.MODE_PRIVATE);
    }

    private static Context getLocalizedContext(Context appContext) {
        int langId = appContext.getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, Context.MODE_PRIVATE)
                .getInt(ApplicationConstants.LANGUAGE_PREFERENCES, -1);
        String langCode = (langId == 2) ? "en" : "ar";
        Configuration config = new Configuration(appContext.getResources().getConfiguration());
        Locale locale = new Locale(langCode);
        config.setLocale(locale);
        config.setLayoutDirection(locale);
        return appContext.createConfigurationContext(config);
    }

    private static void ensureLanguageLoaded(Context context) {
        int langId = context.getApplicationContext()
                .getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, Context.MODE_PRIVATE)
                .getInt(ApplicationConstants.LANGUAGE_PREFERENCES, -1);
        if (langId <= 0) {
            langId = 1;
        }
        ApplicationConstants.APPLICATION_LANGUAGE_ID = langId;
    }

    static void ensureCategoryLoaded(Context context) {
        Context appContext = context.getApplicationContext();
        SharedPreferences prefs = getWidgetPrefs(appContext);
        int persistedCatId = prefs.getInt(KEY_CAT_ID, -1);
        String persistedCatName = prefs.getString(KEY_CAT_NAME, "");
        int persistedIndex = prefs.getInt(KEY_SELECTED_INDEX, -1);

        if (persistedCatId > 0 && persistedCatName != null && !persistedCatName.trim().isEmpty()) {
            catID = persistedCatId;
            selectedTsbeehIndex = Math.max(0, persistedIndex);
            return;
        }
        syncCategoryFromDb(appContext, 0);
    }

    private static void syncCategoryFromDb(Context context, int delta) {
        Context appContext = context.getApplicationContext();
        SharedPreferences prefs = getWidgetPrefs(appContext);
        int savedIndex = prefs.getInt(KEY_SELECTED_INDEX, -1);
        int savedCatId = prefs.getInt(KEY_CAT_ID, -1);

        ensureLanguageLoaded(appContext);
        Cursor tsabeehCrs = null;
        try {
            Azkar_DB_Adapter.Init(appContext);
            Azkar_DB_Adapter.open();
            tsabeehCrs = Azkar_DB_Adapter.selectAll_Tasabeeh_Categories();
            if (tsabeehCrs == null || tsabeehCrs.getCount() <= 0) {
                selectedTsbeehIndex = 0;
                catID = -1;
                prefs.edit()
                        .putInt(KEY_SELECTED_INDEX, 0)
                        .putInt(KEY_CAT_ID, -1)
                        .putString(KEY_CAT_NAME, "")
                        .apply();
                return;
            }

            int total = tsabeehCrs.getCount();
            int currentIndex = savedIndex;
            if (savedCatId > 0) {
                for (int i = 0; i < total; i++) {
                    if (tsabeehCrs.moveToPosition(i) && tsabeehCrs.getInt(0) == savedCatId) {
                        currentIndex = i;
                        break;
                    }
                }
            }

            int targetIndex;
            if (delta == 0) {
                targetIndex = (currentIndex >= 0 && currentIndex < total) ? currentIndex : 0;
            } else {
                int baseIndex = (currentIndex >= 0 && currentIndex < total) ? currentIndex : 0;
                targetIndex = ((baseIndex + delta) % total + total) % total;
            }

            if (tsabeehCrs.moveToPosition(targetIndex)) {
                int newCatId = tsabeehCrs.getInt(0);
                String newCatName = tsabeehCrs.getString(1);
                if (newCatName == null) {
                    newCatName = "";
                }
                selectedTsbeehIndex = targetIndex;
                catID = newCatId;
                prefs.edit()
                        .putInt(KEY_SELECTED_INDEX, targetIndex)
                        .putInt(KEY_CAT_ID, newCatId)
                        .putString(KEY_CAT_NAME, newCatName)
                        .apply();
            }
        } catch (Exception ignored) {
            // Preserve persisted widget state if DB cannot be read transiently
        } finally {
            if (tsabeehCrs != null) {
                try {
                    tsabeehCrs.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public static void renderAllWidgets(Context context) {
        if (context == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        Context localizedContext = getLocalizedContext(appContext);
        ensureCategoryLoaded(appContext);

        SharedPreferences prefs = getWidgetPrefs(appContext);
        String catName = prefs.getString(KEY_CAT_NAME, "");
        if (catName == null || catName.trim().isEmpty()) {
            catName = localizedContext.getString(R.string.appNamedata);
        }
        int count = Math.max(0, prefs.getInt(KEY_COUNT, 0));
        boolean timerRunning = WidgetTimerService.isSessionActive(appContext);

        RemoteViews views = new RemoteViews(appContext.getPackageName(), R.layout.app_widget);

        views.setTextViewText(R.id.txvWTsbeeh, catName);
        views.setTextViewText(R.id.txvWCount, String.valueOf(count));
        if (timerRunning) {
            views.setChronometer(R.id.txvWTime, WidgetTimerService.getStartRealtime(appContext), null, true);
        } else {
            views.setChronometer(R.id.txvWTime, SystemClock.elapsedRealtime(), "00:00", false);
        }
        views.setTextViewText(R.id.btnWAdd, localizedContext.getString(R.string.widget_tap_add));

        int navAlpha = timerRunning ? NAV_ALPHA_DISABLED : NAV_ALPHA_ENABLED;
        views.setInt(R.id.btnWBack, "setImageAlpha", navAlpha);
        views.setInt(R.id.btnWNext, "setImageAlpha", navAlpha);

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

        Intent addIntent = new Intent(appContext, WidgetProvider.class);
        addIntent.setAction(ACTION_WIDGET_ADD);
        PendingIntent addPendingIntent = PendingIntent.getBroadcast(appContext, 1, addIntent, pendingFlags);
        views.setOnClickPendingIntent(R.id.btnWAdd, addPendingIntent);

        Intent launchIntent = new Intent(appContext, StartupActivity.class);
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent launchPendingIntent = PendingIntent.getActivity(appContext, 2, launchIntent, pendingFlags);
        views.setOnClickPendingIntent(R.id.rlyWdg, launchPendingIntent);
        views.setOnClickPendingIntent(R.id.txvWTsbeeh, launchPendingIntent);
        views.setOnClickPendingIntent(R.id.txvWCount, launchPendingIntent);

        Intent nextIntent = new Intent(appContext, WidgetProvider.class);
        nextIntent.setAction(ACTION_WIDGET_NEXT);
        PendingIntent nextPendingIntent = PendingIntent.getBroadcast(appContext, 3, nextIntent, pendingFlags);
        views.setOnClickPendingIntent(R.id.btnWNext, nextPendingIntent);

        Intent prevIntent = new Intent(appContext, WidgetProvider.class);
        prevIntent.setAction(ACTION_WIDGET_PREV);
        PendingIntent prevPendingIntent = PendingIntent.getBroadcast(appContext, 4, prevIntent, pendingFlags);
        views.setOnClickPendingIntent(R.id.btnWBack, prevPendingIntent);

        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(appContext);
        ComponentName widgetComponent = new ComponentName(appContext, WidgetProvider.class);
        appWidgetManager.updateAppWidget(widgetComponent, views);
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        if (context != null) {
            Context appContext = context.getApplicationContext();
            syncCategoryFromDb(appContext, 0);
            renderAllWidgets(appContext);
        }
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        if (context != null) {
            final PendingResult pendingResult = goAsync();
            WidgetTimerService.flushAndStop(context.getApplicationContext(), new Runnable() {
                @Override
                public void run() {
                    pendingResult.finish();
                }
            });
        }
    }

    private static void finishSafely(PendingResult pendingResult) {
        if (pendingResult == null) {
            return;
        }
        try {
            pendingResult.finish();
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (context == null || intent == null || intent.getAction() == null) {
            return;
        }
        String action = intent.getAction();
        if (ACTION_WIDGET_ADD.equals(action)) {
            final PendingResult pendingResult = goAsync();
            WidgetTimerService.handleAdd(context, new Runnable() {
                @Override
                public void run() {
                    finishSafely(pendingResult);
                }
            });
        } else if (ACTION_WIDGET_COMMIT.equals(action)) {
            final PendingResult pendingResult = goAsync();
            WidgetTimerService.handleCommit(context, new Runnable() {
                @Override
                public void run() {
                    finishSafely(pendingResult);
                }
            });
        } else if (ACTION_WIDGET_NEXT.equals(action)) {
            final PendingResult pendingResult = goAsync();
            handleNext(context, new Runnable() {
                @Override
                public void run() {
                    finishSafely(pendingResult);
                }
            });
        } else if (ACTION_WIDGET_PREV.equals(action)) {
            final PendingResult pendingResult = goAsync();
            handlePrev(context, new Runnable() {
                @Override
                public void run() {
                    finishSafely(pendingResult);
                }
            });
        }
    }

    public static void handleNext(Context context) {
        handleNext(context, null);
    }

    private static void handleNext(Context context, Runnable onDone) {
        if (context == null) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        Context appContext = context.getApplicationContext();
        WidgetTimerService.recoverOrphanedSessionIfNeeded(appContext, onDone);
        if (WidgetTimerService.isSessionActive(appContext)) {
            return;
        }
        syncCategoryFromDb(appContext, 1);
        renderAllWidgets(appContext);
    }

    public static void handlePrev(Context context) {
        handlePrev(context, null);
    }

    private static void handlePrev(Context context, Runnable onDone) {
        if (context == null) {
            if (onDone != null) {
                onDone.run();
            }
            return;
        }
        Context appContext = context.getApplicationContext();
        WidgetTimerService.recoverOrphanedSessionIfNeeded(appContext, onDone);
        if (WidgetTimerService.isSessionActive(appContext)) {
            return;
        }
        syncCategoryFromDb(appContext, -1);
        renderAllWidgets(appContext);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        if (context == null) {
            return;
        }
        final PendingResult pendingResult = goAsync();
        Context appContext = context.getApplicationContext();
        WidgetTimerService.recoverOrphanedSessionIfNeeded(appContext, new Runnable() {
            @Override
            public void run() {
                finishSafely(pendingResult);
            }
        });
        syncCategoryFromDb(appContext, 0);
        renderAllWidgets(appContext);
    }
}
