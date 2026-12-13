package com.arttech.ramadan;

import android.content.Context;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import com.arttech.custom.dialogs.CustomSpinnerDialogExtras;
import com.dot.azkari.DetailsTasks;
import com.dot.azkari.DialogHelper;
import com.dot.azkari.R;
import com.dot.azkari.Utils;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class TasksDetailsAdapter extends BaseAdapter {
    public static final int REQUESTCODE = 1;
    public Context ctx;
    public ArrayList<DailyTask> list;
    private OnTaskProgressChangedListener progressChangedListener;

    public interface OnTaskProgressChangedListener {
        void onTaskProgressChanged();
    }

    public TasksDetailsAdapter(DetailsTasks detailsTasks, ArrayList<DailyTask> listTasksTypes) {
        this.list = listTasksTypes;
        this.ctx = detailsTasks;
    }

    public void setOnTaskProgressChangedListener(OnTaskProgressChangedListener listener) {
        this.progressChangedListener = listener;
    }

    private void notifyProgressChanged() {
        if (this.progressChangedListener != null) {
            this.progressChangedListener.onTaskProgressChanged();
        }
    }

    private void bindTaskPercentBadge(TextView tvPercent, Task task, int weightAnswer) {
        if (tvPercent == null) {
            return;
        }
        int percent = TasksDBAdapter.computeTaskPercent(task, weightAnswer);
        tvPercent.setText(percent + "%");
        if (percent >= 100) {
            tvPercent.setTextColor(this.ctx.getColor(R.color.azkari_emerald_bright));
        } else if (percent > 0) {
            tvPercent.setTextColor(this.ctx.getColor(R.color.azkari_gold));
        } else {
            tvPercent.setTextColor(this.ctx.getColor(R.color.azkari_text_muted));
        }
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.list != null ? this.list.size() : 0;
    }

    @Override // android.widget.Adapter
    public Object getItem(int arg0) {
        return this.list.get(arg0);
    }

    @Override // android.widget.Adapter
    public long getItemId(int arg0) {
        return arg0;
    }

    @Override // android.widget.Adapter
    public View getView(final int position, View view, ViewGroup parent) {
        LayoutInflater mInflater = LayoutInflater.from(this.ctx);
        final DailyTask dTask = this.list.get(position);
        final Task task = dTask.getTask();
        if (view == null) {
            if (task.getViewType() == Task.ViewType.Numeric) {
                view = mInflater.inflate(R.layout.tasksnumericitem_ar, parent, false);
                view.setTag(Task.ViewType.Numeric);
            } else if (task.getViewType() == Task.ViewType.CheckBox) {
                view = mInflater.inflate(R.layout.tasks_checkbox_item_ar, parent, false);
                view.setTag(Task.ViewType.CheckBox);
            } else if (task.getViewType() == Task.ViewType.Spinner) {
                view = mInflater.inflate(R.layout.tasksdropdownitem_ar, parent, false);
                view.setTag(Task.ViewType.Spinner);
            }
        } else if (task.getViewType() == Task.ViewType.Numeric && !Task.ViewType.Numeric.equals(view.getTag())) {
            view = mInflater.inflate(R.layout.tasksnumericitem_ar, parent, false);
            view.setTag(Task.ViewType.Numeric);
        } else if (task.getViewType() == Task.ViewType.CheckBox && !Task.ViewType.CheckBox.equals(view.getTag())) {
            view = mInflater.inflate(R.layout.tasks_checkbox_item_ar, parent, false);
            view.setTag(Task.ViewType.CheckBox);
        } else if (task.getViewType() == Task.ViewType.Spinner && !Task.ViewType.Spinner.equals(view.getTag())) {
            view = mInflater.inflate(R.layout.tasksdropdownitem_ar, parent, false);
            view.setTag(Task.ViewType.Spinner);
        } else {
            Log.i("ListTasks", "  reused");
        }

        final TextView tvPercent = (TextView) view.findViewById(R.id.tvTaskPercent);
        String taskTitle = task.getText() != null ? task.getText().trim() : "";

        if (task.getViewType() == Task.ViewType.Numeric) {
            TextView tvTitle = (TextView) view.findViewById(R.id.tvTitle);
            if (tvTitle != null) {
                Utils.setText(tvTitle, taskTitle);
            }
            bindTaskPercentBadge(tvPercent, task, dTask.getWeightAnswer());
            EditText t2v = (EditText) view.findViewById(R.id.etValue);
            if (t2v != null) {
                Object prevWatcher = t2v.getTag();
                if (prevWatcher instanceof TextWatcher) {
                    t2v.removeTextChangedListener((TextWatcher) prevWatcher);
                }
                t2v.setText(dTask.getWeightAnswer() > 0 ? String.valueOf(dTask.getWeightAnswer()) : "");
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
                            TasksDBAdapter.getInstance(TasksDetailsAdapter.this.ctx).UpdateDailyTask(dTask);
                            bindTaskPercentBadge(tvPercent, task, val);
                            notifyProgressChanged();
                        }
                    }
                };
                t2v.setTag(watcher);
                t2v.addTextChangedListener(watcher);
            }
        } else if (task.getViewType() == Task.ViewType.CheckBox) {
            CheckBox tsv = (CheckBox) view.findViewById(R.id.ChkIsDone);
            tsv.setTag(dTask);
            TextView taskNameTextView = (TextView) view.findViewById(R.id.tvTaskName);
            Utils.setText(taskNameTextView, taskTitle);
            bindTaskPercentBadge(tvPercent, task, dTask.getWeightAnswer());
            tsv.setOnClickListener(new View.OnClickListener() { // from class: com.arttech.ramadan.TasksDetailsAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    DailyTask dTask2 = (DailyTask) ((CheckBox) v).getTag();
                    if (((CheckBox) v).isChecked()) {
                        dTask2.setWeightAnswer(1);
                        dTask2.setCalculatedWeight(dTask2.getTask().getWeight());
                    } else {
                        dTask2.setWeightAnswer(0);
                        dTask2.setCalculatedWeight(0);
                    }
                    TasksDBAdapter.getInstance(TasksDetailsAdapter.this.ctx).UpdateDailyTask(dTask2);
                    bindTaskPercentBadge(tvPercent, dTask2.getTask(), dTask2.getWeightAnswer());
                    notifyProgressChanged();
                }
            });
            tsv.setChecked(dTask.getWeightAnswer() != 0);
        } else if (task.getViewType() == Task.ViewType.Spinner) {
            Button spin = (Button) view.findViewById(R.id.spinnerOptions);
            spin.setBackgroundResource(R.drawable.bg_pill_selector);
            spin.setTextColor(this.ctx.getColor(R.color.azkari_text_primary));
            spin.setTextSize(13.0f);
            TextView tv = (TextView) view.findViewById(R.id.tvTaskName);
            Utils.setText(tv, taskTitle);
            String[] rawOptions = dTask.getTask().getOption();
            int currentIdx = (rawOptions.length > 0 && dTask.getWeightAnswer() >= 0 && dTask.getWeightAnswer() < rawOptions.length)
                    ? dTask.getWeightAnswer()
                    : 0;
            String currentLabel = rawOptions.length > 0 ? rawOptions[currentIdx].trim() : "";
            Utils.setText(spin, currentLabel);
            bindTaskPercentBadge(tvPercent, task, currentIdx);
            spin.setOnClickListener(new View.OnClickListener() { // from class: com.arttech.ramadan.TasksDetailsAdapter.2
                @Override // android.view.View.OnClickListener
                public void onClick(View arg0) {
                    final DailyTask dTask2 = TasksDetailsAdapter.this.list.get(position);
                    String[] opts = dTask2.getTask().getOption();
                    if (opts == null || opts.length == 0) {
                        return;
                    }
                    String[] cleanOpts = new String[opts.length];
                    for (int i = 0; i < opts.length; i++) {
                        cleanOpts[i] = opts[i] != null ? opts[i].trim() : "";
                    }
                    int selected = dTask2.getWeightAnswer();
                    if (selected < 0 || selected >= cleanOpts.length) {
                        selected = 0;
                    }
                    DialogHelper.showSingleChoiceDialog(
                            TasksDetailsAdapter.this.ctx,
                            dTask2.getTask().getText(),
                            cleanOpts,
                            selected,
                            DialogHelper.isRtlLanguage(),
                            null,
                            new DialogHelper.OnItemSelectedListener() {
                                @Override
                                public void onItemSelected(int index) {
                                    dTask2.setWeightAnswer(index);
                                    dTask2.setCalculatedWeight(dTask2.getTask().getWeight() * index);
                                    TasksDBAdapter.getInstance(TasksDetailsAdapter.this.ctx).UpdateDailyTask(dTask2);
                                    TasksDetailsAdapter.this.notifyDataSetChanged();
                                    TasksDetailsAdapter.this.notifyProgressChanged();
                                }
                            });
                }
            });
        }
        return view;
    }

    private View GetVisibleItemAtPostion(ListView listView, int Position) {
        if (listView == null) {
            return null;
        }
        int firstPosition = listView.getFirstVisiblePosition() - listView.getHeaderViewsCount();
        int wantedChild = Position - firstPosition;
        if (wantedChild < 0 || wantedChild >= listView.getChildCount()) {
            return null;
        }
        return listView.getChildAt(wantedChild);
    }

    public boolean onActivityResult(int requestCode, int resultCode, Intent data, ListView lv) {
        if (requestCode == 1 && data != null) {
            String checkedStr = data.getStringExtra(CustomSpinnerDialogExtras.CHECKED_INDEX);
            String posStr = data.getStringExtra(CustomSpinnerDialogExtras.ITEM_POSITION);
            if (checkedStr == null || posStr == null) {
                return false;
            }
            int index = Integer.parseInt(checkedStr);
            int pos = Integer.parseInt(posStr);
            if (pos < 0 || pos >= this.list.size()) {
                return false;
            }
            DailyTask dTask = this.list.get(pos);
            String[] options = dTask.getTask().getOption();
            if (index < 0 || index >= options.length) {
                return false;
            }
            dTask.setWeightAnswer(index);
            dTask.setCalculatedWeight(dTask.getTask().getWeight() * index);
            TasksDBAdapter.getInstance(this.ctx).UpdateDailyTask(dTask);
            View visibleItem = GetVisibleItemAtPostion(lv, pos);
            if (visibleItem != null) {
                Button spinBtn = (Button) visibleItem.findViewById(R.id.spinnerOptions);
                if (spinBtn != null) {
                    Utils.setText(spinBtn, options[index].trim());
                }
                TextView tvPercent = (TextView) visibleItem.findViewById(R.id.tvTaskPercent);
                bindTaskPercentBadge(tvPercent, dTask.getTask(), index);
                notifyProgressChanged();
                return false;
            }
            notifyDataSetChanged();
            notifyProgressChanged();
            return false;
        }
        return false;
    }
}
