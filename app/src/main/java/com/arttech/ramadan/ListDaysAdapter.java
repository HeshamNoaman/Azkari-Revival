package com.arttech.ramadan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.dot.azkari.R;
import com.dot.azkari.Utils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ListDaysAdapter extends BaseAdapter {
    private static final Map<Integer, Integer> DAY_ICON_CACHE = new HashMap<>();

    private final Context ctx;
    private final LayoutInflater inflater;
    private final ArrayList<Day> list;
    private Map<Integer, Integer> progressMap;

    private static class ViewHolder {
        TextView tvDay;
        ProgressBar progress;
        ImageView imgIcon;
        TextView tvPercentage;
    }

    public ListDaysAdapter(Context ctx, ArrayList<Day> list) {
        this(ctx, list, null);
    }

    public ListDaysAdapter(Context ctx, ArrayList<Day> list, Map<Integer, Integer> progressMap) {
        this.ctx = ctx;
        this.inflater = LayoutInflater.from(ctx);
        this.list = list;
        this.progressMap = progressMap;
    }

    public void updateProgressMap(Map<Integer, Integer> progressMap) {
        this.progressMap = progressMap;
        notifyDataSetChanged();
    }

    private int resolveDayIcon(int dayId) {
        Integer cached = DAY_ICON_CACHE.get(Integer.valueOf(dayId));
        if (cached != null) {
            return cached.intValue();
        }
        int resId = this.ctx.getResources().getIdentifier("ramadan" + dayId, "drawable", this.ctx.getPackageName());
        DAY_ICON_CACHE.put(Integer.valueOf(dayId), Integer.valueOf(resId));
        return resId;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.list != null ? this.list.size() : 0;
    }

    @Override // android.widget.Adapter
    public Day getItem(int idx) {
        return this.list.get(idx);
    }

    @Override // android.widget.Adapter
    public long getItemId(int idx) {
        return this.list != null && idx >= 0 && idx < this.list.size() ? this.list.get(idx).getID() : idx;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null || !(convertView.getTag(R.id.tvDay) instanceof ViewHolder)) {
            convertView = this.inflater.inflate(R.layout.task_days, parent, false);
            holder = new ViewHolder();
            holder.tvDay = (TextView) convertView.findViewById(R.id.tvDay);
            holder.progress = (ProgressBar) convertView.findViewById(R.id.Progress);
            holder.imgIcon = (ImageView) convertView.findViewById(R.id.img_icon);
            holder.tvPercentage = (TextView) convertView.findViewById(R.id.tvPrecentage);
            convertView.setTag(R.id.tvDay, holder);
        } else {
            holder = (ViewHolder) convertView.getTag(R.id.tvDay);
        }
        Day day = this.list.get(position);
        convertView.setTag(Integer.valueOf(day.getID()));
        holder.progress.setMax(100);
        Utils.setTypeFace(holder.tvDay);
        Utils.setText(holder.tvDay, day.getName());

        int percentage = 0;
        if (this.progressMap != null) {
            Integer cached = this.progressMap.get(Integer.valueOf(day.getID()));
            percentage = cached != null ? cached.intValue() : 0;
        }
        percentage = Math.max(0, Math.min(100, percentage));

        holder.progress.setProgress(percentage);
        int resId = resolveDayIcon(day.getID());
        if (resId != 0) {
            holder.imgIcon.setImageResource(resId);
        } else {
            holder.imgIcon.setImageDrawable(null);
        }
        holder.tvPercentage.setText(String.format(Locale.US, "%d%%", Integer.valueOf(percentage)));
        holder.tvPercentage.setTextColor(this.ctx.getColor(
                percentage > 0 ? R.color.azkari_emerald_bright : R.color.azkari_text_muted));
        return convertView;
    }
}
