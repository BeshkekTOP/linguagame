package com.example.linguagame;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.List;

public class UsersActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private ListView listViewUsers;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        // Настройка toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Users Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        databaseHelper = new DatabaseHelper(this);
        listViewUsers = findViewById(R.id.listViewUsers);

        // Загружаем список пользователей
        loadUsers();

        // Обработка долгого нажатия для удаления пользователя
        listViewUsers.setOnItemLongClickListener((parent, view, position, id) -> {
            String userInfo = adapter.getItem(position);
            if (userInfo != null) {
                String email = userInfo.split(" - ")[1]; // Получаем email из строки "Name - email"
                deleteUser(email);
            }
            return true;
        });
    }

    private void loadUsers() {
        List<String> users = databaseHelper.getAllUsers();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, users);
        listViewUsers.setAdapter(adapter);
    }

    private void deleteUser(String email) {
        if (databaseHelper.deleteUser(email)) {
            Toast.makeText(this, "User deleted successfully", Toast.LENGTH_SHORT).show();
            loadUsers(); // Перезагружаем список
        } else {
            Toast.makeText(this, "Failed to delete user", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
} 