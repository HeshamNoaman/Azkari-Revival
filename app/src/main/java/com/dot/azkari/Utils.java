package com.dot.azkari;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowMetrics;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Chronometer;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;
import com.dot.adapter.database.Azkar_DB_Adapter;
import com.dot.arabic.ArabicUtilities;
import com.dot.constants.ApplicationConstants;
import java.util.Calendar;
import java.util.Locale;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes.dex */
public class Utils {
    public static void setText(TextView tv, String txt) {
        if (tv == null) {
            return;
        }
        int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            if (ApplicationConstants.ARABIC_TYPE_FACE != null) {
                tv.setTypeface(ApplicationConstants.ARABIC_TYPE_FACE, style);
            }
            tv.setText(ArabicUtilities.reshape(txt));
        } else {
            tv.setTypeface(Typeface.DEFAULT, style);
            tv.setText(txt);
        }
    }

    public static void setText(Button btn, String txt) {
        if (btn == null) {
            return;
        }
        int style = btn.getTypeface() != null ? btn.getTypeface().getStyle() : Typeface.NORMAL;
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            if (ApplicationConstants.ARABIC_TYPE_FACE != null) {
                btn.setTypeface(ApplicationConstants.ARABIC_TYPE_FACE, style);
            }
            btn.setText(ArabicUtilities.reshape(txt));
        } else {
            btn.setTypeface(Typeface.DEFAULT, style);
            btn.setText(txt);
        }
    }

    public static void setText(ToggleButton tglBtn, String txtOn, String txtOff) {
        if (tglBtn == null) {
            return;
        }
        int style = tglBtn.getTypeface() != null ? tglBtn.getTypeface().getStyle() : Typeface.NORMAL;
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            if (ApplicationConstants.ARABIC_TYPE_FACE != null) {
                tglBtn.setTypeface(ApplicationConstants.ARABIC_TYPE_FACE, style);
            }
            tglBtn.setTextOn(ArabicUtilities.reshape(txtOn));
            tglBtn.setTextOff(ArabicUtilities.reshape(txtOff));
            tglBtn.setText(ArabicUtilities.reshape(txtOff));
            return;
        }
        tglBtn.setTypeface(Typeface.DEFAULT, style);
        tglBtn.setTextOn(txtOn);
        tglBtn.setTextOff(txtOff);
        tglBtn.setText(txtOff);
    }

    public static boolean isOnline(Context context) {
        // App is strictly offline-first with zero network permissions.
        return false;
    }

    public static Toast getToast(Context context, String message, int imageID, int toastLength) {
        if (context == null) {
            return null;
        }
        String displayMsg = message != null ? message : "";
        // On Android 11+ (API 30+), toast.getView() is null and custom views are restricted.
        // Standard text toast created via Toast.makeText is safe and works reliably across all API levels.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Toast toast = Toast.makeText(context, displayMsg, toastLength);
            try {
                toast.setGravity(17, 0, 0);
            } catch (Throwable ignored) {
            }
            return toast;
        }

        try {
            Toast customToast = new Toast(context);
            LinearLayout toastLayout = new LinearLayout(context);
            toastLayout.setOrientation(LinearLayout.VERTICAL);
            toastLayout.setGravity(17);
            toastLayout.setPadding(30, 20, 30, 20);

            if (imageID != 0) {
                ImageView imageView = new ImageView(context);
                imageView.setImageResource(imageID);
                toastLayout.addView(imageView);
            }

            TextView txtview = new TextView(context);
            if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
                if (ApplicationConstants.ARABIC_TYPE_FACE != null) {
                    txtview.setTypeface(ApplicationConstants.ARABIC_TYPE_FACE);
                }
                txtview.setText(ArabicUtilities.reshape(displayMsg));
            } else {
                txtview.setText(displayMsg);
            }
            txtview.setGravity(17);
            toastLayout.addView(txtview);

            customToast.setView(toastLayout);
            customToast.setDuration(toastLength);
            customToast.setGravity(17, 0, 0);
            return customToast;
        } catch (Throwable t) {
            return Toast.makeText(context, displayMsg, toastLength);
        }
    }

    public static void setCurrentLocaleFromShared(Activity activity) {
        String localeSymbol = "ar";
        String languageDir = "RTL";
        SharedPreferences pref = activity.getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        int currentLanguageID = pref.getInt(ApplicationConstants.LANGUAGE_PREFERENCES, -1);
        if (currentLanguageID != -1) {
            Azkar_DB_Adapter.Init(activity.getApplicationContext());
            Cursor languageCursor = null;
            try {
                languageCursor = Azkar_DB_Adapter.select_language_information_by_languageID(currentLanguageID);
                if (languageCursor != null && languageCursor.moveToFirst()) {
                    String sym = languageCursor.getString(0);
                    String dir = languageCursor.getString(1);
                    if (sym != null && !sym.trim().isEmpty()) {
                        localeSymbol = sym;
                    }
                    if (dir != null && !dir.trim().isEmpty()) {
                        languageDir = dir;
                    }
                }
            } finally {
                if (languageCursor != null) {
                    languageCursor.close();
                }
            }
        } else {
            currentLanguageID = 1;
        }
        applyLocaleInternal(activity, currentLanguageID, localeSymbol, languageDir);
    }

    public static void setApplicationLocaleAndPreferences(Activity activity, int languageID) {
        SharedPreferences pref = activity.getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        pref.edit().putInt(ApplicationConstants.LANGUAGE_PREFERENCES, languageID).apply();
        Azkar_DB_Adapter.Init(activity.getApplicationContext());
        String localeSymbol = languageID == 2 ? "en" : "ar";
        String languageDir = languageID == 2 ? "LTR" : "RTL";
        Cursor languageCursor = null;
        try {
            languageCursor = Azkar_DB_Adapter.select_language_information_by_languageID(languageID);
            if (languageCursor != null && languageCursor.moveToFirst()) {
                String sym = languageCursor.getString(0);
                String dir = languageCursor.getString(1);
                if (sym != null && !sym.trim().isEmpty()) {
                    localeSymbol = sym;
                }
                if (dir != null && !dir.trim().isEmpty()) {
                    languageDir = dir;
                }
            }
        } finally {
            if (languageCursor != null) {
                languageCursor.close();
            }
        }
        applyLocaleInternal(activity, languageID, localeSymbol, languageDir);
    }

    private static void applyLocaleInternal(Activity activity, int languageID, String localeSymbol, String languageDir) {
        ApplicationConstants.APPLICATION_LANGUAGE_ID = languageID;
        if ("RTL".equals(languageDir)) {
            ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION = ApplicationConstants.Direction.RTL;
        } else if ("LTR".equals(languageDir)) {
            ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION = ApplicationConstants.Direction.LTR;
        }
        Locale locale = new Locale(localeSymbol);
        Locale.setDefault(locale);
        ApplicationConstants.CURRENT_LOCALE = locale;
        applyLocaleToResources(activity.getApplicationContext(), locale);
        applyLocaleToResources(activity.getBaseContext(), locale);
    }

    @SuppressWarnings("deprecation")
    private static void applyLocaleToResources(Context context, Locale locale) {
        if (context == null || locale == null) {
            return;
        }
        Resources resources = context.getResources();
        Configuration config = new Configuration(resources.getConfiguration());
        config.setLocale(locale);
        config.setLayoutDirection(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }

    public static void setLocale(Context baseContext) {
        if (ApplicationConstants.CURRENT_LOCALE == null) {
            return;
        }
        applyLocaleToResources(baseContext, ApplicationConstants.CURRENT_LOCALE);
    }

    public static void applyEdgeToEdgeInsets(Activity activity) {
        if (activity == null) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(
                        0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        }
    }

    public static void applyBottomNavigationInset(View view, final int baseBottomPaddingPx) {
        if (view == null) {
            return;
        }
        view.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int navBottom = 0;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Insets navInsets = insets.getInsets(WindowInsets.Type.navigationBars());
                    navBottom = navInsets.bottom;
                } else {
                    navBottom = getLegacyBottomInset(insets);
                }
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), baseBottomPaddingPx + navBottom);
                return insets;
            }
        });
        view.requestApplyInsets();
    }

    @SuppressWarnings("deprecation")
    private static int getLegacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }

    public static void ensureLocaleAndFont(Activity activity) {
        if (activity == null) {
            return;
        }
        ApplicationConstants.initTypeFaces(activity.getApplicationContext());
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 0 || ApplicationConstants.CURRENT_LOCALE == null) {
            setCurrentLocaleFromShared(activity);
        } else {
            setLocale(activity.getBaseContext());
        }
        if (ApplicationConstants.ARABIC_TYPE_FACE == null) {
            ApplicationConstants.SetTypeFace(activity.getAssets(), activity);
        }
    }

    public static final Object TAG_SKIP_APP_FONT = "skip_app_font";

    public static void applyAppFont(View root) {
        if (root == null) {
            return;
        }
        if (TAG_SKIP_APP_FONT.equals(root.getTag())) {
            return;
        }
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
            if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
                Typeface tf = ApplicationConstants.ARABIC_TYPE_FACE;
                if (tf == null) {
                    if (ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
                        ApplicationConstants.initTypeFaces(root.getContext());
                    }
                    if (!ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
                        tf = ApplicationConstants.SYSTEM_TYPE_FACES.get(0);
                    }
                }
                if (tf != null) {
                    tv.setTypeface(tf, style);
                }
            } else {
                tv.setTypeface(Typeface.DEFAULT, style);
            }
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyAppFont(vg.getChildAt(i));
            }
        }
    }

    public static void setText(CheckBox chk, String txt) {
        if (chk == null) {
            return;
        }
        int style = chk.getTypeface() != null ? chk.getTypeface().getStyle() : Typeface.NORMAL;
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            if (ApplicationConstants.ARABIC_TYPE_FACE != null) {
                chk.setTypeface(ApplicationConstants.ARABIC_TYPE_FACE, style);
            }
            chk.setText(ArabicUtilities.reshape(txt));
        } else {
            chk.setTypeface(Typeface.DEFAULT, style);
            chk.setText(txt);
        }
    }

    public static void setTypeFace(View chrone) {
        if (chrone == null) {
            return;
        }
        if (ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
            ApplicationConstants.initTypeFaces(chrone.getContext());
        }
        if (ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
            return;
        }
        Typeface tf = ApplicationConstants.ARABIC_TYPE_FACE != null
                ? ApplicationConstants.ARABIC_TYPE_FACE
                : ApplicationConstants.SYSTEM_TYPE_FACES.get(0);
        if (chrone instanceof Chronometer) {
            Chronometer c = (Chronometer) chrone;
            int style = c.getTypeface() != null ? c.getTypeface().getStyle() : Typeface.NORMAL;
            if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
                c.setTypeface(tf, style);
            } else {
                c.setTypeface(Typeface.DEFAULT, style);
            }
        } else if (chrone instanceof TextView) {
            TextView tv = (TextView) chrone;
            int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
            if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
                tv.setTypeface(tf, style);
            } else {
                tv.setTypeface(Typeface.DEFAULT, style);
            }
        }
    }

    public static String convertTo24Hour(String date) {
        if (date == null) {
            return "0,0";
        }
        try {
            String[] parts = date.trim().split(":");
            int Hr = Integer.parseInt(parts[0].trim());
            String[] minAndState = parts[1].trim().split("\\s+");
            int min = Integer.parseInt(minAndState[0].trim());
            String state = minAndState.length > 1 ? minAndState[1].trim() : "";
            if (state.equalsIgnoreCase("PM") && Hr != 12) {
                Hr += 12;
            } else if (state.equalsIgnoreCase("AM") && Hr == 12) {
                Hr = 0;
            }
            return Hr + "," + min;
        } catch (Exception e) {
            return "0,0";
        }
    }

    public static String convertTo12Hour(int Hours, Integer Mins) {
        String hr;
        String minuets;
        String pm_am = XmlPullParser.NO_NAMESPACE;
        if (Hours == 12) {
            pm_am = " PM";
        } else if (Hours < 12) {
            pm_am = " AM";
        } else if (Hours > 12) {
            Hours -= 12;
            pm_am = " PM";
        }
        if (Hours < 10) {
            hr = "0" + Hours;
        } else {
            hr = String.valueOf(Hours);
        }
        if (Mins.intValue() < 10) {
            minuets = "0" + Mins;
        } else {
            minuets = String.valueOf(Mins);
        }
        if (Hours == 0) {
            hr = "12";
        }
        return hr + ":" + minuets + pm_am;
    }

    public static void setNotificationPrayerCatID(Context ctx, String cat_id) {
        SharedPreferences shared = ctx.getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        shared.edit().putString(ApplicationConstants.PRAYER_CAT_ID_NOTIFICATION_BAR, cat_id).apply();
    }

    public static String getNotificationPrayerCatID(Context ctx) {
        SharedPreferences shared = ctx.getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        return shared.getString(ApplicationConstants.PRAYER_CAT_ID_NOTIFICATION_BAR, "-1");
    }

    public static int getScreenWidth(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowMetrics metrics = activity.getWindowManager().getCurrentWindowMetrics();
            return metrics.getBounds().width();
        }
        return activity.getResources().getDisplayMetrics().widthPixels;
    }

    public static int getScreenHeight(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowMetrics metrics = activity.getWindowManager().getCurrentWindowMetrics();
            return metrics.getBounds().height();
        }
        return activity.getResources().getDisplayMetrics().heightPixels;
    }

    public static String getOsVersion() {
        String OsVersion = "NA";
        try {
            String[] androidOS = Build.VERSION.RELEASE.split("-");
            OsVersion = androidOS[0];
        } catch (Exception e) {
        }
        return "Android " + OsVersion;
    }

    public static int getLanguageIDFromPreferences(Context ctx) {
        int id = ctx.getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0).getInt(ApplicationConstants.LANGUAGE_PREFERENCES, 1);
        return id;
    }

    public static String getDeviceManufacturer() {
        String deviceManufacturer = Build.MANUFACTURER;
        if (deviceManufacturer == null) {
            return "Default";
        }
        return deviceManufacturer;
    }

    public static String getDeviceName() {
        String deviceName = Build.DEVICE;
        if (deviceName == null) {
            return "Default";
        }
        return deviceName;
    }

    public static String getDeviceModle() {
        String deviceModle = Build.MODEL;
        if (deviceModle == null) {
            return "Default";
        }
        return deviceModle;
    }

    public static String getDeviceLocale() {
        Locale locale = Resources.getSystem().getConfiguration().getLocales().get(0);
        String deviceLocale = locale != null ? locale.getDisplayLanguage() : null;
        if (deviceLocale == null) {
            return "English";
        }
        return deviceLocale;
    }

    public static String getApplicationLocale() {
        switch (ApplicationConstants.APPLICATION_LANGUAGE_ID) {
            case 1:
                return "Arabic";
            case 2:
                return "English";
            default:
                return "English";
        }
    }

    public static String getDevicePixelDensity(Activity activity) {
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        return String.valueOf(metrics.densityDpi);
    }

    public static String getDeviceResolution(Activity activity) {
        int screenDensity = Integer.parseInt(getDevicePixelDensity(activity));
        switch (screenDensity) {
            case 120:
                return "LD";
            case 160:
                return "MD";
            case 240:
                return "HD";
            default:
                return "LD";
        }
    }

    public static String getLastApplicationVersion() {
        return null;
    }

    public static void AzkariLog(String tag, String msg) {
    }

    public static String getDeviceTime() {
        String hours;
        String minutes;
        Calendar calendar = Calendar.getInstance();
        int _24Hours_hrs = calendar.get(Calendar.HOUR_OF_DAY);
        int _24Hours_min = calendar.get(Calendar.MINUTE);
        if (_24Hours_hrs < 10) {
            hours = "0" + _24Hours_hrs;
        } else {
            hours = new StringBuilder().append(_24Hours_hrs).toString();
        }
        if (_24Hours_min < 10) {
            minutes = "0" + _24Hours_min;
        } else {
            minutes = new StringBuilder().append(_24Hours_min).toString();
        }
        String time = String.valueOf(hours) + ":" + minutes;
        return time;
    }
}
