package com.dot.azkari;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import com.arttech.ramadan.Day;
import com.arttech.ramadan.ListDaysAdapter;
import com.arttech.ramadan.RamadanPreferences;
import com.arttech.ramadan.TasksDBAdapter;
import java.util.ArrayList;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class TasksMaster extends Activity implements AdapterView.OnItemClickListener {
    private static final String PERF_TAG = "AzkariPerf";
    View infoBtn;
    ListView lv;
    private ListDaysAdapter adapter;
    private boolean needsRefreshOnResume = false;
    private Dialog infoDialog;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.activity_tasks_master);
        getWindow().getDecorView().setLayoutDirection(
                DialogHelper.isRtlLanguage() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        Utils.applyAppFont(findViewById(android.R.id.content));
        SharedPreferences shared = getSharedPreferences(RamadanPreferences.AZKARI_PREFERENCES, 0);
        if (!shared.getBoolean(RamadanPreferences.PreferencesRamadanIsHintShown, false)) {
            showDialogInfo();
            shared.edit().putBoolean(RamadanPreferences.PreferencesRamadanIsHintShown, true).apply();
        }
        this.lv = (ListView) findViewById(R.id.ListTasksDays);
        long startNs = System.nanoTime();
        TasksDBAdapter dbAdapter = TasksDBAdapter.getInstance(this);
        ArrayList<Day> days = dbAdapter.getDays();
        Map<Integer, Integer> progressMap = dbAdapter.getAllDaysProgress();
        long elapsedMs = (System.nanoTime() - startNs) / 1000000L;
        Log.i(PERF_TAG, "TasksMaster loaded 30 days progress in " + elapsedMs + " ms");

        this.adapter = new ListDaysAdapter(this, days, progressMap);
        this.lv.setAdapter(this.adapter);
        this.lv.setOnItemClickListener(this);
        this.infoBtn = findViewById(R.id.Info);
        this.infoBtn.setOnClickListener(new View.OnClickListener() { // from class: com.dot.azkari.TasksMaster.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                TasksMaster.this.showDialogInfo();
            }
        });
        TextView tvHeader = (TextView) findViewById(R.id.txv__Header);
        Utils.setText(tvHeader, getString(R.string.taskDaysListTitle));
    }

    protected void showDialogInfo() {
        dismissInfoDialog();
        this.infoDialog = DialogHelper.showInfoDialog(
                this,
                getString(R.string.info_title),
                getString(R.string.info_msg),
                getString(R.string.info_btn),
                new Runnable() {
                    @Override
                    public void run() {
                        TasksMaster.this.infoDialog = null;
                    }
                });
    }

    private void dismissInfoDialog() {
        if (this.infoDialog != null) {
            try {
                if (this.infoDialog.isShowing()) {
                    this.infoDialog.dismiss();
                }
            } catch (Exception ignored) {
            }
            this.infoDialog = null;
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.needsRefreshOnResume = true;
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.needsRefreshOnResume && this.adapter != null) {
            this.needsRefreshOnResume = false;
            long startNs = System.nanoTime();
            Map<Integer, Integer> progressMap = TasksDBAdapter.getInstance(this).getAllDaysProgress();
            long elapsedMs = (System.nanoTime() - startNs) / 1000000L;
            Log.i(PERF_TAG, "TasksMaster loaded 30 days progress in " + elapsedMs + " ms");
            this.adapter.updateProgressMap(progressMap);
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        dismissInfoDialog();
        super.onDestroy();
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> arg0, View arg1, int idx, long arg3) {
        Object tag = arg1 != null ? arg1.getTag() : null;
        if (tag == null) {
            return;
        }
        Intent i = new Intent(this, (Class<?>) MasterCategories.class);
        i.putExtra(RamadanPreferences.ExtrasSelectedDay, tag.toString());
        startActivity(i);
    }
}
