package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.dot.adapter.database.Azkar_DB_Adapter;
import com.dot.constants.ApplicationConstants;
import java.lang.reflect.Array;

public class SettingsActivity extends Activity {
    private static final int TYPE_TOGGLE = 0;
    private static final int TYPE_LANGUAGE = 1;
    private static final int TYPE_FONT_SIZE = 2;
    private static final int TYPE_FONT_FACE = 3;

    private int soundSettings;
    private int vibrateSettings;
    private Dialog activeDialog;
    private String[] appLanguages;
    private String[][] appLanguagesData;
    private SettingsMenuAdapter settingsAdapter;
    private ListView settingsList;
    private int itemPosition = 0;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.setCurrentLocaleFromShared(this);
        setContentView(R.layout.settings);
        getWindow().getDecorView().setLayoutDirection(
                DialogHelper.isRtlLanguage() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        ApplicationConstants.initTypeFaces(this);
        ApplicationConstants.SetTypeFace(getAssets(), this);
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
        String[] dataDependingOnLanguage = (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1)
                ? getResources().getStringArray(R.array.ArabicSettings)
                : getResources().getStringArray(R.array.EnglishSettings);
        this.settingsAdapter = new SettingsMenuAdapter(dataDependingOnLanguage);
        this.settingsList.setAdapter((ListAdapter) this.settingsAdapter);
    }

    private void initializeSettingsHeader() {
        TextView txt = (TextView) findViewById(R.id.txv_settingsHeader);
        txt.setTypeface(null);
        txt.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        Utils.setText(txt, getString(R.string.settings_Option_Item));
    }

    private static class ToggleHolder {
        TextView tvTitle;
        ImageButton imBtn;
        View toggleContainer;
        TextView tvStatus;
    }

    private static class PickerHolder {
        TextView tvTitle;
        Button btnValue;
    }

    private class SettingsMenuAdapter extends BaseAdapter {
        private final String[] data;
        private final LayoutInflater inflater;

        public SettingsMenuAdapter(String[] data) {
            this.data = data;
            this.inflater = LayoutInflater.from(SettingsActivity.this);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.data != null ? this.data.length : 0;
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return this.data[position];
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getViewTypeCount() {
            return 4;
        }

        @Override // android.widget.BaseAdapter, android.widget.Adapter
        public int getItemViewType(int position) {
            String value = this.data[position];
            if (value.equals(getString(R.string.settings_menu_item_language))) {
                return TYPE_LANGUAGE;
            }
            if (value.equals(getString(R.string.settings_menu_item_font_size))) {
                return TYPE_FONT_SIZE;
            }
            if (value.equals(getString(R.string.FontType))) {
                return TYPE_FONT_FACE;
            }
            return TYPE_TOGGLE;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            String dataValue = this.data[position];
            int viewType = getItemViewType(position);
            switch (viewType) {
                case TYPE_LANGUAGE:
                    return initializeLanguageSettings(convertView, this.inflater, parent);
                case TYPE_FONT_SIZE:
                    return initializeFontSettings(convertView, this.inflater, parent);
                case TYPE_FONT_FACE:
                    return initializeFontFace(convertView, this.inflater, parent);
                default:
                    return initializeSoundVibrateSettings(convertView, this.inflater, parent, dataValue);
            }
        }
    }

    private void updateToggleVisual(View toggleContainer, ImageButton imBtn, TextView tvStatus, boolean enabled, int onDrawable, int offDrawable) {
        if (toggleContainer != null) {
            toggleContainer.setBackgroundResource(enabled ? R.drawable.bg_toggle_on : R.drawable.bg_toggle_off);
        }
        if (imBtn != null) {
            imBtn.setImageResource(enabled ? onDrawable : offDrawable);
            imBtn.setImageTintList(ColorStateList.valueOf(enabled ? Color.WHITE : getColor(R.color.azkari_text_secondary)));
        }
        if (tvStatus != null) {
            Utils.setText(tvStatus, getString(enabled ? R.string.setting_on : R.string.setting_off));
            tvStatus.setTextColor(enabled ? Color.WHITE : getColor(R.color.azkari_text_secondary));
        }
    }

