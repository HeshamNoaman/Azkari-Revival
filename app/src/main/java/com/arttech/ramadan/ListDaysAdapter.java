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
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class ListDaysAdapter extends BaseAdapter {
    private final Context ctx;
    private final ArrayList<Day> list;
    private Map<Integer, Integer> progressMap;

    public ListDaysAdapter(Context ctx, ArrayList<Day> list) {
        this(ctx, list, null);
    }

    public ListDaysAdapter(Context ctx, ArrayList<Day> list, Map<Integer, Integer> progressMap) {
        this.ctx = ctx;
        this.list = list;
        this.progressMap = progressMap;
    }

    public void updateProgressMap(Map<Integer, Integer> progressMap) {
        this.progressMap = progressMap;
        notifyDataSetChanged();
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
        return idx;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(this.ctx).inflate(R.layout.task_days, parent, false);
        }
        Day day = this.list.get(position);
        TextView tv = (TextView) convertView.findViewById(R.id.tvDay);
        convertView.setTag(Integer.valueOf(day.getID()));
        ProgressBar progress = (ProgressBar) convertView.findViewById(R.id.Progress);
        progress.setMax(100);
        Utils.setTypeFace(tv);
        Utils.setText(tv, day.getName());

        int percentage;
        if (this.progressMap != null) {
            Integer cached = this.progressMap.get(Integer.valueOf(day.getID()));
            percentage = cached != null ? cached.intValue() : 0;
        } else {
            percentage = (int) (TasksDBAdapter.getInstance(this.ctx).GetDayProgress(day) / 10.0f);
        }
        percentage = Math.max(0, Math.min(100, percentage));

        progress.setProgress(percentage);
        ImageView imgIcon = (ImageView) convertView.findViewById(R.id.img_icon);
        int resId = this.ctx.getResources().getIdentifier("ramadan" + day.getID(), "drawable", this.ctx.getPackageName());
        if (resId != 0) {
            imgIcon.setImageResource(resId);
        }
        TextView tvPrecentage = (TextView) convertView.findViewById(R.id.tvPrecentage);
        tvPrecentage.setText(String.format(Locale.US, "%d%%", Integer.valueOf(percentage)));
        tvPrecentage.setTextColor(this.ctx.getColor(
                percentage > 0 ? R.color.azkari_emerald_bright : R.color.azkari_text_muted));
        return convertView;
    }
}
