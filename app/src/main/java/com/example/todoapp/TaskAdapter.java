package com.example.todoapp;

import android.content.Context;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.TextView;
import java.util.ArrayList;

public class TaskAdapter extends ArrayAdapter<TaskListActivity.Task> {

    private static final String TAG = "TaskAdapter";

    public TaskAdapter(Context context, ArrayList<TaskListActivity.Task> tasks) {
        super(context, 0, tasks);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TaskListActivity.Task task = getItem(position);
        if (convertView == null) {
            try {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.task_item, parent, false);
            } catch (Exception e) {
                Log.e(TAG, "Failed to inflate task_item.xml: " + e.getMessage());
                return convertView;
            }
        }

        CheckBox checkBox = convertView.findViewById(R.id.taskCheckBox);
        if (checkBox == null) {
            Log.e(TAG, "taskCheckBox not found in task_item.xml for position " + position);
            return convertView;
        }

        TextView taskText = convertView.findViewById(R.id.taskText);
        if (taskText == null) {
            Log.e(TAG, "taskText not found in task_item.xml for position " + position);
            return convertView;
        }

        checkBox.setTag(position);
        checkBox.setChecked(task.status == 1);
        checkBox.setOnClickListener(((TaskListActivity) getContext())::onCheckboxClicked);

        String display = "<b>" + task.title + "</b><br>" +
                "<i>" + (task.description != null ? task.description : "") + "</i><br>" +
                task.createdAt;
        taskText.setText(Html.fromHtml(display, Html.FROM_HTML_MODE_LEGACY));

        // Ensure text color is set explicitly for monochrome UI
        taskText.setTextColor(getContext().getResources().getColor(R.color.white));
        checkBox.setTextColor(getContext().getResources().getColor(R.color.gray_light));

        return convertView;
    }
}