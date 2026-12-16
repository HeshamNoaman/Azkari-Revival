package com.dot.azkari;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.arttech.alarm.preferences.Notifications;
import com.dot.constants.ApplicationConstants;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
class NotificationsAdapter extends BaseAdapter {
    private Context ctx;
    private LayoutInflater inflater;
    private ArrayList<Notifications> notificationsSet;

    public NotificationsAdapter(ArrayList<Notifications> notificationsSet, Context ctx) {
        this.inflater = null;
        this.ctx = ctx;
        this.notificationsSet = notificationsSet;
        this.inflater = (LayoutInflater) ctx.getSystemService("layout_inflater");
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.notificationsSet.size();
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return this.notificationsSet.get(position);
    }

    @Override // android.widget.Adapter
    public long getItemId(int pos) {
        return pos;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        View v;
        if (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR) {
            v = this.inflater.inflate(R.layout.notification_list_item_english, parent, false);
        } else {
            v = this.inflater.inflate(R.layout.notification_list_item_arabic, parent, false);
        }
        Notifications item = this.notificationsSet.get(position);
        TextView tvNotificationTime = (TextView) v.findViewById(R.id.tv_notification_time);
        TextView tvZekerTitle = (TextView) v.findViewById(R.id.tv_zeker_title);
        ImageView notification_Icon = (ImageView) v.findViewById(R.id.notification_icon);
        TextView tvStatus = (TextView) v.findViewById(R.id.tv_notification_status);
        tvNotificationTime.setTag(item);
        tvZekerTitle.setTag(item);
        notification_Icon.setImageResource(item.getNotificationIcon());
        Utils.setText(tvZekerTitle, item.getNotificationName());
        boolean enabled = Boolean.TRUE.equals(item.getNotificationIsEnabled());
        if (enabled) {
            Utils.setText(tvNotificationTime, item.getNotificationTime());
            tvNotificationTime.setTextColor(this.ctx.getColor(R.color.azkari_primary));
        } else {
            Utils.setText(tvNotificationTime, this.ctx.getString(R.string.NotificationNotSet));
            tvNotificationTime.setTextColor(this.ctx.getColor(R.color.azkari_text_secondary));
        }
        if (tvStatus != null) {
            tvStatus.setBackgroundResource(enabled ? R.drawable.bg_toggle_on : R.drawable.bg_toggle_off);
            tvStatus.setTextColor(this.ctx.getColor(enabled ? R.color.azkari_text_primary : R.color.azkari_text_secondary));
            Utils.setText(tvStatus, this.ctx.getString(enabled ? R.string.setting_on : R.string.setting_off));
        }
        return v;
    }
}
