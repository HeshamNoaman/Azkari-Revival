package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.arttech.custom.dialogs.CustomSpinnerDialogExtras;
import com.dot.adapter.database.Azkar_DB_Adapter;
import com.dot.arabic.ArabicUtilities;
import com.dot.constants.ApplicationConstants;
import java.lang.reflect.Array;
import org.xmlpull.v1.XmlPullParser;

/* JADX INFO: loaded from: classes.dex */
public class SettingsActivity extends Activity {
    private static int soundSettings;
    private static int vibrateSettings;
    private Dialog activeDialog;
    private String[] appLanguages;
    private String[][] appLanguagesData;
    private settingsMenuAdapter settingsAdapter;
    private ListView settingsList;
    String[] fontOriginalName = ApplicationConstants.SYSTEM_FONTS;
    private int itemPosition = 0;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);
        Utils.setCurrentLocaleFromShared(this);
        ApplicationConstants.initTypeFaces(this);
        initializeLanguages();
        initializeSelectedLanguage();
        initializeSettingsHeader();
        this.settingsList = (ListView) findViewById(R.id.lsv_settingMenu);
        settingItems();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        dismissActiveDialog();
        super.onDestroy();
    }

    private void dismissActiveDialog() {
        if (this.activeDialog != null && this.activeDialog.isShowing()) {
            try {
                this.activeDialog.dismiss();
            } catch (Exception ignored) {
            }
        }
        this.activeDialog = null;
    }

    private void settingItems() {
        String[] data_dependingOnLanguage;
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1) {
            data_dependingOnLanguage = getResources().getStringArray(R.array.ArabicSettings);
        } else {
            data_dependingOnLanguage = getResources().getStringArray(R.array.EnglishSettings);
        }
        this.settingsAdapter = new settingsMenuAdapter(data_dependingOnLanguage);
        this.settingsList.setAdapter((ListAdapter) this.settingsAdapter);
    }

    private void initializeSettingsHeader() {
        TextView txt = (TextView) findViewById(R.id.txv_settingsHeader);
        txt.setTypeface(null);
        boolean isRtl = DialogHelper.isRtlLanguage();
        txt.setGravity(isRtl
                ? (android.view.Gravity.RIGHT | android.view.Gravity.CENTER_VERTICAL)
                : (android.view.Gravity.LEFT | android.view.Gravity.CENTER_VERTICAL));
        Utils.setText(txt, getResources().getString(R.string.settings_Option_Item));
    }

    private class settingsMenuAdapter extends BaseAdapter {
        private String[] data;
        private LayoutInflater inflater;

        public settingsMenuAdapter(String[] data) {
            this.inflater = null;
            this.data = data;
            this.inflater = (LayoutInflater) SettingsActivity.this.getSystemService("layout_inflater");
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.data.length;
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return this.data[position];
        }

        @Override // android.widget.Adapter
        public long getItemId(int arg0) {
            return arg0;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            String dataValue = this.data[position];
            if (!dataValue.equals(SettingsActivity.this.getResources().getString(R.string.settings_menu_item_language))) {
                if (!dataValue.equals(SettingsActivity.this.getResources().getString(R.string.settings_menu_item_vibrate)) && !dataValue.equals(SettingsActivity.this.getResources().getString(R.string.settings_menu_item_sound))) {
                    if (!dataValue.equals(SettingsActivity.this.getResources().getString(R.string.settings_menu_item_font_size))) {
                        if (!dataValue.equals(SettingsActivity.this.getResources().getString(R.string.FontType))) {
                            return convertView;
                        }
                        return SettingsActivity.this.initializeFontFace(convertView, this.inflater, dataValue);
                    }
                    return SettingsActivity.this.initializeFontSettings(convertView, this.inflater, dataValue);
                }
                return SettingsActivity.this.initializeSoundVibrateSettings(convertView, this.inflater, dataValue);
            }
            return SettingsActivity.this.initializeLanguageSettings(convertView, this.inflater, dataValue);
        }
    }

    private void updateToggleVisual(View toggleContainer, ImageButton imBtn, TextView tvStatus, boolean enabled, int onDrawable, int offDrawable) {
        if (toggleContainer != null) {
            toggleContainer.setBackgroundResource(enabled ? R.drawable.bg_toggle_on : R.drawable.bg_toggle_off);
        }
        if (imBtn != null) {
            imBtn.setImageResource(enabled ? onDrawable : offDrawable);
            imBtn.setColorFilter(enabled ? Color.WHITE : getColor(R.color.azkari_text_secondary));
        }
        if (tvStatus != null) {
            Utils.setText(tvStatus, getString(enabled ? R.string.setting_on : R.string.setting_off));
            tvStatus.setTextColor(enabled ? Color.WHITE : getColor(R.color.azkari_text_secondary));
        }
    }

    private void processVibrateSettings(final View toggleContainer, final ImageButton imBtn, final TextView tvStatus) {
        final SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        int saved = pref.getInt(ApplicationConstants.VIBRATE_PREFERENCES, 1);
        vibrateSettings = (saved == 0) ? 0 : 1;
        updateToggleVisual(toggleContainer, imBtn, tvStatus, vibrateSettings == 1, R.drawable.vibrate_on, R.drawable.vibrate_off);
        View.OnClickListener listener = new View.OnClickListener() { // from class: com.dot.azkari.SettingsActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                SettingsActivity.vibrateSettings = (SettingsActivity.vibrateSettings == 1) ? 0 : 1;
                SharedPreferences.Editor edit = pref.edit();
                edit.putInt(ApplicationConstants.VIBRATE_PREFERENCES, SettingsActivity.vibrateSettings);
                edit.apply();
                SettingsActivity.this.updateToggleVisual(
                        toggleContainer, imBtn, tvStatus,
                        SettingsActivity.vibrateSettings == 1,
                        R.drawable.vibrate_on, R.drawable.vibrate_off);
            }
        };
        if (toggleContainer != null) {
            toggleContainer.setOnClickListener(listener);
        } else if (imBtn != null) {
            imBtn.setOnClickListener(listener);
        }
    }

    private void processSoundSettings(final View toggleContainer, final ImageButton imBtn, final TextView tvStatus) {
        final SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        int saved = pref.getInt(ApplicationConstants.SOUND_PREFERENCES, 1);
        soundSettings = (saved == 0) ? 0 : 1;
        updateToggleVisual(toggleContainer, imBtn, tvStatus, soundSettings == 1, R.drawable.sound, R.drawable.mute);
        View.OnClickListener listener = new View.OnClickListener() { // from class: com.dot.azkari.SettingsActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                SettingsActivity.soundSettings = (SettingsActivity.soundSettings == 1) ? 0 : 1;
                SharedPreferences.Editor edit = pref.edit();
                edit.putInt(ApplicationConstants.SOUND_PREFERENCES, SettingsActivity.soundSettings);
                edit.apply();
                SettingsActivity.this.updateToggleVisual(
                        toggleContainer, imBtn, tvStatus,
                        SettingsActivity.soundSettings == 1,
                        R.drawable.sound, R.drawable.mute);
            }
        };
        if (toggleContainer != null) {
            toggleContainer.setOnClickListener(listener);
        } else if (imBtn != null) {
            imBtn.setOnClickListener(listener);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View initializeSoundVibrateSettings(View v, LayoutInflater inflater, String dataValue) {
        if (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR) {
            v = inflater.inflate(R.layout.settings_menu_item_sound_vibrate_english, (ViewGroup) null);
            TextView txv2 = (TextView) v.findViewById(R.id.txv_soundVibrateSettings_english);
            ImageButton imb2 = (ImageButton) v.findViewById(R.id.imb_soundVibrateSettings_english);
            View toggleContainer = v.findViewById(R.id.toggleContainer);
            TextView tvStatus = (TextView) v.findViewById(R.id.tv_toggle_status);
            txv2.setText(dataValue);
            if (dataValue.equals(getResources().getString(R.string.settings_menu_item_sound))) {
                processSoundSettings(toggleContainer, imb2, tvStatus);
            } else if (dataValue.equals(getResources().getString(R.string.settings_menu_item_vibrate))) {
                processVibrateSettings(toggleContainer, imb2, tvStatus);
            }
        } else {
            v = inflater.inflate(R.layout.settings_menu_item_sound_vibrate_arabic, (ViewGroup) null);
            TextView txv = (TextView) v.findViewById(R.id.txv_soundVibrateSettings);
            ImageButton imb = (ImageButton) v.findViewById(R.id.imb_soundVibrateSettings);
            View toggleContainer = v.findViewById(R.id.toggleContainer);
            TextView tvStatus = (TextView) v.findViewById(R.id.tv_toggle_status);
            if (ApplicationConstants.ARABIC_TYPE_FACE != null) {
                txv.setTypeface(ApplicationConstants.ARABIC_TYPE_FACE);
            }
            txv.setText(ArabicUtilities.reshape(dataValue));
            if (dataValue.equals(getResources().getString(R.string.settings_menu_item_sound))) {
                processSoundSettings(toggleContainer, imb, tvStatus);
            } else if (dataValue.equals(getResources().getString(R.string.settings_menu_item_vibrate))) {
                processVibrateSettings(toggleContainer, imb, tvStatus);
            }
        }
        return v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View initializeLanguageSettings(View v, LayoutInflater inflater, String dataValue) {
        if (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR) {
            v = inflater.inflate(R.layout.settings_menu_item_language_default_tasbeeha_english, (ViewGroup) null);
        } else {
            v = inflater.inflate(R.layout.settings_menu_item_language_default_tasbeeha_arabic, (ViewGroup) null);
        }
        TextView txv = (TextView) v.findViewById(R.id.txv_language_default_tasbeeha);
        Utils.setText(txv, getResources().getString(R.string.settings_menu_item_language));
        Button btn = (Button) v.findViewById(R.id.btn_language_default_tasbeeha);
        if (this.appLanguages != null && this.appLanguages.length > 0) {
            if (this.itemPosition < 0 || this.itemPosition >= this.appLanguages.length) {
                this.itemPosition = 0;
            }
            Utils.setText(btn, this.appLanguages[this.itemPosition]);
        }
        btn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.SettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                if (SettingsActivity.this.appLanguages == null || SettingsActivity.this.appLanguages.length == 0) {
                    return;
                }
                SettingsActivity.this.dismissActiveDialog();
                SettingsActivity.this.activeDialog = DialogHelper.showSingleChoiceDialog(
                        SettingsActivity.this,
                        SettingsActivity.this.getString(R.string.settings_menu_item_language),
                        SettingsActivity.this.appLanguages,
                        SettingsActivity.this.itemPosition,
                        DialogHelper.isRtlLanguage(),
                        null,
                        new DialogHelper.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(int index) {
                                SettingsActivity.this.applyLanguageSelection(index);
                            }
                        });
            }
        });
        return v;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View initializeFontSettings(View v, LayoutInflater inflater, String dataValue) {
        int layoutID;
        final String[] font_size_values = getResources().getStringArray(R.array.fonts_size_value_array);
        SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        final int font_size_index = getIndexOfFontSize(font_size_values, pref.getInt(ApplicationConstants.PRAYERS_TEXT_FONT_SIZE, 17));
        final String[] font_size_name = getResources().getStringArray(R.array.fonts_size_array);
        if (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR) {
            layoutID = R.layout.settings_menu_item_prayer_font_size_englsih;
        } else {
            layoutID = R.layout.settings_menu_item_prayer_font_size_arabic;
        }
        View v2 = inflater.inflate(layoutID, (ViewGroup) null);
        TextView txv = (TextView) v2.findViewById(R.id.txv_FontSize);
        Utils.setText(txv, getResources().getString(R.string.settings_menu_item_font_size));
        Button btn = (Button) v2.findViewById(R.id.btn_FontSize);
        Utils.setText(btn, font_size_name[font_size_index]);
        btn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.SettingsActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                SettingsActivity.this.dismissActiveDialog();
                SettingsActivity.this.activeDialog = DialogHelper.showSingleChoiceDialog(
                        SettingsActivity.this,
                        SettingsActivity.this.getString(R.string.settings_menu_item_font_size),
                        font_size_name,
                        font_size_index,
                        DialogHelper.isRtlLanguage(),
                        null,
                        new DialogHelper.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(int index) {
                                SettingsActivity.this.applyFontSizeSelection(index);
                            }
                        });
            }
        });
        return v2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View initializeFontFace(View v, LayoutInflater inflater, String dataValue) {
        int layoutID;
        if (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR) {
            layoutID = R.layout.settings_menu_app_font_type_english;
        } else {
            layoutID = R.layout.settings_menu_app_font_type_arabic;
        }
        View v2 = inflater.inflate(layoutID, (ViewGroup) null);
        TextView txv = (TextView) v2.findViewById(R.id.txv);
        Utils.setText(txv, getResources().getString(R.string.select_type_face));
        Button btn = (Button) v2.findViewById(R.id.btn_font_type);
        SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        final String[] fontNames = getResources().getStringArray(R.array.Arr_fontsTypeFace);
        int savedIndex = pref.getInt(ApplicationConstants.FONT_TYPE_FACE_PREFERENCES, 0);
        final int typeFaceIndex = (savedIndex >= 0 && savedIndex < fontNames.length) ? savedIndex : 0;
        Utils.setText(btn, fontNames[typeFaceIndex]);
        btn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.SettingsActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View arg0) {
                if (ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
                    ApplicationConstants.initTypeFaces(SettingsActivity.this);
                }
                Typeface[] previews = new Typeface[fontNames.length];
                for (int i = 0; i < fontNames.length && i < ApplicationConstants.SYSTEM_TYPE_FACES.size(); i++) {
                    previews[i] = ApplicationConstants.SYSTEM_TYPE_FACES.get(i);
                }
                SettingsActivity.this.dismissActiveDialog();
                SettingsActivity.this.activeDialog = DialogHelper.showSingleChoiceDialog(
                        SettingsActivity.this,
                        SettingsActivity.this.getString(R.string.FontType),
                        fontNames,
                        typeFaceIndex,
                        DialogHelper.isRtlLanguage(),
                        previews,
                        new DialogHelper.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(int index) {
                                SettingsActivity.this.applyFontTypeSelection(index);
                            }
                        });
            }
        });
        return v2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyFontTypeSelection(int index) {
        if (ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
            ApplicationConstants.initTypeFaces(this);
        }
        if (index >= 0 && index < ApplicationConstants.SYSTEM_TYPE_FACES.size()) {
            ApplicationConstants.ARABIC_TYPE_FACE = ApplicationConstants.SYSTEM_TYPE_FACES.get(index);
            SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
            SharedPreferences.Editor editor = pref.edit();
            editor.putInt(ApplicationConstants.FONT_TYPE_FACE_PREFERENCES, index);
            editor.apply();
            ApplicationConstants.REFILL_GRIDS = true;
            initializeSettingsHeader();
            settingItems();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyFontSizeSelection(int index) {
        String[] font_size_values = getResources().getStringArray(R.array.fonts_size_value_array);
        if (index >= 0 && index < font_size_values.length) {
            SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
            SharedPreferences.Editor ed = pref.edit();
            ed.putInt(ApplicationConstants.PRAYERS_TEXT_FONT_SIZE, Integer.parseInt(font_size_values[index]));
            ed.apply();
            settingItems();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyLanguageSelection(int index) {
        if (this.appLanguages == null || index < 0 || index >= this.appLanguages.length) {
            return;
        }
        this.itemPosition = index;
        int targetLangId = index + 1;
        if (this.appLanguagesData != null && index < this.appLanguagesData.length && this.appLanguagesData[index][0] != null) {
            try {
                targetLangId = Integer.parseInt(this.appLanguagesData[index][0]);
            } catch (NumberFormatException ignored) {
            }
        }
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID != targetLangId) {
            Utils.setApplicationLocaleAndPreferences(this, targetLangId);
            initializeSettingsHeader();
            settingItems();
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == -1 && data != null) {
            String dialog_type = data.getStringExtra(CustomSpinnerDialogExtras.DIALOG_TYPE);
            String checkedIndexStr = data.getStringExtra(CustomSpinnerDialogExtras.CHECKED_INDEX);
            if (dialog_type == null || checkedIndexStr == null) {
                return;
            }
            int index;
            try {
                index = Integer.parseInt(checkedIndexStr);
            } catch (NumberFormatException e) {
                return;
            }
            if (dialog_type.equals("Fonts_Type")) {
                applyFontTypeSelection(index);
                return;
            }
            if (dialog_type.equals("Fonts_Size")) {
                applyFontSizeSelection(index);
                return;
            }
            if (dialog_type.equals(ApplicationConstants.LANGUAGE_PREFERENCES)) {
                applyLanguageSelection(index);
            }
        }
    }

    private int getIndexOfFontSize(String[] font_size_values, int value) {
        if (font_size_values == null) {
            return 0;
        }
        for (int i = 0; i < font_size_values.length; i++) {
            if (font_size_values[i] != null) {
                try {
                    if (Integer.parseInt(font_size_values[i].trim()) == value) {
                        return i;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return 0;
    }

    private void initializeLanguages() {
        Azkar_DB_Adapter.Init(this);
        Azkar_DB_Adapter.open();
        Cursor c = Azkar_DB_Adapter.selectAll_Lanaguages();
        if (c != null) {
            try {
                this.appLanguagesData = (String[][]) Array.newInstance((Class<?>) String.class, c.getCount(), 2);
                this.appLanguages = new String[c.getCount()];
                int i = 0;
                while (c.moveToNext()) {
                    this.appLanguagesData[i][0] = String.valueOf(c.getInt(0));
                    this.appLanguages[i] = c.getString(c.getColumnIndex("LAN_NAME"));
                    this.appLanguagesData[i][1] = c.getString(c.getColumnIndex("LAN_NAME"));
                    i++;
                }
            } finally {
                c.close();
                Azkar_DB_Adapter.close();
            }
        } else {
            Azkar_DB_Adapter.close();
        }
    }

    private void initializeSelectedLanguage() {
        String currentLanguage = getCurrentLanguage(ApplicationConstants.APPLICATION_LANGUAGE_ID);
        if (this.appLanguages != null) {
            for (int i = 0; i < this.appLanguages.length; i++) {
                if (this.appLanguages[i] != null && this.appLanguages[i].equals(currentLanguage)) {
                    this.itemPosition = i;
                    return;
                }
            }
        }
    }

    private String getCurrentLanguage(int id) {
        if (this.appLanguagesData == null) {
            return XmlPullParser.NO_NAMESPACE;
        }
        for (int i = 0; i < this.appLanguagesData.length; i++) {
            if (this.appLanguagesData[i] != null && this.appLanguagesData[i][0] != null) {
                try {
                    if (Integer.parseInt(this.appLanguagesData[i][0]) == id) {
                        return this.appLanguagesData[i][1] != null ? this.appLanguagesData[i][1] : XmlPullParser.NO_NAMESPACE;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return XmlPullParser.NO_NAMESPACE;
    }
}
