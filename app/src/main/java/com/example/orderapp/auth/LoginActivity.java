package com.example.orderapp.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.orderapp.R;
import com.example.orderapp.client.ClientMainActivity;
import com.example.orderapp.admin.AdminMainActivity;
import com.example.orderapp.utils.FirebaseHelper;
import com.example.orderapp.utils.SessionManager;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private FirebaseHelper firebaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseHelper = FirebaseHelper.getInstance();
        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        setupListeners();
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> loginUser());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);

        firebaseHelper.getAuth().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseHelper.getAuth().getCurrentUser();
                        if (firebaseUser != null) {
                            // Получаем данные пользователя из базы
                            firebaseHelper.getUsersRef().child(firebaseUser.getUid())
                                    .addListenerForSingleValueEvent(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(DataSnapshot dataSnapshot) {
                                            String name = dataSnapshot.child("name").getValue(String.class);
                                            String role = dataSnapshot.child("role").getValue(String.class);

                                            if (name == null) name = "Пользователь";
                                            if (role == null) role = "user";

                                            // Сохраняем сессию
                                            sessionManager.saveLoginSession(
                                                    firebaseUser.getUid(),
                                                    email,
                                                    name,
                                                    role
                                            );

                                            // Переходим в нужную активность
                                            navigateByRole(role);
                                        }

                                        @Override
                                        public void onCancelled(DatabaseError databaseError) {
                                            Toast.makeText(LoginActivity.this,
                                                    "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
                                            btnLogin.setEnabled(true);
                                        }
                                    });
                        }
                    } else {
                        Toast.makeText(LoginActivity.this,
                                "Ошибка: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        btnLogin.setEnabled(true);
                    }
                });
    }

    private void navigateByRole(String role) {
        Intent intent;
        if ("admin".equals(role)) {
            intent = new Intent(this, AdminMainActivity.class);
        } else {
            intent = new Intent(this, ClientMainActivity.class);
        }
        startActivity(intent);
        finish();
    }
}