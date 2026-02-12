package com.example.orderapp.client;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.adapter.CartAdapter;
import com.example.orderapp.model.CartItem;
import com.example.orderapp.model.Product;
import com.example.orderapp.model.Order;
import com.example.orderapp.utils.FirebaseHelper;
import com.example.orderapp.utils.SessionManager;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<CartItem> cartItems = new ArrayList<>();
    private TextView tvTotal, tvEmpty;
    private Button btnOrder, btnPreorder;
    private SessionManager sessionManager;
    private FirebaseHelper firebaseHelper;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        sessionManager = new SessionManager(this);
        firebaseHelper = FirebaseHelper.getInstance();
        ordersRef = FirebaseDatabase.getInstance().getReference("orders");

        recyclerView = findViewById(R.id.recyclerView);
        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnOrder = findViewById(R.id.btnOrder);
        btnPreorder = findViewById(R.id.btnPreorder);

        setupRecyclerView();
        loadCartItems();

        btnOrder.setOnClickListener(v -> createOrder(false));
        btnPreorder.setOnClickListener(v -> showPreorderDialog());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(cartItems, new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged(int position, int newQuantity) {
                if (newQuantity <= 0) {
                    cartItems.remove(position);
                } else {
                    cartItems.get(position).setQuantity(newQuantity);
                }
                updateTotal();
                adapter.notifyDataSetChanged();
                checkIfEmpty();
            }

            @Override
            public void onItemRemoved(int position) {
                cartItems.remove(position);
                updateTotal();
                adapter.notifyDataSetChanged();
                checkIfEmpty();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    // ============ ЭТОТ МЕТОД НУЖНО ЗАМЕНИТЬ ============
    private void loadCartItems() {
        cartItems.clear();

        // ТЕСТОВЫЕ ДАННЫЕ - УБЕРИ ПОСЛЕ ТОГО КАК ЗАРАБОТАЕТ ПЕРЕДАЧА КОРЗИНЫ
        Product testProduct = new Product("Кофе", "Вкусный кофе", 150);
        testProduct.setId("test1");
        cartItems.add(new CartItem(testProduct, 2));

        Product testProduct2 = new Product("Бургер", "С говядиной", 300);
        testProduct2.setId("test2");
        cartItems.add(new CartItem(testProduct2, 1));

        adapter.notifyDataSetChanged();
        updateTotal();
        checkIfEmpty();
    }
    // =================================================

    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        tvTotal.setText(String.format("💰 Итого: %.2f руб.", total));
    }

    private void checkIfEmpty() {
        if (cartItems.isEmpty()) {
            tvEmpty.setVisibility(android.view.View.VISIBLE);
            recyclerView.setVisibility(android.view.View.GONE);
            btnOrder.setEnabled(false);
            btnPreorder.setEnabled(false);
        } else {
            tvEmpty.setVisibility(android.view.View.GONE);
            recyclerView.setVisibility(android.view.View.VISIBLE);
            btnOrder.setEnabled(true);
            btnPreorder.setEnabled(true);
        }
    }

    private void createOrder(boolean isPreorder) {
        String userId = sessionManager.getUserId();
        String userName = sessionManager.getUserName();
        String userEmail = sessionManager.getUserEmail();

        if (userId == null) {
            Toast.makeText(this, "❌ Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем заказ
        Order order = new Order(userId, userName, userEmail);

        // Добавляем товары
        HashMap<String, Integer> itemsMap = new HashMap<>();
        for (CartItem cartItem : cartItems) {
            itemsMap.put(cartItem.getProduct().getId(), cartItem.getQuantity());
        }
        order.setItems(itemsMap);
        order.setTotalPrice(calculateTotal());
        order.setPreorder(isPreorder);

        if (isPreorder) {
            // Время предзаказа
            order.setDesiredTime(System.currentTimeMillis() + 3600000); // +1 час
        }

        // Сохраняем в Firebase
        String orderId = ordersRef.push().getKey();
        order.setId(orderId);

        ordersRef.child(orderId).setValue(order)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "✅ Заказ создан!", Toast.LENGTH_SHORT).show();
                    // Очищаем корзину
                    cartItems.clear();
                    adapter.notifyDataSetChanged();
                    updateTotal();
                    checkIfEmpty();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "❌ Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private double calculateTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        return total;
    }

    private void showPreorderDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("⏰ Предзаказ");

        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_preorder, null);
        builder.setView(dialogView);

        android.widget.EditText etDate = dialogView.findViewById(R.id.etDate);
        android.widget.EditText etTime = dialogView.findViewById(R.id.etTime);

        // Устанавливаем текущую дату и время +1 час
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        Date now = new Date();
        Date oneHourLater = new Date(now.getTime() + 3600000);

        etDate.setText(dateFormat.format(oneHourLater));
        etTime.setText(timeFormat.format(oneHourLater));

        builder.setPositiveButton("✅ Подтвердить", (dialog, which) -> {
            String dateStr = etDate.getText().toString();
            String timeStr = etTime.getText().toString();

            try {
                SimpleDateFormat fullFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
                Date desiredDate = fullFormat.parse(dateStr + " " + timeStr);

                if (desiredDate != null && desiredDate.after(new Date())) {
                    createOrder(true);
                } else {
                    Toast.makeText(this, "❌ Укажите будущее время", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "❌ Неверный формат даты", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("❌ Отмена", null);
        builder.show();
    }
}