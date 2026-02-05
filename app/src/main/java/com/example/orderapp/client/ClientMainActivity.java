package com.example.orderapp.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.adapter.ProductAdapter;
import com.example.orderapp.auth.LoginActivity;
import com.example.orderapp.model.Product;
import com.example.orderapp.utils.FirebaseHelper;
import com.example.orderapp.utils.SessionManager;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class ClientMainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private SessionManager sessionManager;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_main);

        sessionManager = new SessionManager(this);
        firebaseHelper = FirebaseHelper.getInstance();

        // Настройка Toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Меню кафе");
        }

        recyclerView = findViewById(R.id.recyclerView);

        setupRecyclerView();
        loadProducts();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(productList, product -> {
            // Обработка клика по продукту - добавляем в корзину
            addToCart(product);
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadProducts() {
        firebaseHelper.getProductsRef().addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                productList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null && product.isAvailable()) {
                        product.setId(snapshot.getKey());
                        productList.add(product);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ClientMainActivity.this,
                        "Ошибка загрузки меню", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addToCart(Product product) {
        // TODO: Реализовать корзину
        Toast.makeText(this, "Добавлено в корзину: " + product.getName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_client, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_cart) {
            // Открыть корзину
            Toast.makeText(this, "Корзина", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_orders) {
            // Открыть мои заказы
            Toast.makeText(this, "Мои заказы", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_profile) {
            // Открыть профиль
            Toast.makeText(this, "Профиль", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        sessionManager.logout();
        firebaseHelper.getAuth().signOut();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}