package com.example.orderapp.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.orderapp.R;
import com.example.orderapp.auth.LoginActivity;
import com.example.orderapp.fragment.CafeFragment;
import com.example.orderapp.fragment.MenuFragment;
import com.example.orderapp.fragment.OrderFragment;
import com.example.orderapp.utils.FirebaseHelper;
import com.example.orderapp.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminMainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private FirebaseHelper firebaseHelper;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        sessionManager = new SessionManager(this);
        firebaseHelper = FirebaseHelper.getInstance();

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        setupNavigation();

        // Открываем первый фрагмент по умолчанию
        if (savedInstanceState == null) {
            loadFragment(new OrderFragment());
        }
    }

    private void setupNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_orders) {
                loadFragment(new OrderFragment());
                return true;
            } else if (itemId == R.id.nav_menu) {
                loadFragment(new MenuFragment());
                return true;
            } else if (itemId == R.id.nav_cafe) {
                loadFragment(new CafeFragment());
                return true;
            } else if (itemId == R.id.nav_profile) {
                logout();
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void logout() {
        sessionManager.logout();
        firebaseHelper.getAuth().signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}