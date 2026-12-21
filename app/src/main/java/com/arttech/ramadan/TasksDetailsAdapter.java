package com.arttech.ramadan;

import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import com.dot.azkari.DetailsTasks;
import com.dot.azkari.DialogHelper;
import com.dot.azkari.R;
import com.dot.azkari.Utils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TasksDetailsAdapter extends BaseAdapter {
    private static final int VIEW_TYPE_NUMERIC = 0;
    private static final int VIEW_TYPE_CHECKBOX = 1;
    private static final int VIEW_TYPE_SPINNER = 2;
    private static final long NUMERIC_SAVE_DEBOUNCE_MS = 300L;

    public Context ctx;
    public ArrayList<DailyTask> list;
    private final LayoutInflater inflater;
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private final Map<Integer, Runnable> pendingSaves = new HashMap<>();
    private OnTaskProgressChangedListener progressChangedListener;
    private Dialog activeDialog;

    public interface OnTaskProgressChangedListener {
        void onTaskProgressChanged();
    }

    private static class NumericHolder {
        TextView tvTitle;
        EditText etValue;
        TextWatcher watcher;
    }

    private static class CheckBoxHolder {
        TextView tvTaskName;
        CheckBox chkIsDone;
    }

    private static class SpinnerHolder {
        TextView tvTaskName;
        Button spinnerOptions;
    }

    public TasksDetailsAdapter(DetailsTasks detailsTasks, ArrayList<DailyTask> listTasksTypes) {
        this.list = listTasksTypes;
        this.ctx = detailsTasks;
        this.inflater = LayoutInflater.from(detailsTasks);
    }

    public void setOnTaskProgressChangedListener(OnTaskProgressChangedListener listener) {
        this.progressChangedListener = listener;
    }

    public void dismissDialog() {
        flushPendingSaves();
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

    public void flushPendingSaves() {
        ArrayList<Runnable> toRun = new ArrayList<>(this.pendingSaves.values());
        this.pendingSaves.clear();
        for (Runnable r : toRun) {
            this.debounceHandler.removeCallbacks(r);
            r.run();
        }
    }

    private void saveTaskAsync(final DailyTask dTask) {
        final Context appCtx = this.ctx.getApplicationContext();
        TasksDBAdapter.runAsync(new Runnable() {
            @Override
            public void run() {
                TasksDBAdapter.getInstance(appCtx).UpdateDailyTask(dTask);
            }
        });
    }

    private void scheduleNumericSave(final DailyTask dTask) {
        final Integer key = Integer.valueOf(dTask.getDailyTaskID());
        Runnable existing = this.pendingSaves.remove(key);
        if (existing != null) {
            this.debounceHandler.removeCallbacks(existing);
        }
        Runnable task = new Runnable() {
            @Override
            public void run() {
                TasksDetailsAdapter.this.pendingSaves.remove(key);
                TasksDetailsAdapter.this.saveTaskAsync(dTask);
            }
        };
        this.pendingSaves.put(key, task);
        this.debounceHandler.postDelayed(task, NUMERIC_SAVE_DEBOUNCE_MS);
    }

    private void notifyProgressChanged() {
        if (this.progressChangedListener != null) {
            this.progressChangedListener.onTaskProgressChanged();
        }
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

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return 3;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int position) {
        Task task = this.list.get(position).getTask();
        if (task.getViewType() == Task.ViewType.Numeric) {
            return VIEW_TYPE_NUMERIC;
        }
        if (task.getViewType() == Task.ViewType.CheckBox) {
            return VIEW_TYPE_CHECKBOX;
        }
        return VIEW_TYPE_SPINNER;
    }

    @Override // android.widget.Adapter
    public View getView(final int position, View convertView, ViewGroup parent) {
        final DailyTask dTask = this.list.get(position);
        final Task task = dTask.getTask();
        String taskTitle = task.getText() != null ? task.getText().trim() : "";
        int viewType = getItemViewType(position);

        if (viewType == VIEW_TYPE_NUMERIC) {
            NumericHolder holder;
            if (convertView == null || !(convertView.getTag() instanceof NumericHolder)) {
                convertView = this.inflater.inflate(R.layout.tasksnumericitem_ar, parent, false);
                holder = new NumericHolder();
                holder.tvTitle = (TextView) convertView.findViewById(R.id.tvTitle);
                holder.etValue = (EditText) convertView.findViewById(R.id.etValue);
                convertView.setTag(holder);
            } else {
                holder = (NumericHolder) convertView.getTag();
            }
            if (holder.tvTitle != null) {
                Utils.setText(holder.tvTitle, taskTitle);
            }
            if (holder.etValue != null) {
                if (holder.watcher != null) {
                    holder.etValue.removeTextChangedListener(holder.watcher);
                }
                holder.etValue.setText(dTask.getWeightAnswer() > 0 ? String.valueOf(dTask.getWeightAnswer()) : "");
                Utils.applyAppFont(holder.etValue);
                TextWatcher watcher = new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        int val = 0;
                        if (s != null) {
                            String trimmed = s.toString().trim();
                            if (!trimmed.isEmpty()) {
                                try {
                                    val = Math.max(0, Integer.parseInt(trimmed));
                                } catch (NumberFormatException ignored) {
                                    val = 0;
                                }
                            }
                        }
                        if (dTask.getWeightAnswer() != val) {
                            dTask.setWeightAnswer(val);
                            dTask.setCalculatedWeight(task.getWeight() * val);
                            TasksDetailsAdapter.this.scheduleNumericSave(dTask);
                            TasksDetailsAdapter.this.notifyProgressChanged();
                        }
                    }
                };
                holder.watcher = watcher;
                holder.etValue.addTextChangedListener(watcher);
            }
        } else if (viewType == VIEW_TYPE_CHECKBOX) {
            CheckBoxHolder holder;
            if (convertView == null || !(convertView.getTag() instanceof CheckBoxHolder)) {
                convertView = this.inflater.inflate(R.layout.tasks_checkbox_item_ar, parent, false);
                holder = new CheckBoxHolder();
                holder.tvTaskName = (TextView) convertView.findViewById(R.id.tvTaskName);
                holder.chkIsDone = (CheckBox) convertView.findViewById(R.id.ChkIsDone);
                convertView.setTag(holder);
            } else {
                holder = (CheckBoxHolder) convertView.getTag();
            }
            Utils.setText(holder.tvTaskName, taskTitle);
            holder.chkIsDone.setTag(dTask);
            holder.chkIsDone.setChecked(dTask.getWeightAnswer() != 0);
            holder.chkIsDone.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DailyTask target = (DailyTask) v.getTag();
                    if (((CheckBox) v).isChecked()) {
                        target.setWeightAnswer(1);
                        target.setCalculatedWeight(target.getTask().getWeight());
                    } else {
                        target.setWeightAnswer(0);
                        target.setCalculatedWeight(0);
                    }
                    TasksDetailsAdapter.this.saveTaskAsync(target);
                    TasksDetailsAdapter.this.notifyProgressChanged();
                }
            });
        } else {
            SpinnerHolder holder;
            if (convertView == null || !(convertView.getTag() instanceof SpinnerHolder)) {
                convertView = this.inflater.inflate(R.layout.tasksdropdownitem_ar, parent, false);
                holder = new SpinnerHolder();
                holder.tvTaskName = (TextView) convertView.findViewById(R.id.tvTaskName);
                holder.spinnerOptions = (Button) convertView.findViewById(R.id.spinnerOptions);
                convertView.setTag(holder);
            } else {
                holder = (SpinnerHolder) convertView.getTag();
            }
            Utils.setText(holder.tvTaskName, taskTitle);
            String[] rawOptions = task.getOption();
            int currentIdx = (rawOptions != null && rawOptions.length > 0 && dTask.getWeightAnswer() >= 0 && dTask.getWeightAnswer() < rawOptions.length)
                    ? dTask.getWeightAnswer()
                    : 0;
            holder.spinnerOptions.setBackgroundResource(currentIdx > 0
                    ? R.drawable.bg_dropdown_selector_selected
                    : R.drawable.bg_dropdown_selector);
            holder.spinnerOptions.setTextColor(this.ctx.getColor(currentIdx > 0
                    ? R.color.azkari_text_primary
                    : R.color.azkari_text_body));
            holder.spinnerOptions.setTextSize(13.5f);
            String currentLabel = (rawOptions != null && rawOptions.length > 0) ? rawOptions[currentIdx].trim() : "";
            Utils.setText(holder.spinnerOptions, currentLabel);
            holder.spinnerOptions.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View arg0) {
                    final DailyTask target = TasksDetailsAdapter.this.list.get(position);
                    String[] opts = target.getTask().getOption();
                    if (opts == null || opts.length == 0) {
                        return;
                    }
                    String[] cleanOpts = new String[opts.length];
                    for (int i = 0; i < opts.length; i++) {
                        cleanOpts[i] = opts[i] != null ? opts[i].trim() : "";
                    }
                    int selected = target.getWeightAnswer();
                    if (selected < 0 || selected >= cleanOpts.length) {
                        selected = 0;
                    }
                    TasksDetailsAdapter.this.dismissDialog();
                    TasksDetailsAdapter.this.activeDialog = DialogHelper.showSingleChoiceDialog(
                            TasksDetailsAdapter.this.ctx,
                            target.getTask().getText(),
                            cleanOpts,
                            selected,
                            DialogHelper.isRtlLanguage(),
                            null,
                            new DialogHelper.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(int index) {
                                    TasksDetailsAdapter.this.activeDialog = null;
                                    target.setWeightAnswer(index);
                                    target.setCalculatedWeight(target.getTask().getWeight() * index);
                                    TasksDetailsAdapter.this.saveTaskAsync(target);
                                    TasksDetailsAdapter.this.notifyDataSetChanged();
                                    TasksDetailsAdapter.this.notifyProgressChanged();
                                }
                            });
                }
            });
        }
        return convertView;
    }
}
