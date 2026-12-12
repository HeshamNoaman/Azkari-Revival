package com.arttech.ramadan;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.dot.azkari.R;
import com.dot.azkari.Utils;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class ListTasksCategoriesMaster extends BaseAdapter {
    Context ctx;
    ArrayList<TaskType> list;

    public ListTasksCategoriesMaster(Context ctx, ArrayList<TaskType> list) {
        this.list = null;
        this.ctx = null;
        this.ctx = ctx;
        this.list = list;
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
        Utils.setText(tv, type.getText());
        int resId = this.ctx.getResources().getIdentifier(String.valueOf(type.getIconName()), "drawable", this.ctx.getPackageName());
        ImageView img = (ImageView) view.findViewById(R.id.img_icon);
        if (resId != 0) {
            img.setImageResource(resId);
        }
        return view;
    }
}
