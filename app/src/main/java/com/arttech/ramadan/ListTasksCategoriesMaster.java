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
public class ListTasksCategoriesMaster extends BaseAdapter {
    Context ctx;
    ArrayList<TaskType> list;
    private Map<Integer, TasksDBAdapter.CategoryProgress> progressMap;

    public ListTasksCategoriesMaster(Context ctx, ArrayList<TaskType> list) {
        this(ctx, list, null);
    }

    public ListTasksCategoriesMaster(Context ctx, ArrayList<TaskType> list, Map<Integer, TasksDBAdapter.CategoryProgress> progressMap) {
        this.list = null;
        this.ctx = null;
        this.ctx = ctx;
        this.list = list;
        this.progressMap = progressMap;
    }

    public void updateProgressMap(Map<Integer, TasksDBAdapter.CategoryProgress> progressMap) {
        this.progressMap = progressMap;
        notifyDataSetChanged();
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
        return position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View view, ViewGroup parent) {
        TaskType type = this.list.get(position);
        if (view == null) {
            view = LayoutInflater.from(this.ctx).inflate(R.layout.tasks_master_details_item_ar, parent, false);
        }
        TextView tv = (TextView) view.findViewById(R.id.tvMaster);
        view.setTag(Integer.valueOf(type.getID()));
        String title = type.getText() != null ? type.getText().trim() : "";
        Utils.setText(tv, title);

        int resId = this.ctx.getResources().getIdentifier(String.valueOf(type.getIconName()), "drawable", this.ctx.getPackageName());
        ImageView img = (ImageView) view.findViewById(R.id.img_icon);
        if (img != null && resId != 0) {
            img.setImageResource(resId);
        }

        TasksDBAdapter.CategoryProgress progress = this.progressMap != null
                ? this.progressMap.get(Integer.valueOf(type.getID()))
                : null;
        int percent = progress != null ? progress.percent : 0;
        int startedCount = progress != null ? progress.startedCount : 0;
        int totalCount = progress != null ? progress.totalCount : 0;

        TextView tvCatSummary = (TextView) view.findViewById(R.id.tvCatSummary);
        if (tvCatSummary != null) {
            String summaryPattern = this.ctx.getString(R.string.ramadan_tasks_summary);
            String summary = String.format(Locale.US, summaryPattern, Integer.valueOf(startedCount), Integer.valueOf(totalCount));
            Utils.setText(tvCatSummary, summary);
        }

        TextView tvCatPercent = (TextView) view.findViewById(R.id.tvCatPercent);
        if (tvCatPercent != null) {
            tvCatPercent.setText(String.format(Locale.US, "%d%%", Integer.valueOf(percent)));
            tvCatPercent.setTextColor(this.ctx.getColor(
                    percent > 0 ? R.color.azkari_emerald_bright : R.color.azkari_text_muted));
        }

        ProgressBar pbCatProgress = (ProgressBar) view.findViewById(R.id.pbCatProgress);
        if (pbCatProgress != null) {
            pbCatProgress.setMax(100);
            pbCatProgress.setProgress(percent);
        }

        return view;
    }
}
