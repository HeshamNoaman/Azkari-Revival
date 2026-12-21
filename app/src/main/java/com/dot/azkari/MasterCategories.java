package com.dot.azkari;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import com.arttech.ramadan.Day;
import com.arttech.ramadan.ListTasksCategoriesMaster;
import com.arttech.ramadan.RamadanPreferences;
import com.arttech.ramadan.TaskType;
import com.arttech.ramadan.TasksDBAdapter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class MasterCategories extends Activity {
    ListTasksCategoriesMaster LTCM;
    private String TAG = "Master";
    ListView lv;
    private TextView tvDayOverallProgress;
    private int selectedDayId = -1;
    private boolean needsRefreshOnResume = false;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        final Bundle bundle = getIntent().getExtras();
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.activity_master_categories);
        getWindow().getDecorView().setLayoutDirection(
                DialogHelper.isRtlLanguage() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        Utils.applyAppFont(findViewById(android.R.id.content));
        this.lv = (ListView) findViewById(R.id.listTasksMaster);
        this.tvDayOverallProgress = (TextView) findViewById(R.id.tvDayOverallProgress);

        if (bundle != null) {
            String dayExtra = bundle.getString(RamadanPreferences.ExtrasSelectedDay);
            if (dayExtra != null) {
                try {
                    this.selectedDayId = Integer.parseInt(dayExtra.trim());
                } catch (NumberFormatException ignored) {
                    this.selectedDayId = -1;
                }
            }
        }

        TasksDBAdapter mTasksDBAdapter = TasksDBAdapter.getInstance(this);
        ArrayList<TaskType> listTasksTypes = mTasksDBAdapter.getTaskTypes();
        this.LTCM = new ListTasksCategoriesMaster(this, listTasksTypes, null);
        this.lv.setAdapter(this.LTCM);
        this.lv.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.dot.azkari.MasterCategories.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> arg0, View arg1, int idx, long arg3) {
                Object tag = arg1 != null ? arg1.getTag() : null;
                if (tag == null) {
                    return;
                }
                Intent i = new Intent(MasterCategories.this, (Class<?>) DetailsTasks.class);
                if (bundle != null) {
                    i.putExtra(RamadanPreferences.ExtrasSelectedDay, bundle.getString(RamadanPreferences.ExtrasSelectedDay));
                }
                i.putExtra(RamadanPreferences.ExtrasSelectedType, tag.toString());
                Log.i(MasterCategories.this.TAG, tag.toString());
                MasterCategories.this.startActivity(i);
            }
        });

        TextView tvHeader = (TextView) findViewById(R.id.txv__Header);
        String headerTitle = getString(R.string.taskCatsListTitle);
        if (this.selectedDayId > 0) {
            Day day = mTasksDBAdapter.getDayById(this.selectedDayId);
            if (day != null && day.getName() != null && !day.getName().trim().isEmpty()) {
                headerTitle = day.getName().trim();
            }
        }
        Utils.setText(tvHeader, headerTitle);

        refreshCategoryProgress();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.needsRefreshOnResume = true;
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.needsRefreshOnResume) {
            this.needsRefreshOnResume = false;
            refreshCategoryProgress();
        }
    }

    private void refreshCategoryProgress() {
        if (this.selectedDayId <= 0 || this.LTCM == null) {
            return;
        }
        TasksDBAdapter dbAdapter = TasksDBAdapter.getInstance(this);
        Map<Integer, TasksDBAdapter.CategoryProgress> progressMap = dbAdapter.getCategoryProgressForDay(this.selectedDayId);
        this.LTCM.updateProgressMap(progressMap);

        int dayPercent = dbAdapter.getDayProgressPercent(this.selectedDayId);
        if (this.tvDayOverallProgress != null) {
            String pattern = getString(R.string.ramadan_day_progress);
            String subtitle = String.format(Locale.US, pattern, Integer.valueOf(dayPercent));
            Utils.setText(this.tvDayOverallProgress, subtitle);
            this.tvDayOverallProgress.setTextColor(getColor(R.color.azkari_emerald_bright));
        }
    }
}
