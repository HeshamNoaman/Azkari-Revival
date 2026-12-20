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

public class ListTasksCategoriesMaster extends BaseAdapter {
    private static final Map<String, Integer> ICON_CACHE = new HashMap<>();

    private final Context ctx;
    private final LayoutInflater inflater;
    private final ArrayList<TaskType> list;
    private Map<Integer, TasksDBAdapter.CategoryProgress> progressMap;

    private static class ViewHolder {
        TextView tvMaster;
        ImageView imgIcon;
        TextView tvCatSummary;
        TextView tvCatPercent;
        ProgressBar pbCatProgress;
    }

    public ListTasksCategoriesMaster(Context ctx, ArrayList<TaskType> list) {
        this(ctx, list, null);
    }

    public ListTasksCategoriesMaster(Context ctx, ArrayList<TaskType> list, Map<Integer, TasksDBAdapter.CategoryProgress> progressMap) {
        this.ctx = ctx;
        this.inflater = LayoutInflater.from(ctx);
        this.list = list;
        this.progressMap = progressMap;
    }

    public void updateProgressMap(Map<Integer, TasksDBAdapter.CategoryProgress> progressMap) {
        this.progressMap = progressMap;
        notifyDataSetChanged();
    }

    private int resolveIcon(String iconName) {
        if (iconName == null || iconName.isEmpty()) {
            return 0;
        }
        Integer cached = ICON_CACHE.get(iconName);
        if (cached != null) {
            return cached.intValue();
        }
        int resId = this.ctx.getResources().getIdentifier(iconName, "drawable", this.ctx.getPackageName());
        ICON_CACHE.put(iconName, Integer.valueOf(resId));
        return resId;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.list != null ? this.list.size() : 0;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return this.list.get(position);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return this.list != null && position >= 0 && position < this.list.size() ? this.list.get(position).getID() : position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null || !(convertView.getTag(R.id.tvMaster) instanceof ViewHolder)) {
            convertView = this.inflater.inflate(R.layout.tasks_master_details_item_ar, parent, false);
            holder = new ViewHolder();
            holder.tvMaster = (TextView) convertView.findViewById(R.id.tvMaster);
            holder.imgIcon = (ImageView) convertView.findViewById(R.id.img_icon);
            holder.tvCatSummary = (TextView) convertView.findViewById(R.id.tvCatSummary);
            holder.tvCatPercent = (TextView) convertView.findViewById(R.id.tvCatPercent);
            holder.pbCatProgress = (ProgressBar) convertView.findViewById(R.id.pbCatProgress);
            convertView.setTag(R.id.tvMaster, holder);
        } else {
            holder = (ViewHolder) convertView.getTag(R.id.tvMaster);
        }
        TaskType type = this.list.get(position);
        convertView.setTag(Integer.valueOf(type.getID()));
        String title = type.getText() != null ? type.getText().trim() : "";
        Utils.setText(holder.tvMaster, title);

        if (holder.imgIcon != null) {
            int resId = resolveIcon(String.valueOf(type.getIconName()));
            if (resId != 0) {
                holder.imgIcon.setImageResource(resId);
            } else {
                holder.imgIcon.setImageDrawable(null);
            }
        }

        TasksDBAdapter.CategoryProgress progress = this.progressMap != null
                ? this.progressMap.get(Integer.valueOf(type.getID()))
                : null;
        int percent = progress != null ? progress.percent : 0;
        int startedCount = progress != null ? progress.startedCount : 0;
        int totalCount = progress != null ? progress.totalCount : 0;

        if (holder.tvCatSummary != null) {
            String summaryPattern = this.ctx.getString(R.string.ramadan_tasks_summary);
            String summary = String.format(Locale.US, summaryPattern, Integer.valueOf(startedCount), Integer.valueOf(totalCount));
            Utils.setText(holder.tvCatSummary, summary);
        }

        if (holder.tvCatPercent != null) {
            holder.tvCatPercent.setText(String.format(Locale.US, "%d%%", Integer.valueOf(percent)));
            holder.tvCatPercent.setTextColor(this.ctx.getColor(
                    percent > 0 ? R.color.azkari_emerald_bright : R.color.azkari_text_muted));
        }

        if (holder.pbCatProgress != null) {
            holder.pbCatProgress.setMax(100);
            holder.pbCatProgress.setProgress(percent);
        }

        return convertView;
    }
}
