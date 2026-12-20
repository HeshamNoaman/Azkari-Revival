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

class NotificationsAdapter extends BaseAdapter {
    private final Context ctx;
    private final LayoutInflater inflater;
    private final ArrayList<Notifications> notificationsSet;

    private static class ViewHolder {
        TextView tvNotificationTime;
        TextView tvZekerTitle;
        ImageView notificationIcon;
        TextView tvStatus;
    }

    public NotificationsAdapter(ArrayList<Notifications> notificationsSet, Context ctx) {
        this.ctx = ctx;
        this.notificationsSet = notificationsSet;
        this.inflater = LayoutInflater.from(ctx);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.notificationsSet != null ? this.notificationsSet.size() : 0;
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
        ViewHolder holder;
        if (convertView == null || !(convertView.getTag() instanceof ViewHolder)) {
            int layoutId = (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR)
                    ? R.layout.notification_list_item_english
                    : R.layout.notification_list_item_arabic;
            convertView = this.inflater.inflate(layoutId, parent, false);
            holder = new ViewHolder();
            holder.tvNotificationTime = (TextView) convertView.findViewById(R.id.tv_notification_time);
            holder.tvZekerTitle = (TextView) convertView.findViewById(R.id.tv_zeker_title);
            holder.notificationIcon = (ImageView) convertView.findViewById(R.id.notification_icon);
            holder.tvStatus = (TextView) convertView.findViewById(R.id.tv_notification_status);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        Notifications item = this.notificationsSet.get(position);
        holder.tvNotificationTime.setTag(item);
        holder.tvZekerTitle.setTag(item);
        holder.notificationIcon.setImageResource(item.getNotificationIcon());
        Utils.setText(holder.tvZekerTitle, item.getNotificationName());
        boolean enabled = Boolean.TRUE.equals(item.getNotificationIsEnabled());
        if (enabled) {
            Utils.setText(holder.tvNotificationTime, item.getNotificationTime());
            holder.tvNotificationTime.setTextColor(this.ctx.getColor(R.color.azkari_primary));
        } else {
            Utils.setText(holder.tvNotificationTime, this.ctx.getString(R.string.NotificationNotSet));
            holder.tvNotificationTime.setTextColor(this.ctx.getColor(R.color.azkari_text_secondary));
        }
        if (holder.tvStatus != null) {
            holder.tvStatus.setBackgroundResource(enabled ? R.drawable.bg_toggle_on : R.drawable.bg_toggle_off);
            holder.tvStatus.setTextColor(this.ctx.getColor(enabled ? R.color.azkari_text_primary : R.color.azkari_text_secondary));
            Utils.setText(holder.tvStatus, this.ctx.getString(enabled ? R.string.setting_on : R.string.setting_off));
        }
        return convertView;
    }
}
