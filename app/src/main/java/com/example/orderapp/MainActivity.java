package com.example.orderapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.orderapp.auth.LoginActivity;
import com.example.orderapp.client.ClientMainActivity;
import com.example.orderapp.admin.AdminMainActivity;
import com.example.orderapp.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);

        // Небольшая задержка для плавного перехода
        new android.os.Handler().postDelayed(() -> {
            checkUserAndNavigate();
        }, 500);
    }

    private void checkUserAndNavigate() {
        if (auth.getCurrentUser() != null && sessionManager.isLoggedIn()) {
            // Пользователь уже вошел
            String role = sessionManager.getUserRole();
            if ("admin".equals(role)) {
                startActivity(new Intent(this, AdminMainActivity.class));
            } else {
                startActivity(new Intent(this, ClientMainActivity.class));
            }
        } else {
            // Переходим на экран входа
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }
}