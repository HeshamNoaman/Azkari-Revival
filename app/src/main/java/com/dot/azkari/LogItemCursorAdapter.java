package com.dot.azkari;

import android.content.Context;
import android.database.Cursor;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;
import com.dot.constants.ApplicationConstants;

public class LogItemCursorAdapter extends CursorAdapter {
    private int firstAzkarId;
    private int firstTsabeehId;
    private final LayoutInflater mInflater;

    private static class ViewHolder {
        TextView tvHeader;
        TextView tvTitle;
        TextView tvCountLabel;
        TextView tvCount;
        TextView tvPeriodLabel;
        TextView tvPeriod;
    }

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
                int catId = c.getInt(0);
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
        ViewHolder holder = (ViewHolder) rowView.getTag(R.id.tvTitle);
        int catId = cursor.getInt(0);
        rowView.setTag(Integer.valueOf(catId));

        if (catId == this.firstAzkarId) {
            holder.tvHeader.setVisibility(View.VISIBLE);
            Utils.setText(holder.tvHeader, context.getString(R.string.azkar_title));
        } else if (catId == this.firstTsabeehId) {
            holder.tvHeader.setVisibility(View.VISIBLE);
            Utils.setText(holder.tvHeader, context.getString(R.string.tasabeh_title));
        } else {
            holder.tvHeader.setVisibility(View.GONE);
        }

        boolean isRtl = ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION != ApplicationConstants.Direction.LTR;
        rowView.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        holder.tvHeader.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);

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

        Utils.setText(holder.tvTitle, cursor.getString(1));
        holder.tvTitle.setMaxLines(2);
        holder.tvTitle.setEllipsize(TextUtils.TruncateAt.END);
        Utils.setText(holder.tvCountLabel, context.getString(R.string.count));
        Utils.setText(holder.tvPeriodLabel, context.getString(R.string.period));

        String prd = ApplicationConstants.WrapTwoDigits(hours)
                + ":" + ApplicationConstants.WrapTwoDigits(minute)
                + ":" + ApplicationConstants.WrapTwoDigits(seconds);
        Utils.setText(holder.tvPeriod, prd);
        holder.tvPeriod.setTextDirection(View.TEXT_DIRECTION_LTR);
        String countStr = cursor.getString(2);
        Utils.setText(holder.tvCount, countStr != null ? countStr : "0");
        holder.tvCount.setTextDirection(View.TEXT_DIRECTION_LTR);
    }

    @Override // android.widget.CursorAdapter
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        int layoutId = (ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION == ApplicationConstants.Direction.LTR)
                ? R.layout.english_tsbeeh_item_count
                : R.layout.tsbeeh_item_count;
        View view = this.mInflater.inflate(layoutId, parent, false);
        ViewHolder holder = new ViewHolder();
        holder.tvHeader = (TextView) view.findViewById(R.id.tvHeaderSep);
        holder.tvTitle = (TextView) view.findViewById(R.id.tvTitle);
        holder.tvCountLabel = (TextView) view.findViewById(R.id.tvCountLabel);
        holder.tvCount = (TextView) view.findViewById(R.id.tvCount);
        holder.tvPeriodLabel = (TextView) view.findViewById(R.id.tvPeriodLabel);
        holder.tvPeriod = (TextView) view.findViewById(R.id.tvPeriod);
        view.setTag(R.id.tvTitle, holder);
        return view;
    }
}
