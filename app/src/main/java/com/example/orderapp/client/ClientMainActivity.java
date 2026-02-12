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
import com.example.orderapp.utils.CartManager;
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
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_main);

        sessionManager = new SessionManager(this);
        firebaseHelper = FirebaseHelper.getInstance();
        cartManager = CartManager.getInstance(this);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("🍽️ Меню кафе");
        }

        recyclerView = findViewById(R.id.recyclerView);

        setupRecyclerView();
        loadProducts();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(productList, product -> {
            // Добавляем в корзину 1 шт
            cartManager.addToCart(product, 1);
            Toast.makeText(this, "✅ Добавлено: " + product.getName(), Toast.LENGTH_SHORT).show();
            invalidateOptionsMenu(); // Обновляем значок корзины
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
                        "❌ Ошибка загрузки меню", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_client, menu);

        // Показываем количество товаров в корзине
        MenuItem cartItem = menu.findItem(R.id.action_cart);
        int count = cartManager.getItemCount();
        if (count > 0) {
            cartItem.setTitle("🛒 (" + count + ")");
        } else {
            cartItem.setTitle("🛒");
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_cart) {
            startActivity(new Intent(this, CartActivity.class));
            return true;
        } else if (id == R.id.action_orders) {
            startActivity(new Intent(this, OrdersActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            showProfileDialog();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showProfileDialog() {
        String name = sessionManager.getUserName();
        String email = sessionManager.getUserEmail();
        String role = sessionManager.getUserRole();

        String message = "👤 " + name + "\n\n" + "📧 " + email + "\n\n" +
                "👑 Роль: " + ("admin".equals(role) ? "Администратор" : "Пользователь");

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Профиль")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void logout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("Да", (dialog, which) -> {
                    sessionManager.logout();
                    firebaseHelper.getAuth().signOut();
                    cartManager.clearCart(); // Очищаем корзину при выходе
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        invalidateOptionsMenu(); // Обновляем меню при возвращении
    }
}