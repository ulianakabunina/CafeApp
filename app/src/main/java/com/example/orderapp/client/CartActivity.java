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
import com.example.orderapp.model.Order;
import com.example.orderapp.utils.CartManager;
import com.example.orderapp.utils.FirebaseHelper;
import com.example.orderapp.utils.SessionManager;
import com.google.firebase.database.DatabaseReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private TextView tvTotal, tvEmpty;
    private Button btnOrder, btnPreorder;
    private SessionManager sessionManager;
    private FirebaseHelper firebaseHelper;
    private CartManager cartManager;
    private DatabaseReference ordersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        sessionManager = new SessionManager(this);
        firebaseHelper = FirebaseHelper.getInstance();
        cartManager = CartManager.getInstance(this);
        ordersRef = firebaseHelper.getOrdersRef();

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
        adapter = new CartAdapter(cartManager.getCartItems(), new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged(int position, int newQuantity) {
                cartManager.updateQuantity(position, newQuantity);
                updateTotal();
                adapter.notifyDataSetChanged();
                checkIfEmpty();
            }

            @Override
            public void onItemRemoved(int position) {
                cartManager.removeFromCart(position);
                updateTotal();
                adapter.notifyDataSetChanged();
                checkIfEmpty();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadCartItems() {
        adapter.notifyDataSetChanged();
        updateTotal();
        checkIfEmpty();
    }

    private void updateTotal() {
        double total = cartManager.getTotalPrice();
        tvTotal.setText(String.format("💰 Итого: %.2f руб.", total));
    }

    private void checkIfEmpty() {
        if (cartManager.getItemCount() == 0) {
            tvEmpty.setVisibility(android.view.View.VISIBLE);
            recyclerView.setVisibility(android.view.View.GONE);
            btnOrder.setEnabled(false);
            btnPreorder.setEnabled(false);
            tvEmpty.setText("🛒 Корзина пуста");
        } else {
            tvEmpty.setVisibility(android.view.View.GONE);
            recyclerView.setVisibility(android.view.View.VISIBLE);
            btnOrder.setEnabled(true);
            btnPreorder.setEnabled(true);
        }
    }

    private void createOrder(boolean isPreorder) {
        // Проверка авторизации
        if (firebaseHelper.getAuth().getCurrentUser() == null) {
            Toast.makeText(this, "❌ Ошибка: пользователь не авторизован", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = sessionManager.getUserId();
        String userName = sessionManager.getUserName();
        String userEmail = sessionManager.getUserEmail();

        if (userId == null || userName == null) {
            Toast.makeText(this, "❌ Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cartManager.getItemCount() == 0) {
            Toast.makeText(this, "❌ Корзина пуста", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем заказ
        Order order = new Order(userId, userName, userEmail);

        // Добавляем товары из корзины
        HashMap<String, Integer> itemsMap = new HashMap<>();
        for (int i = 0; i < cartManager.getCartItems().size(); i++) {
            String productId = cartManager.getCartItems().get(i).getProduct().getId();
            int quantity = cartManager.getCartItems().get(i).getQuantity();
            itemsMap.put(productId, quantity);
        }
        order.setItems(itemsMap);

        // Устанавливаем сумму
        double total = cartManager.getTotalPrice();
        order.setTotalPrice(total);

        order.setPreorder(isPreorder);
        order.setStatus("pending");
        order.setOrderTime(System.currentTimeMillis());

        if (isPreorder) {
            order.setDesiredTime(System.currentTimeMillis() + 3600000);
        }

        // Сохраняем в Firebase
        String orderId = ordersRef.push().getKey();
        order.setId(orderId);

        ordersRef.child(orderId).setValue(order)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "✅ Заказ #" + orderId.substring(0, 6) + " создан!", Toast.LENGTH_SHORT).show();

                    // Очищаем корзину
                    cartManager.clearCart();
                    adapter.notifyDataSetChanged();
                    updateTotal();
                    checkIfEmpty();

                    finish();
                })
                .addOnFailureListener(e -> {
                    String error = e.getMessage();
                    if (error != null && error.contains("Permission denied")) {
                        Toast.makeText(this, "❌ Ошибка доступа к БД. Проверьте правила Firebase!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "❌ Ошибка: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showPreorderDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("⏰ Предзаказ");

        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_preorder, null);
        builder.setView(dialogView);

        android.widget.EditText etDate = dialogView.findViewById(R.id.etDate);
        android.widget.EditText etTime = dialogView.findViewById(R.id.etTime);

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

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems();
    }
}