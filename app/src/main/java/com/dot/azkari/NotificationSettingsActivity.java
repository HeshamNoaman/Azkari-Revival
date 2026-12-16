package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.TimePicker;
import com.arttech.alarm.preferences.Notifications;
import com.arttech.alarm.preferences.NotificationsManager;
import com.dot.constants.ApplicationConstants;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class NotificationSettingsActivity extends Activity {
    Notifications SelectedNotification = null;
    final int TIME_PICKER_DIALOG_ID = 100;
    private Dialog timePickerDialog;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.notification_settings);
        ensureNotificationChannel();
        checkNotificationPermission();
        setListViewProperties();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        dismissTimePickerDialog();
        super.onDestroy();
    }

    private void dismissTimePickerDialog() {
        if (this.timePickerDialog != null && this.timePickerDialog.isShowing()) {
            try {
                this.timePickerDialog.dismiss();
            } catch (Exception ignored) {
            }
        }
        this.timePickerDialog = null;
    }

    private void ensureNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationManager nm = (android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                android.app.NotificationChannel channel = new android.app.NotificationChannel(
                    com.buzzbox.mob.android.scheduler.ScheduledService.NOTIFICATION_CHANNEL_ID,
                    "Azkari Reminders",
                    android.app.NotificationManager.IMPORTANCE_DEFAULT
                );
                channel.setDescription("Reminders for morning, evening, and daily Azkar");
                nm.createNotificationChannel(channel);
            }
        }
    }

    private void checkNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Utils.getToast(this, getString(R.string.notification_permission_required), R.drawable.failed, 1).show();
            }
        }
    }

    private void setListViewProperties() {
        boolean isRtl = DialogHelper.isRtlLanguage();
        TextView TvActivityTitle = (TextView) findViewById(R.id.txv_notification_settings_Header);
        TvActivityTitle.setGravity(isRtl
                ? (Gravity.RIGHT | Gravity.CENTER_VERTICAL)
                : (Gravity.LEFT | Gravity.CENTER_VERTICAL));
        Utils.setText(TvActivityTitle, getString(R.string.notificationsSettings));
        TextView txv_disable_hint = (TextView) findViewById(R.id.txv_disable_hint);
        if (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR) {
            txv_disable_hint.setGravity(Gravity.LEFT);
        } else {
            txv_disable_hint.setGravity(Gravity.RIGHT);
        }
        Utils.setText(txv_disable_hint, getString(R.string.disableNotifications));
        final ListView lv_items = (ListView) findViewById(R.id.lv_notifications);
        ArrayList<Notifications> notifications = NotificationsManager.getNotifications(getBaseContext());
        lv_items.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.dot.azkari.NotificationSettingsActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View view, int position, long arg3) {
                TextView tv = (TextView) view.findViewById(R.id.tv_zeker_title);
                if (tv != null && tv.getTag() instanceof Notifications) {
                    NotificationSettingsActivity.this.SelectedNotification = (Notifications) tv.getTag();
                    NotificationSettingsActivity.this.showTimePickerDialog();
                }
            }
        });
        lv_items.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() { // from class: com.dot.azkari.NotificationSettingsActivity.2
            @Override // android.widget.AdapterView.OnItemLongClickListener
            public boolean onItemLongClick(AdapterView<?> arg0, View view, int arg2, long arg3) {
                Notifications selected = (Notifications) lv_items.getItemAtPosition(arg2);
                if (selected == null || !selected.getNotificationIsEnabled().booleanValue()) {
                    return false;
                }
                selected.setNotificationIsEnabled(false);
                Utils.getToast(NotificationSettingsActivity.this, NotificationSettingsActivity.this.getString(R.string.NotificationDisabled), R.drawable.success, 0).show();
                NotificationsManager.saveChanges(NotificationSettingsActivity.this.getBaseContext(), selected, null);
                ListView lv = (ListView) NotificationSettingsActivity.this.findViewById(R.id.lv_notifications);
                ArrayList<Notifications> notifications2 = NotificationsManager.getNotifications(NotificationSettingsActivity.this.getBaseContext());
                lv.setAdapter((ListAdapter) new NotificationsAdapter(notifications2, NotificationSettingsActivity.this.getBaseContext()));
                return true;
            }
        });
        lv_items.setAdapter((ListAdapter) new NotificationsAdapter(notifications, getBaseContext()));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTimePickerDialog() {
        if (this.SelectedNotification == null) {
            return;
        }
        dismissTimePickerDialog();
        final Notifications targetNotification = this.SelectedNotification;
        boolean isRtl = DialogHelper.isRtlLanguage();
        LayoutInflater layoutInflater = (LayoutInflater) getSystemService("layout_inflater");
        final View timePickerDialogLayout = layoutInflater.inflate(R.layout.time_picker_dialog, (ViewGroup) null);
        timePickerDialogLayout.setLayoutDirection(isRtl
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);

        TextView tvTitle = (TextView) timePickerDialogLayout.findViewById(R.id.tvAlarmDialogTitle);
        if (tvTitle != null) {
            String notifTitle = targetNotification.getNotificationName();
            if (notifTitle == null || notifTitle.trim().isEmpty()) {
                notifTitle = getString(R.string.setAlarm);
            }
            tvTitle.setText(notifTitle);
            tvTitle.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);
        }

        TextView tvSubtitle = (TextView) timePickerDialogLayout.findViewById(R.id.tvAlarmDialogSubtitle);
        if (tvSubtitle != null) {
            tvSubtitle.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);
        }

        final TimePicker timePicker = (TimePicker) timePickerDialogLayout.findViewById(R.id.tp_notification_time);
        timePicker.setIs24HourView(false);

        int initHour = 0;
        int initMinute = 0;
        try {
            String[] date = Utils.convertTo24Hour(targetNotification.getNotificationTime()).split(",");
            if (date.length >= 2) {
                initHour = Integer.parseInt(date[0].trim());
                initMinute = Integer.parseInt(date[1].trim());
            }
        } catch (Exception ignored) {
        }
        timePicker.setHour(initHour);
        timePicker.setMinute(initMinute);
        styleTimePicker(timePicker, timePickerDialogLayout);

        timePickerDialogLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NotificationSettingsActivity.this.commitTimePickerEdits(timePicker, timePickerDialogLayout);
            }
        });
        timePickerDialogLayout.requestFocus();

        final Dialog dialog = DialogHelper.createDialog(this, timePickerDialogLayout, false);
        dialog.setCancelable(true);

        Button cancelBtn = (Button) timePickerDialogLayout.findViewById(R.id.btn_cancel_alarm);
        Button okBtn = (Button) timePickerDialogLayout.findViewById(R.id.btn_set_alarm);

        cancelBtn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.NotificationSettingsActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NotificationSettingsActivity.this.hideSoftInput(timePickerDialogLayout);
                dialog.dismiss();
                NotificationSettingsActivity.this.timePickerDialog = null;
            }
        });
        okBtn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.NotificationSettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NotificationSettingsActivity.this.commitTimePickerEdits(timePicker, timePickerDialogLayout);
                if (targetNotification == null) {
                    dialog.dismiss();
                    NotificationSettingsActivity.this.timePickerDialog = null;
                    return;
                }
                int hour = timePicker.getHour();
                int minute = timePicker.getMinute();
                dialog.dismiss();
                NotificationSettingsActivity.this.timePickerDialog = null;
                String _12HourFormat = Utils.convertTo12Hour(hour, Integer.valueOf(minute));
                targetNotification.setNotificationTime(_12HourFormat);
                targetNotification.setNotificationIsEnabled(true);
                NotificationsManager.saveChanges(NotificationSettingsActivity.this.getBaseContext(), targetNotification, timePicker);
                ListView lv = (ListView) NotificationSettingsActivity.this.findViewById(R.id.lv_notifications);
                ArrayList<Notifications> notifications = NotificationsManager.getNotifications(NotificationSettingsActivity.this.getBaseContext());
                lv.setAdapter((ListAdapter) new NotificationsAdapter(notifications, NotificationSettingsActivity.this.getBaseContext()));
                Utils.getToast(NotificationSettingsActivity.this, NotificationSettingsActivity.this.getString(R.string.DoneNotificationSet), R.drawable.success, 0).show();
                NotificationSettingsActivity.this.SelectedNotification = null;
            }
        });

        this.timePickerDialog = dialog;
        DialogHelper.showCentered(dialog, this);
        Window window = dialog.getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                            | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    private void commitTimePickerEdits(TimePicker timePicker, View focusSink) {
        if (timePicker != null) {
            timePicker.clearFocus();
        }
        if (focusSink != null) {
            focusSink.requestFocus();
            hideSoftInput(focusSink);
        }
    }

    private void hideSoftInput(View view) {
        if (view == null) {
            return;
        }
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private void styleTimePicker(View view, final View focusSink) {
        if (view == null) {
            return;
        }
        float density = getResources().getDisplayMetrics().density;
        int screenWidthDp = density > 0f
                ? Math.round(getResources().getDisplayMetrics().widthPixels / density)
                : 360;
        boolean compactWidth = screenWidthDp <= 340;
        float digitSp = compactWidth ? 22f : 26f;
        float amPmSp = compactWidth ? 17f : 20f;
        int digitWidthDp = compactWidth ? 58 : 70;
        int amPmWidthDp = compactWidth ? 64 : 76;

        if (view instanceof NumberPicker) {
            NumberPicker np = (NumberPicker) view;
            String[] displayed = np.getDisplayedValues();
            boolean isAmPm = (np.getMaxValue() <= 1) || (displayed != null && displayed.length == 2);
            float textSp = isAmPm ? amPmSp : digitSp;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                np.setTextSize(TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_SP, textSp, getResources().getDisplayMetrics()));
                np.setTextColor(getColor(R.color.azkari_text_primary));
                np.setSelectionDividerHeight(DialogHelper.dp(this, 2));
            }
            np.setPadding(
                    DialogHelper.dp(this, 4),
                    np.getPaddingTop(),
                    DialogHelper.dp(this, 4),
                    np.getPaddingBottom());
            ViewGroup.LayoutParams lp = np.getLayoutParams();
            if (lp != null) {
                lp.width = DialogHelper.dp(this, isAmPm ? amPmWidthDp : digitWidthDp);
                np.setLayoutParams(lp);
            }
            if (isAmPm) {
                np.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
            } else {
                np.setDescendantFocusability(NumberPicker.FOCUS_AFTER_DESCENDANTS);
            }
            for (int i = 0; i < np.getChildCount(); i++) {
                View child = np.getChildAt(i);
                if (child instanceof EditText) {
                    EditText et = (EditText) child;
                    et.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSp);
                    et.setTextColor(getColor(R.color.azkari_text_primary));
                    et.setTypeface(Typeface.DEFAULT_BOLD);
                    et.setGravity(Gravity.CENTER);
                    et.setPadding(0, et.getPaddingTop(), 0, et.getPaddingBottom());
                    if (isAmPm) {
                        et.setFocusable(false);
                        et.setFocusableInTouchMode(false);
                        et.setInputType(InputType.TYPE_NULL);
                    } else {
                        et.setFocusable(true);
                        et.setFocusableInTouchMode(true);
                        et.setCursorVisible(true);
                        et.setSelectAllOnFocus(true);
                        et.setHighlightColor(0x557CC4FA);
                        et.setInputType(InputType.TYPE_CLASS_NUMBER);
                        et.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                            @Override
                            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                                if (actionId == EditorInfo.IME_ACTION_DONE) {
                                    TimePicker tp = focusSink != null
                                            ? (TimePicker) focusSink.findViewById(R.id.tp_notification_time)
                                            : null;
                                    NotificationSettingsActivity.this.commitTimePickerEdits(tp, focusSink);
                                    return true;
                                }
                                return false;
                            }
                        });
                    }
                }
            }
            return;
        }
        if (view instanceof TextView && !(view instanceof EditText)) {
            TextView tv = (TextView) view;
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, digitSp);
            tv.setTextColor(getColor(R.color.azkari_primary));
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                styleTimePicker(vg.getChildAt(i), focusSink);
            }
        }
    }
}
