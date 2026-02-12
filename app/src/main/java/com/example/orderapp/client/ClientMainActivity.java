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
import com.example.orderapp.model.CartItem;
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
    private List<CartItem> cartItems = new ArrayList<>(); // Корзина в памяти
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
            getSupportActionBar().setTitle("🍽️ Меню кафе");
        }

        recyclerView = findViewById(R.id.recyclerView);

        setupRecyclerView();
        loadProducts();
        loadCartFromPreferences(); // Загружаем корзину при запуске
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
        Toast.makeText(this, "🔄 Загружаем меню...", Toast.LENGTH_SHORT).show();

        firebaseHelper.getMenuRef().addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                productList.clear();

                if (dataSnapshot.exists() && dataSnapshot.getChildrenCount() > 0) {
                    // Загружаем из Firebase
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        Product product = snapshot.getValue(Product.class);
                        if (product != null && product.isAvailable()) {
                            product.setId(snapshot.getKey());
                            productList.add(product);
                        }
                    }

                    if (productList.isEmpty()) {
                        // Если в Firebase нет доступных товаров, создаем тестовые
                        createTestProducts();
                        Toast.makeText(ClientMainActivity.this,
                                "⚠️ Используем тестовые данные", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(ClientMainActivity.this,
                                "✅ Загружено " + productList.size() + " блюд", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Если в Firebase пусто, создаем тестовые данные
                    createTestProducts();
                    Toast.makeText(ClientMainActivity.this,
                            "⚠️ Используем тестовые данные", Toast.LENGTH_SHORT).show();
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // При ошибке создаем тестовые данные
                createTestProducts();
                adapter.notifyDataSetChanged();
                Toast.makeText(ClientMainActivity.this,
                        "⚠️ Ошибка Firebase, используем тестовые данные", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createTestProducts() {
        productList.clear();

        productList.add(createProduct("Кофе Американо", "Свежесваренный кофе", 150, "Напитки"));
        productList.add(createProduct("Чай черный", "Ароматный черный чай", 100, "Напитки"));
        productList.add(createProduct("Чизбургер", "С говяжьей котлетой и сыром", 300, "Бургеры"));
        productList.add(createProduct("Салат Цезарь", "С курицей и соусом", 250, "Салаты"));
        productList.add(createProduct("Тирамису", "Итальянский десерт", 200, "Десерты"));
        productList.add(createProduct("Картофель фри", "Хрустящая картошка", 150, "Закуски"));

        for (int i = 0; i < productList.size(); i++) {
            productList.get(i).setId("test_" + i);
        }
    }

    private Product createProduct(String name, String description, double price, String category) {
        Product product = new Product(name, description, price);
        product.setCategory(category);
        product.setAvailable(true);
        return product;
    }

    private void addToCart(Product product) {
        // Проверяем, есть ли уже такой товар в корзине
        boolean found = false;
        for (CartItem cartItem : cartItems) {
            if (cartItem.getProduct().getId().equals(product.getId())) {
                // Увеличиваем количество
                cartItem.setQuantity(cartItem.getQuantity() + 1);
                found = true;
                break;
            }
        }

        // Если товара нет в корзине, добавляем
        if (!found) {
            // Создаем копию продукта для корзины
            Product productCopy = new Product(
                    product.getName(),
                    product.getDescription(),
                    product.getPrice()
            );
            productCopy.setId(product.getId());
            productCopy.setCategory(product.getCategory());
            productCopy.setAvailable(product.isAvailable());

            cartItems.add(new CartItem(productCopy, 1));
        }

        Toast.makeText(this, "✅ Добавлено: " + product.getName(), Toast.LENGTH_SHORT).show();

        // Сохраняем корзину
        saveCartToPreferences();

        // Показываем количество товаров в корзине в ActionBar
        updateCartCountInMenu();
    }

    private void loadCartFromPreferences() {
        // TODO: Реализовать загрузку корзины из SharedPreferences
        // Пока используем пустую корзину
        cartItems.clear();
    }

    private void saveCartToPreferences() {
        // TODO: Реализовать сохранение корзины в SharedPreferences
        // Пока только в памяти
    }

    private void updateCartCountInMenu() {
        // Обновляем отображение количества в корзине
        // Можно добавить badge на иконку корзины
    }

    private int getCartItemCount() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += item.getQuantity();
        }
        return total;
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
            // Переход в корзину с передачей данных
            Intent intent = new Intent(this, CartActivity.class);
            // Здесь можно передать корзину через Intent или SharedPreferences
            startActivity(intent);
            return true;
        } else if (id == R.id.action_orders) {
            // Переход в мои заказы
            startActivity(new Intent(this, OrdersActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            // Показать профиль
            showProfileDialog();
            return true;
        } else if (id == R.id.action_logout) {
            // Выход из аккаунта
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showProfileDialog() {
        String name = sessionManager.getUserName();
        String email = sessionManager.getUserEmail();
        String role = sessionManager.getUserRole();

        String message = "👤 " + (name != null ? name : "Пользователь") + "\n\n"
                + "📧 " + (email != null ? email : "Не указано") + "\n\n"
                + "👑 Роль: " + ("admin".equals(role) ? "Администратор" : "Пользователь");

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("👤 Профиль")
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

                    // Очищаем корзину при выходе
                    cartItems.clear();
                    saveCartToPreferences();

                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    // Метод для получения корзины (может понадобиться для CartActivity)
    public List<CartItem> getCartItems() {
        return cartItems;
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Сохраняем корзину при выходе из приложения
        saveCartToPreferences();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // При возвращении обновляем отображение корзины
        updateCartCountInMenu();
    }
}