    private void processVibrateSettings(final View toggleContainer, final ImageButton imBtn, final TextView tvStatus) {
        final SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        int saved = pref.getInt(ApplicationConstants.VIBRATE_PREFERENCES, 0);
        this.vibrateSettings = (saved == 1) ? 1 : 0;
        updateToggleVisual(toggleContainer, imBtn, tvStatus, this.vibrateSettings == 1, R.drawable.vibrate_on, R.drawable.vibrate_off);
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                SettingsActivity.this.vibrateSettings = (SettingsActivity.this.vibrateSettings == 1) ? 0 : 1;
                pref.edit().putInt(ApplicationConstants.VIBRATE_PREFERENCES, SettingsActivity.this.vibrateSettings).apply();
                SettingsActivity.this.updateToggleVisual(
                        toggleContainer, imBtn, tvStatus,
                        SettingsActivity.this.vibrateSettings == 1,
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
        int saved = pref.getInt(ApplicationConstants.SOUND_PREFERENCES, 0);
        this.soundSettings = (saved == 1) ? 1 : 0;
        updateToggleVisual(toggleContainer, imBtn, tvStatus, this.soundSettings == 1, R.drawable.sound, R.drawable.mute);
        View.OnClickListener listener = new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                SettingsActivity.this.soundSettings = (SettingsActivity.this.soundSettings == 1) ? 0 : 1;
                pref.edit().putInt(ApplicationConstants.SOUND_PREFERENCES, SettingsActivity.this.soundSettings).apply();
                SettingsActivity.this.updateToggleVisual(
                        toggleContainer, imBtn, tvStatus,
                        SettingsActivity.this.soundSettings == 1,
                        R.drawable.sound, R.drawable.mute);
            }
        };
        if (toggleContainer != null) {
            toggleContainer.setOnClickListener(listener);
        } else if (imBtn != null) {
            imBtn.setOnClickListener(listener);
        }
    }

    private View initializeSoundVibrateSettings(View convertView, LayoutInflater inflater, ViewGroup parent, String dataValue) {
        boolean isLtr = ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR;
        ToggleHolder holder;
        if (convertView == null || !(convertView.getTag() instanceof ToggleHolder)) {
            int layoutId = isLtr
                    ? R.layout.settings_menu_item_sound_vibrate_english
                    : R.layout.settings_menu_item_sound_vibrate_arabic;
            convertView = inflater.inflate(layoutId, parent, false);
            holder = new ToggleHolder();
            holder.tvTitle = (TextView) convertView.findViewById(
                    isLtr ? R.id.txv_soundVibrateSettings_english : R.id.txv_soundVibrateSettings);
            holder.imBtn = (ImageButton) convertView.findViewById(
                    isLtr ? R.id.imb_soundVibrateSettings_english : R.id.imb_soundVibrateSettings);
            holder.toggleContainer = convertView.findViewById(R.id.toggleContainer);
            holder.tvStatus = (TextView) convertView.findViewById(R.id.tv_toggle_status);
            convertView.setTag(holder);
        } else {
            holder = (ToggleHolder) convertView.getTag();
        }
        Utils.setText(holder.tvTitle, dataValue);
        if (dataValue.equals(getString(R.string.settings_menu_item_sound))) {
            processSoundSettings(holder.toggleContainer, holder.imBtn, holder.tvStatus);
        } else if (dataValue.equals(getString(R.string.settings_menu_item_vibrate))) {
            processVibrateSettings(holder.toggleContainer, holder.imBtn, holder.tvStatus);
        }
        return convertView;
    }

