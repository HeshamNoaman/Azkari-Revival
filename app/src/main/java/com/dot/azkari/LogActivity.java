package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.dot.adapter.database.Azkar_DB_Adapter;

/* JADX INFO: loaded from: classes.dex */
public class LogActivity extends Activity {
    int catId;
    private LogItemCursorAdapter logAdapter;
    private Dialog activeDialog;

    private void dismissActiveDialog() {
        if (this.activeDialog != null) {
            try {
                if (this.activeDialog.isShowing()) {
                    this.activeDialog.dismiss();
                }
            } catch (Exception ignored) {
            }
            this.activeDialog = null;
        }
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.scores);
        boolean isRtl = DialogHelper.isRtlLanguage();
        getWindow().getDecorView().setLayoutDirection(
                isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        View headerBar = findViewById(R.id.historyHeaderBar);
        if (headerBar != null) {
            headerBar.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        }

        TextView tvHistoryTitle = (TextView) findViewById(R.id.tvHistoryTitle);
        if (tvHistoryTitle != null) {
            tvHistoryTitle.setText(getString(R.string.history_title));
            tvHistoryTitle.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        }

        Button btnResetAll = (Button) findViewById(R.id.btnResetAllHistory);
        if (btnResetAll != null) {
            btnResetAll.setText(getString(R.string.reset_all));
            btnResetAll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    LogActivity.this.showResetAllConfirmDialog();
                }
            });
        }
        Utils.applyAppFont(headerBar != null ? headerBar : findViewById(android.R.id.content));

        ListView lsvAzkar = (ListView) findViewById(R.id.lsvAzkar);
        Azkar_DB_Adapter.Init(this);
        Azkar_DB_Adapter.open();
        Cursor cr = Azkar_DB_Adapter.selectCategoryLog();
        this.logAdapter = new LogItemCursorAdapter(this, cr);
        lsvAzkar.setAdapter(this.logAdapter);
        lsvAzkar.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.dot.azkari.LogActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View rowView, int position, long id) {
                if (id > 0) {
                    LogActivity.this.catId = (int) id;
                    LogActivity.this.showResetConfirmDialog();
                } else if (rowView != null && rowView.getTag() instanceof Integer) {
                    LogActivity.this.catId = ((Integer) rowView.getTag()).intValue();
                    LogActivity.this.showResetConfirmDialog();
                }
            }
        });
    }

    private void showResetAllConfirmDialog() {
        dismissActiveDialog();
        this.activeDialog = DialogHelper.showDangerConfirmDialog(
                this,
                getString(R.string.reset_all_title),
                getString(R.string.reset_all_body),
                getString(R.string.reset_all),
                getString(R.string.cancel),
                new Runnable() {
                    @Override
                    public void run() {
                        LogActivity.this.activeDialog = null;
                        Azkar_DB_Adapter.reset_all_scores();
                        Cursor freshCursor = Azkar_DB_Adapter.selectCategoryLog();
                        if (LogActivity.this.logAdapter != null) {
                            LogActivity.this.logAdapter.changeCursor(freshCursor);
                        } else if (freshCursor != null && !freshCursor.isClosed()) {
                            freshCursor.close();
                        }
                        Toast toast = Utils.getToast(
                                LogActivity.this,
                                getString(R.string.reset_all_done),
                                R.drawable.success,
                                Toast.LENGTH_SHORT);
                        if (toast != null) {
                            toast.show();
                        }
                    }
                });
    }

    private void showResetConfirmDialog() {
        dismissActiveDialog();
        this.activeDialog = DialogHelper.showConfirmDialog(
                this,
                getString(R.string.rseset_dialog_title),
                getString(R.string.reset_dialog_body),
                getString(R.string.ok),
                getString(R.string.cancel),
                new Runnable() {
                    @Override
                    public void run() {
                        LogActivity.this.activeDialog = null;
                        Azkar_DB_Adapter.reset_Categories_TimeAndCount(LogActivity.this.catId);
                        Cursor freshCursor = Azkar_DB_Adapter.selectCategoryLog();
                        if (LogActivity.this.logAdapter != null) {
                            LogActivity.this.logAdapter.changeCursor(freshCursor);
                        } else if (freshCursor != null && !freshCursor.isClosed()) {
                            freshCursor.close();
                        }
                    }
                });
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        dismissActiveDialog();
        if (this.logAdapter != null) {
            Cursor oldCursor = this.logAdapter.swapCursor(null);
            if (oldCursor != null && !oldCursor.isClosed()) {
                oldCursor.close();
            }
        }
        super.onDestroy();
    }
}
