package com.example.todoapp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.Toast;
import android.database.Cursor;
import android.view.View;
import android.widget.CheckBox;

import java.util.ArrayList;

public class TaskListActivity extends AppCompatActivity {

    private static final String TAG = "TaskListActivity";
    private DBHelper dbHelper;
    private ListView listView;
    private TaskAdapter adapter;
    private ArrayList<Task> taskList;
    private int lastPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        dbHelper = new DBHelper(this);

        listView = findViewById(R.id.listView);
        if (listView == null) {
            Log.e(TAG, "ListView with id 'listView' not found in activity_task_list.xml");
            Toast.makeText(this, "Ошибка: ListView не найден в макете", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Ensure ListView supports long clicks
        listView.setLongClickable(true);

        // Check if table exists
        if (!dbHelper.doesTableExist()) {
            Log.e(TAG, "Database table 'tasks' does not exist");
            Toast.makeText(this, "Ошибка: база данных не инициализирована", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        taskList = new ArrayList<>();
        adapter = new TaskAdapter(this, taskList);
        listView.setAdapter(adapter);

        if (savedInstanceState != null) {
            lastPosition = savedInstanceState.getInt("scrollPosition", -1);
        }

        loadTasks();

        listView.setOnItemLongClickListener((adapterView, view, i, l) -> {
            Log.d(TAG, "Long press detected on position: " + i);
            if (i >= 0 && i < taskList.size()) {
                Task task = taskList.get(i);
                Log.d(TAG, "Attempting to delete task with id: " + task.id);
                new AlertDialog.Builder(this)
                        .setTitle("Подтверждение")
                        .setMessage("Вы хотите удалить задачу: " + task.title + "?")
                        .setPositiveButton("Да", (dialog, which) -> {
                            if (dbHelper.deleteTask(task.id)) {
                                Toast.makeText(this, "Задача удалена", Toast.LENGTH_SHORT).show();
                                loadTasks();
                            } else {
                                Log.e(TAG, "Deletion failed for task id: " + task.id);
                                Toast.makeText(this, "Ошибка при удалении. Проверьте Logcat.", Toast.LENGTH_LONG).show();
                            }
                        })
                        .setNegativeButton("Нет", null)
                        .show();
            } else {
                Log.e(TAG, "Invalid position for long press: " + i);
                Toast.makeText(this, "Ошибка: задача не найдена", Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    public void onCheckboxClicked(View view) {
        CheckBox checkBox = (CheckBox) view;
        Integer position = (Integer) checkBox.getTag();
        if (position != null && position >= 0 && position < taskList.size()) {
            Task task = taskList.get(position);
            int newStatus = checkBox.isChecked() ? 1 : 0;
            if (dbHelper.updateTaskStatus(task.id, newStatus)) {
                task.status = newStatus;
                adapter.notifyDataSetChanged();
            } else {
                checkBox.setChecked(task.status == 1);
                Toast.makeText(this, "Ошибка при обновлении статуса", Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.e(TAG, "Invalid checkbox position: " + position);
            checkBox.setChecked(!checkBox.isChecked());
        }
    }

    private void loadTasks() {
        taskList.clear();
        Cursor cursor = dbHelper.getAllTasks();
        if (cursor == null) {
            Log.e(TAG, "getAllTasks returned null cursor");
            Toast.makeText(this, "Ошибка при загрузке задач. Проверьте Logcat.", Toast.LENGTH_LONG).show();
            return;
        }

        int idIndex = cursor.getColumnIndex("_id");
        int titleIndex = cursor.getColumnIndex("title");
        int descIndex = cursor.getColumnIndex("description");
        int statusIndex = cursor.getColumnIndex("status");
        int createdAtIndex = cursor.getColumnIndex("created_at");

        if (idIndex == -1 || titleIndex == -1 || statusIndex == -1 || createdAtIndex == -1) {
            Log.e(TAG, "Invalid database columns: id=" + idIndex + ", title=" + titleIndex + ", desc=" + descIndex + ", status=" + statusIndex + ", created_at=" + createdAtIndex);
            Toast.makeText(this, "Ошибка: некорректная структура базы данных", Toast.LENGTH_LONG).show();
            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {
            Task task = new Task();
            task.id = cursor.getInt(idIndex);
            task.title = cursor.getString(titleIndex);
            task.description = cursor.getString(descIndex);
            task.status = cursor.getInt(statusIndex);
            task.createdAt = cursor.getString(createdAtIndex);
            taskList.add(task);
        }
        cursor.close();
        adapter.notifyDataSetChanged();

        if (lastPosition != -1 && listView != null) {
            listView.setSelection(lastPosition);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (listView != null) {
            outState.putInt("scrollPosition", listView.getFirstVisiblePosition());
        }
    }

    public static class Task {
        int id;
        String title;
        String description;
        int status;
        String createdAt;
    }
}