package com.dot.azkari;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import com.dot.adapter.database.Azkar_DB_Adapter;

/* JADX INFO: loaded from: classes.dex */
public class LogActivity extends Activity {
    int catId;
    private LogItemCursorAdapter logAdapter;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.scores);
        ListView lsvAzkar = (ListView) findViewById(R.id.lsvAzkar);
        Azkar_DB_Adapter.Init(this);
        Azkar_DB_Adapter.open();
        Cursor cr = Azkar_DB_Adapter.selectCategoryLog();
        this.logAdapter = new LogItemCursorAdapter(this, cr);
        lsvAzkar.setAdapter(this.logAdapter);
        lsvAzkar.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.dot.azkari.LogActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View rowView, int position, long id) {
                if (rowView != null && rowView.getTag() != null) {
                    LogActivity.this.catId = Integer.parseInt(rowView.getTag().toString());
                    LogActivity.this.showResetConfirmDialog();
                }
            }
        });
    }

    private void showResetConfirmDialog() {
        DialogHelper.showConfirmDialog(
                this,
                getString(R.string.rseset_dialog_title),
                getString(R.string.reset_dialog_body),
                getString(R.string.ok),
                getString(R.string.cancel),
                new Runnable() {
                    @Override
                    public void run() {
                        Azkar_DB_Adapter.reset_Categories_TimeAndCount(LogActivity.this.catId);
                        Cursor freshCursor = Azkar_DB_Adapter.selectCategoryLog();
                        if (LogActivity.this.logAdapter != null) {
                            Cursor oldCursor = LogActivity.this.logAdapter.swapCursor(freshCursor);
                            if (oldCursor != null && !oldCursor.isClosed()) {
                                oldCursor.close();
                            }
                        } else if (freshCursor != null && !freshCursor.isClosed()) {
                            freshCursor.close();
                        }
                    }
                });
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (this.logAdapter != null) {
            Cursor oldCursor = this.logAdapter.swapCursor(null);
            if (oldCursor != null && !oldCursor.isClosed()) {
                oldCursor.close();
            }
        }
        Azkar_DB_Adapter.close();
        super.onDestroy();
    }
}
