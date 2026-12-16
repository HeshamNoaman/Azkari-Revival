package com.arttech.custom.dialogs;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import com.dot.arabic.ArabicUtilities;
import com.dot.azkari.DialogHelper;
import com.dot.azkari.R;
import com.dot.constants.ApplicationConstants;

/* JADX INFO: loaded from: classes.dex */
public class CustomSpinnerDialogAdapter extends ArrayAdapter<String> {
    private String Item_Position;
    private final Context context;
    private String dialog_type;
    String[] fontOriginalName;
    private String[] items;
    private String language;
    private String selected_item;

    public CustomSpinnerDialogAdapter(Context context, String[] items, String selected_item, String language, String dialog_type, String Item_Position) {
        super(context, R.layout.main);
        this.fontOriginalName = ApplicationConstants.SYSTEM_FONTS;
        this.context = context;
        this.language = language;
        this.items = items != null ? items : new String[0];
        this.selected_item = selected_item;
        this.dialog_type = dialog_type;
        this.Item_Position = Item_Position;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public int getCount() {
        return this.items != null ? this.items.length : 0;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        View row_view;
        LayoutInflater inflater = (LayoutInflater) this.context.getSystemService("layout_inflater");
        if ("english".equals(this.language)) {
            row_view = inflater.inflate(R.layout.listviewlayoutenglish, parent, false);
        } else {
            row_view = inflater.inflate(R.layout.listviewlayoutarabic, parent, false);
        }
        TextView tv_data = (TextView) row_view.findViewById(R.id.label);
        if (ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
            ApplicationConstants.initTypeFaces(this.context);
        }
        if (ApplicationConstants.APPLICATION_LANGUAGE_ID == 1 && "Fonts_Type".equals(this.dialog_type)) {
            if (position >= 0 && position < ApplicationConstants.SYSTEM_TYPE_FACES.size()) {
                Typeface tf = ApplicationConstants.SYSTEM_TYPE_FACES.get(position);
                if (tf != null) {
                    tv_data.setTypeface(tf);
                }
            }
            tv_data.setText(ArabicUtilities.reshape(this.items[position]));
        } else {
            if (!ApplicationConstants.SYSTEM_TYPE_FACES.isEmpty()) {
                Typeface tf2 = ApplicationConstants.SYSTEM_TYPE_FACES.get(0);
                if (tf2 != null) {
                    tv_data.setTypeface(tf2);
                }
            }
            tv_data.setText(this.items[position]);
        }
        RadioButton radioButton = (RadioButton) row_view.findViewById(R.id.radiobutton);
        radioButton.setTag(Integer.valueOf(position));
        ColorStateList radioTint = new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{-android.R.attr.state_checked}
                },
                new int[]{
                        this.context.getColor(R.color.azkari_primary),
                        this.context.getColor(R.color.azkari_text_secondary)
                }
        );
        radioButton.setButtonTintList(radioTint);

        boolean isSelected = this.items[position] != null && this.items[position].equals(this.selected_item);
        GradientDrawable rowBg = new GradientDrawable();
        rowBg.setShape(GradientDrawable.RECTANGLE);
        rowBg.setCornerRadius(DialogHelper.dp(this.context, 12));
        rowBg.setColor(isSelected ? this.context.getColor(R.color.azkari_primary_container) : Color.TRANSPARENT);
        row_view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x26FFFFFF), rowBg, null));

        if (isSelected) {
            radioButton.setChecked(true);
            tv_data.setTextColor(this.context.getColor(R.color.azkari_text_primary));
        } else {
            radioButton.setChecked(false);
            tv_data.setTextColor(this.context.getColor(R.color.azkari_text_body));
        }
        radioButton.setOnClickListener(new View.OnClickListener() { // from class: com.arttech.custom.dialogs.CustomSpinnerDialogAdapter.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (CustomSpinnerDialogAdapter.this.context instanceof Activity) {
                    Activity act = (Activity) CustomSpinnerDialogAdapter.this.context;
                    ListView lv = (ListView) act.findViewById(R.id.lv_items);
                    if (lv != null) {
                        for (int i = 0; i < lv.getChildCount(); i++) {
                            View child = lv.getChildAt(i);
                            if (child != null) {
                                RadioButton rb = (RadioButton) child.findViewById(R.id.radiobutton);
                                if (rb != null) {
                                    rb.setChecked(false);
                                }
                            }
                        }
                    }
                    RadioButton rbn = (RadioButton) v;
                    rbn.setChecked(true);
                    Intent intent = new Intent();
                    intent.putExtra(CustomSpinnerDialogExtras.CHECKED_INDEX, v.getTag().toString());
                    intent.putExtra(CustomSpinnerDialogExtras.DIALOG_TYPE, CustomSpinnerDialogAdapter.this.dialog_type);
                    intent.putExtra(CustomSpinnerDialogExtras.ITEM_POSITION, CustomSpinnerDialogAdapter.this.Item_Position);
                    act.setResult(-1, intent);
                    act.finish();
                }
            }
        });
        return row_view;
    }
}
