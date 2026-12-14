package com.arttech.custom.dialogs;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TableRow;
import android.widget.TextView;
import com.dot.azkari.DialogHelper;
import com.dot.azkari.R;
import com.dot.azkari.Utils;
import com.dot.constants.ApplicationConstants;

/* JADX INFO: loaded from: classes.dex */
public class CustomSpinnerDialog extends Activity {
    protected String Item_Position;
    private String dialog_type;
    private Bundle extras;
    String[] fontOriginalName = ApplicationConstants.SYSTEM_FONTS;
    private String[] items;
    private String language;
    private ListView listview;
    private String selected_item;
    private String title_string;

    @Override // android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.main);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = getResources().getDisplayMetrics();
            int maxW = DialogHelper.dp(this, 400);
            int targetW = Math.min((int) (dm.widthPixels * 0.88f), maxW);
            window.setLayout(targetW, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
        }
        initializeVariablesFromExtras();
        if (this.items == null) {
            finish();
            return;
        }
        boolean isRtl = !"english".equals(this.language) && DialogHelper.isRtlLanguage();
        View root = findViewById(R.id.spinnerDialogRoot);
        if (root != null) {
            root.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        }
        Button btnCancel = (Button) findViewById(R.id.btn_spinner_cancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    CustomSpinnerDialog.this.setResult(RESULT_CANCELED);
                    CustomSpinnerDialog.this.finish();
                }
            });
        }
        setDialogTitle(isRtl);
        initializeListView();
    }

    private void initializeListView() {
        this.listview.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.arttech.custom.dialogs.CustomSpinnerDialog.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int count = parent.getChildCount();
                for (int i = 0; i < count; i++) {
                    View child = parent.getChildAt(i);
                    if (child != null) {
                        RadioButton radiobutton = (RadioButton) child.findViewById(R.id.radiobutton);
                        if (radiobutton != null) {
                            radiobutton.setChecked(false);
                        }
                    }
                }
                if (view != null) {
                    RadioButton radiobutton2 = (RadioButton) view.findViewById(R.id.radiobutton);
                    if (radiobutton2 != null) {
                        radiobutton2.setChecked(true);
                    }
                }
                Intent intent = new Intent();
                intent.putExtra(CustomSpinnerDialogExtras.CHECKED_INDEX, String.valueOf(position));
                intent.putExtra(CustomSpinnerDialogExtras.DIALOG_TYPE, CustomSpinnerDialog.this.dialog_type);
                intent.putExtra(CustomSpinnerDialogExtras.ITEM_POSITION, CustomSpinnerDialog.this.Item_Position);
                CustomSpinnerDialog.this.setResult(-1, intent);
                CustomSpinnerDialog.this.finish();
            }
        });
        CustomSpinnerDialogAdapter adapter = new CustomSpinnerDialogAdapter(this, this.items, this.selected_item, this.language, this.dialog_type, this.Item_Position);
        this.listview.setAdapter((ListAdapter) adapter);
    }

    private void initializeVariablesFromExtras() {
        this.extras = getIntent() != null ? getIntent().getExtras() : null;
        if (this.extras != null) {
            this.selected_item = this.extras.getString(CustomSpinnerDialogExtras.SELECTED_ITEM);
            this.items = this.extras.getStringArray(CustomSpinnerDialogExtras.ITEMS);
            this.language = this.extras.getString(CustomSpinnerDialogExtras.LANGUAGE);
            this.title_string = this.extras.getString(CustomSpinnerDialogExtras.TITLE);
            this.dialog_type = this.extras.getString(CustomSpinnerDialogExtras.DIALOG_TYPE);
            this.Item_Position = this.extras.getString(CustomSpinnerDialogExtras.ITEM_POSITION);
        }
        this.listview = (ListView) findViewById(R.id.lv_items);
    }

    private void setDialogTitle(boolean isRtl) {
        if (this.title_string != null && !this.title_string.trim().isEmpty()) {
            TableRow tbl_row = (TableRow) findViewById(R.id.tblrow);
            TextView tv_title = new TextView(this);
            Utils.setText(tv_title, this.title_string);
            tv_title.setBackgroundColor(Color.TRANSPARENT);
            tv_title.setGravity(isRtl ? Gravity.RIGHT : Gravity.LEFT);
            tv_title.setTextColor(getColor(R.color.azkari_text_primary));
            tv_title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20.0f);
            tv_title.setTypeface(Typeface.DEFAULT_BOLD);
            int padBottom = DialogHelper.dp(this, 12);
            tv_title.setPadding(0, 0, 0, padBottom);
            TableRow.LayoutParams lp = new TableRow.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tv_title.setLayoutParams(lp);
            tbl_row.addView(tv_title);
        }
    }
}
