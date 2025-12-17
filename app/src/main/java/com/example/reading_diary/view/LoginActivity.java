package com.example.reading_diary.view;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.reading_diary.MainActivity;
import com.example.reading_diary.R;
import com.example.reading_diary.model.BookDatabase;
import com.example.reading_diary.model.User;
import com.example.reading_diary.model.UserDao;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput, passwordInput;
    private UserDao userDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userDao = BookDatabase.getDatabase(this).userDao();

        usernameInput = findViewById(R.id.login_username);
        passwordInput = findViewById(R.id.login_password);
        Button btnLogin = findViewById(R.id.btn_login);
        Button btnRegister = findViewById(R.id.btn_register);

        btnLogin.setOnClickListener(v -> {
            String username = usernameInput.getText().toString();
            String password = passwordInput.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заповніть всі поля", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                User user = userDao.login(username, password);
                runOnUiThread(() -> {
                    if (user != null) {
                        SharedPreferences prefs = getSharedPreferences("DiaryPrefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putInt("USER_ID", user.getId());
                        editor.putString("USER_ROLE", user.getRole());
                        editor.apply();

                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Невірний логін або пароль", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });

        btnRegister.setOnClickListener(v -> {
            String username = usernameInput.getText().toString();
            String password = passwordInput.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заповніть всі поля", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                User existingUser = userDao.checkUser(username);
                if (existingUser != null) {
                    runOnUiThread(() -> Toast.makeText(this, "Користувач вже існує", Toast.LENGTH_SHORT).show());
                } else {
                    String role = username.equalsIgnoreCase("admin") ? "admin" : "user";
                    userDao.registerUser(new User(username, password, role));
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Реєстрація успішна! Роль: " + role, Toast.LENGTH_SHORT).show();
                        passwordInput.setText("");
                    });
                }
            }).start();
        });
    }
}