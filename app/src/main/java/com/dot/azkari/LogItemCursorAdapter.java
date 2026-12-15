package com.dot.azkari;

import android.content.Context;
import android.database.Cursor;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;
import com.dot.constants.ApplicationConstants;

/* JADX INFO: loaded from: classes.dex */
public class LogItemCursorAdapter extends CursorAdapter {
    private int firstAzkarId;
    private int firstTsabeehId;
    private final LayoutInflater mInflater;

    public LogItemCursorAdapter(Context context, Cursor c) {
        super(context, c, 0);
        this.firstTsabeehId = -1;
        this.firstAzkarId = -1;
        this.mInflater = LayoutInflater.from(context);
        computeSectionHeaders(c);
    }

    private void computeSectionHeaders(Cursor c) {
        this.firstAzkarId = -1;
        this.firstTsabeehId = -1;
        if (c == null || c.isClosed()) {
            return;
        }
        int savedPos = c.getPosition();
        if (c.moveToFirst()) {
            int typeCol = c.getColumnIndex("CAT_TYPE");
            do {
                int catId = Integer.parseInt(c.getString(0));
                String catType = typeCol >= 0 ? c.getString(typeCol) : "";
                if ("T".equals(catType)) {
                    if (this.firstTsabeehId == -1) {
                        this.firstTsabeehId = catId;
                    }
                } else if (this.firstAzkarId == -1) {
                    this.firstAzkarId = catId;
                }
            } while (c.moveToNext());
        }
        c.moveToPosition(savedPos);
    }

    @Override // android.widget.CursorAdapter
    public Cursor swapCursor(Cursor newCursor) {
        computeSectionHeaders(newCursor);
        return super.swapCursor(newCursor);
    }

    @Override // android.widget.CursorAdapter
    public void bindView(View rowView, Context context, Cursor cursor) {
        rowView.setTag(cursor.getString(0));
        TextView tvT = (TextView) rowView.findViewById(R.id.tvHeaderSep);
        int catId = Integer.parseInt(cursor.getString(0));
        if (catId == this.firstAzkarId) {
            tvT.setVisibility(View.VISIBLE);
            Utils.setText(tvT, context.getResources().getString(R.string.azkar_title));
            tvT.setLines(1);
        } else if (catId == this.firstTsabeehId) {
            tvT.setVisibility(View.VISIBLE);
            Utils.setText(tvT, context.getResources().getString(R.string.tasabeh_title));
            tvT.setLines(1);
        } else {
            tvT.setVisibility(View.GONE);
        }
        boolean isRtl = ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION != ApplicationConstants.Direction.LTR;
        rowView.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        if (!isRtl) {
            tvT.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        } else {
            tvT.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        }
        TextView tvTitle = (TextView) rowView.findViewById(R.id.tvTitle);
        TextView tvCountLabel = (TextView) rowView.findViewById(R.id.tvCountLabel);
        TextView tvCount = (TextView) rowView.findViewById(R.id.tvCount);
        TextView tvPeriodLabel = (TextView) rowView.findViewById(R.id.tvPeriodLabel);
        TextView tvPeriod = (TextView) rowView.findViewById(R.id.tvPeriod);

        long periodInSeconds = 0L;
        try {
            periodInSeconds = Long.parseLong(cursor.getString(3));
        } catch (Exception ignored) {
        }
        int hours = 0;
        int minute = 0;
        int seconds = 0;
        if (periodInSeconds > 0) {
            hours = (int) (periodInSeconds / 3600);
            long rem = periodInSeconds % 3600;
            minute = (int) (rem / 60);
            seconds = (int) (rem % 60);
        }

        Utils.setText(tvTitle, cursor.getString(1));
        tvTitle.setLines(1);
        Utils.setText(tvCountLabel, context.getResources().getString(R.string.count));
        tvCountLabel.setLines(1);
        Utils.setText(tvPeriodLabel, context.getResources().getString(R.string.period));
        tvPeriodLabel.setLines(1);

        String sec = ApplicationConstants.WrapTwoDigits(seconds);
        String min = ApplicationConstants.WrapTwoDigits(minute);
        String hour = ApplicationConstants.WrapTwoDigits(hours);
        String prd = hour + ":" + min + ":" + sec;
        Utils.setText(tvPeriod, prd);
        tvPeriod.setTextDirection(View.TEXT_DIRECTION_LTR);
        tvPeriod.setLines(1);
        String countStr = cursor.getString(2);
        Utils.setText(tvCount, countStr != null ? countStr : "0");
        tvCount.setTextDirection(View.TEXT_DIRECTION_LTR);
        tvCount.setLines(1);
    }

    @Override // android.widget.CursorAdapter
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        if (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR) {
            return this.mInflater.inflate(R.layout.english_tsbeeh_item_count, parent, false);
        }
        return this.mInflater.inflate(R.layout.tsbeeh_item_count, parent, false);
    }
}