    private View initializeLanguageSettings(View convertView, LayoutInflater inflater, ViewGroup parent) {
        boolean isLtr = ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR;
        PickerHolder holder;
        if (convertView == null || !(convertView.getTag() instanceof PickerHolder)) {
            int layoutId = isLtr
                    ? R.layout.settings_menu_item_language_default_tasbeeha_english
                    : R.layout.settings_menu_item_language_default_tasbeeha_arabic;
            convertView = inflater.inflate(layoutId, parent, false);
            holder = new PickerHolder();
            holder.tvTitle = (TextView) convertView.findViewById(R.id.txv_language_default_tasbeeha);
            holder.btnValue = (Button) convertView.findViewById(R.id.btn_language_default_tasbeeha);
            convertView.setTag(holder);
        } else {
            holder = (PickerHolder) convertView.getTag();
        }
        Utils.setText(holder.tvTitle, getString(R.string.settings_menu_item_language));
        if (this.appLanguages != null && this.appLanguages.length > 0) {
            if (this.itemPosition < 0 || this.itemPosition >= this.appLanguages.length) {
                this.itemPosition = 0;
            }
            Utils.setText(holder.btnValue, this.appLanguages[this.itemPosition]);
        }
        holder.btnValue.setOnClickListener(new View.OnClickListener() {
            @Override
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
        return convertView;
    }

    private View initializeFontSettings(View convertView, LayoutInflater inflater, ViewGroup parent) {
        boolean isLtr = ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR;
        final String[] fontSizeValues = getResources().getStringArray(R.array.fonts_size_value_array);
        SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        final int fontSizeIndex = getIndexOfFontSize(fontSizeValues, pref.getInt(ApplicationConstants.PRAYERS_TEXT_FONT_SIZE, 17));
        final String[] fontSizeName = getResources().getStringArray(R.array.fonts_size_array);
        PickerHolder holder;
        if (convertView == null || !(convertView.getTag() instanceof PickerHolder)) {
            int layoutId = isLtr
                    ? R.layout.settings_menu_item_prayer_font_size_englsih
                    : R.layout.settings_menu_item_prayer_font_size_arabic;
            convertView = inflater.inflate(layoutId, parent, false);
            holder = new PickerHolder();
            holder.tvTitle = (TextView) convertView.findViewById(R.id.txv_FontSize);
            holder.btnValue = (Button) convertView.findViewById(R.id.btn_FontSize);
            convertView.setTag(holder);
        } else {
            holder = (PickerHolder) convertView.getTag();
        }
        Utils.setText(holder.tvTitle, getString(R.string.settings_menu_item_font_size));
        Utils.setText(holder.btnValue, fontSizeName[fontSizeIndex]);
        holder.btnValue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                SettingsActivity.this.dismissActiveDialog();
                SettingsActivity.this.activeDialog = DialogHelper.showSingleChoiceDialog(
                        SettingsActivity.this,
                        SettingsActivity.this.getString(R.string.settings_menu_item_font_size),
                        fontSizeName,
                        fontSizeIndex,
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
        return convertView;
    }

    private View initializeFontFace(View convertView, LayoutInflater inflater, ViewGroup parent) {
        boolean isLtr = ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR;
        PickerHolder holder;
        if (convertView == null || !(convertView.getTag() instanceof PickerHolder)) {
            int layoutId = isLtr
                    ? R.layout.settings_menu_app_font_type_english
                    : R.layout.settings_menu_app_font_type_arabic;
            convertView = inflater.inflate(layoutId, parent, false);
            holder = new PickerHolder();
            holder.tvTitle = (TextView) convertView.findViewById(R.id.txv);
            holder.btnValue = (Button) convertView.findViewById(R.id.btn_font_type);
            convertView.setTag(holder);
        } else {
            holder = (PickerHolder) convertView.getTag();
        }
        Utils.setText(holder.tvTitle, getString(R.string.select_type_face));
        SharedPreferences pref = getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0);
        final String[] fontNames = getResources().getStringArray(R.array.Arr_fontsTypeFace);
        int savedIndex = pref.getInt(ApplicationConstants.FONT_TYPE_FACE_PREFERENCES, 0);
        final int typeFaceIndex = (savedIndex >= 0 && savedIndex < fontNames.length) ? savedIndex : 0;
        Utils.setText(holder.btnValue, fontNames[typeFaceIndex]);
        holder.btnValue.setOnClickListener(new View.OnClickListener() {
            @Override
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
        return convertView;
    }

    private void applyFontTypeSelection(int index) {
        if (ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
            ApplicationConstants.initTypeFaces(this);
        }
        if (index >= 0 && index < ApplicationConstants.SYSTEM_TYPE_FACES.size()) {
            ApplicationConstants.ARABIC_TYPE_FACE = ApplicationConstants.SYSTEM_TYPE_FACES.get(index);
            getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0)
                    .edit()
                    .putInt(ApplicationConstants.FONT_TYPE_FACE_PREFERENCES, index)
                    .apply();
            ApplicationConstants.REFILL_GRIDS = true;
            initializeSettingsHeader();
            settingItems();
            WidgetProvider.renderAllWidgets(getApplicationContext());
        }
    }

    private void applyFontSizeSelection(int index) {
        String[] fontSizeValues = getResources().getStringArray(R.array.fonts_size_value_array);
        if (index >= 0 && index < fontSizeValues.length) {
            getSharedPreferences(ApplicationConstants.APPLICATION_PREFERENCES, 0)
                    .edit()
                    .putInt(ApplicationConstants.PRAYERS_TEXT_FONT_SIZE, Integer.parseInt(fontSizeValues[index]))
                    .apply();
            settingItems();
        }
    }

    private void applyLanguageSelection(int index) {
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
            getWindow().getDecorView().setLayoutDirection(
                    DialogHelper.isRtlLanguage() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
            initializeSettingsHeader();
            settingItems();
            WidgetProvider.renderAllWidgets(getApplicationContext());
        }
    }

    private int getIndexOfFontSize(String[] fontSizeValues, int value) {
        if (fontSizeValues == null) {
            return 0;
        }
        for (int i = 0; i < fontSizeValues.length; i++) {
            if (fontSizeValues[i] != null) {
                try {
                    if (Integer.parseInt(fontSizeValues[i].trim()) == value) {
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
                this.appLanguagesData = (String[][]) Array.newInstance(String.class, c.getCount(), 2);
                this.appLanguages = new String[c.getCount()];
                int i = 0;
                int nameCol = c.getColumnIndexOrThrow("LAN_NAME");
                while (c.moveToNext()) {
                    this.appLanguagesData[i][0] = String.valueOf(c.getInt(0));
                    this.appLanguages[i] = c.getString(nameCol);
                    this.appLanguagesData[i][1] = c.getString(nameCol);
                    i++;
                }
            } finally {
                c.close();
            }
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
            return "";
        }
        for (String[] row : this.appLanguagesData) {
            if (row[0] != null && row[0].equals(String.valueOf(id))) {
                return row[1] != null ? row[1] : "";
            }
        }
        return "";
    }
}
