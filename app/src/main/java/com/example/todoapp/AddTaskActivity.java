package com.example.todoapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private static final String TAG = "AddTaskActivity";
    private DBHelper dbHelper;
    private EditText titleInput, descInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        dbHelper = new DBHelper(this);

        titleInput = findViewById(R.id.titleInput);
        descInput = findViewById(R.id.descInput);
        Button addButton = findViewById(R.id.addButton);

        if (savedInstanceState != null) {
            titleInput.setText(savedInstanceState.getString("title"));
            descInput.setText(savedInstanceState.getString("description"));
        }

        // Check if table exists before attempting to add
        if (!dbHelper.doesTableExist()) {
            Toast.makeText(this, "Ошибка: база данных не инициализирована", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        addButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String desc = descInput.getText().toString().trim();
            String createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

            if (title.isEmpty()) {
                Toast.makeText(this, "Введите заголовок!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.insertTask(title, desc, createdAt)) {
                Toast.makeText(this, "Задача добавлена", Toast.LENGTH_SHORT).show();
                titleInput.setText("");
                descInput.setText("");
            } else {
                Toast.makeText(this, "Ошибка при добавлении задачи. Проверьте Logcat.", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("title", titleInput.getText().toString());
        outState.putString("description", descInput.getText().toString());
    }
}