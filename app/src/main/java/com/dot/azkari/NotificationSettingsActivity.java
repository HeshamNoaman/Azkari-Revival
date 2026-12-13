package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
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
                Utils.getToast(this, "Notification permission is required to receive Azkar reminders", R.drawable.failed, 1).show();
            }
        }
    }

    private void setListViewProperties() {
        TextView TvActivityTitle = (TextView) findViewById(R.id.txv_notification_settings_Header);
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
        LayoutInflater layoutInflater = (LayoutInflater) getSystemService("layout_inflater");
        final View timePickerDialogLayout = layoutInflater.inflate(R.layout.time_picker_dialog, (ViewGroup) null);
        timePickerDialogLayout.setLayoutDirection(DialogHelper.isRtlLanguage()
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR);

        TextView tvTitle = (TextView) timePickerDialogLayout.findViewById(R.id.tvAlarmDialogTitle);
        if (tvTitle != null) {
            String notifTitle = targetNotification.getNotificationName();
            if (notifTitle == null || notifTitle.trim().isEmpty()) {
                notifTitle = getString(R.string.setAlarm);
            }
            tvTitle.setText(notifTitle);
        }

        final TextView tvPreview = (TextView) timePickerDialogLayout.findViewById(R.id.tvAlarmTimePreview);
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

        if (tvPreview != null) {
            String initialFormatted = Utils.convertTo12Hour(initHour, Integer.valueOf(initMinute));
            tvPreview.setText(getString(R.string.alarm_daily_at, initialFormatted));
        }

        timePicker.setOnTimeChangedListener(new TimePicker.OnTimeChangedListener() {
            @Override
            public void onTimeChanged(TimePicker view, int hourOfDay, int minute) {
                if (tvPreview != null) {
                    String formatted = Utils.convertTo12Hour(hourOfDay, Integer.valueOf(minute));
                    tvPreview.setText(NotificationSettingsActivity.this.getString(R.string.alarm_daily_at, formatted));
                }
            }
        });

        final Dialog dialog = DialogHelper.createDialog(this, timePickerDialogLayout, false);
        dialog.setCancelable(true);

        Button cancelBtn = (Button) timePickerDialogLayout.findViewById(R.id.btn_cancel_alarm);
        Button okBtn = (Button) timePickerDialogLayout.findViewById(R.id.btn_set_alarm);

        cancelBtn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.NotificationSettingsActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                dialog.dismiss();
                NotificationSettingsActivity.this.timePickerDialog = null;
            }
        });
        okBtn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.NotificationSettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (targetNotification == null) {
                    dialog.dismiss();
                    NotificationSettingsActivity.this.timePickerDialog = null;
                    return;
                }
                timePicker.clearFocus();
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
    }
}
