package com.dot.azkari;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.arttech.ramadan.DailyTask;
import com.arttech.ramadan.RamadanPreferences;
import com.arttech.ramadan.TaskType;
import com.arttech.ramadan.TasksDBAdapter;
import com.arttech.ramadan.TasksDetailsAdapter;
import java.util.ArrayList;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class DetailsTasks extends Activity {
    private static String TAG = "DetailsTasks";
    private ListView lv = null;
    private TasksDetailsAdapter mTasksDetailsDBAdapter;
    private ArrayList<DailyTask> listTasksTypes = new ArrayList<>();
    private ProgressBar pbDetailsCategoryProgress;
    private TextView tvDetailsCategoryProgress;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        Bundle bundle = getIntent().getExtras();
        super.onCreate(savedInstanceState);
        Utils.ensureLocaleAndFont(this);
        setContentView(R.layout.activity_details_tasks);
        getWindow().getDecorView().setLayoutDirection(
                DialogHelper.isRtlLanguage() ? android.view.View.LAYOUT_DIRECTION_RTL : android.view.View.LAYOUT_DIRECTION_LTR);
        Utils.applyAppFont(findViewById(android.R.id.content));
        this.lv = (ListView) findViewById(R.id.list);
        this.pbDetailsCategoryProgress = (ProgressBar) findViewById(R.id.pbDetailsCategoryProgress);
        this.tvDetailsCategoryProgress = (TextView) findViewById(R.id.tvDetailsCategoryProgress);

        TasksDBAdapter mTasksDBAdapter = TasksDBAdapter.getInstance(this);
        this.listTasksTypes = new ArrayList<>();
        int selectedTypeId = -1;
        if (bundle != null) {
            String typeExtra = bundle.getString(RamadanPreferences.ExtrasSelectedType);
            String dayExtra = bundle.getString(RamadanPreferences.ExtrasSelectedDay);
            if (typeExtra != null && dayExtra != null) {
                try {
                    selectedTypeId = Integer.parseInt(typeExtra.trim());
                    int selectedDayId = Integer.parseInt(dayExtra.trim());
                    this.listTasksTypes = mTasksDBAdapter.getDailyTasks(selectedTypeId, selectedDayId);
                } catch (NumberFormatException ignored) {
                    selectedTypeId = -1;
                }
            }
        }

        ListView listView = this.lv;
        TasksDetailsAdapter tasksDetailsAdapter = new TasksDetailsAdapter(this, this.listTasksTypes);
        tasksDetailsAdapter.setOnTaskProgressChangedListener(new TasksDetailsAdapter.OnTaskProgressChangedListener() {
            @Override
            public void onTaskProgressChanged() {
                DetailsTasks.this.updateCategoryProgressSummary();
            }
        });
        this.mTasksDetailsDBAdapter = tasksDetailsAdapter;
        listView.setAdapter((ListAdapter) tasksDetailsAdapter);

        TextView tvHeader = (TextView) findViewById(R.id.txv__Header);
        String headerTitle = getString(R.string.taskListItemsTitle);
        if (selectedTypeId > 0) {
            TaskType taskType = mTasksDBAdapter.getTaskTypeById(selectedTypeId);
            if (taskType != null && taskType.getText() != null && !taskType.getText().trim().isEmpty()) {
                headerTitle = taskType.getText().trim();
            }
        }
        Utils.setText(tvHeader, headerTitle);

        updateCategoryProgressSummary();
    }

    private void updateCategoryProgressSummary() {
        TasksDBAdapter.CategoryProgress progress = TasksDBAdapter.computeCategoryProgress(this.listTasksTypes);
        if (this.pbDetailsCategoryProgress != null) {
            this.pbDetailsCategoryProgress.setMax(100);
            this.pbDetailsCategoryProgress.setProgress(progress.percent);
        }
        if (this.tvDetailsCategoryProgress != null) {
            this.tvDetailsCategoryProgress.setText(String.format(Locale.US, "%d%%", Integer.valueOf(progress.percent)));
            this.tvDetailsCategoryProgress.setTextColor(getColor(R.color.azkari_emerald_bright));
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        if (this.mTasksDetailsDBAdapter != null) {
            this.mTasksDetailsDBAdapter.flushPendingSaves();
        }
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (this.mTasksDetailsDBAdapter != null) {
            this.mTasksDetailsDBAdapter.dismissDialog();
        }
        super.onDestroy();
    }
}
