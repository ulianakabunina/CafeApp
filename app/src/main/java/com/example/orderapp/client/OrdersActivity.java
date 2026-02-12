package com.example.orderapp.client;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.adapter.OrderAdapter;
import com.example.orderapp.model.Order;
import com.example.orderapp.utils.FirebaseHelper;
import com.example.orderapp.utils.SessionManager;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private SessionManager sessionManager;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        sessionManager = new SessionManager(this);
        firebaseHelper = FirebaseHelper.getInstance();

        recyclerView = findViewById(R.id.recyclerView);

        setupRecyclerView();
        loadOrders();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(orderList, order -> {
            // Показать детали заказа
            showOrderDetails(order);
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadOrders() {
        String userId = sessionManager.getUserId();
        if (userId == null) {
            Toast.makeText(this, "❌ Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
            return;
        }

        firebaseHelper.getOrdersRef().orderByChild("userId")
                .equalTo(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        orderList.clear();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Order order = snapshot.getValue(Order.class);
                            if (order != null) {
                                order.setId(snapshot.getKey());
                                orderList.add(order);
                            }
                        }
                        adapter.notifyDataSetChanged();

                        if (orderList.isEmpty()) {
                            Toast.makeText(OrdersActivity.this,
                                    "📭 У вас пока нет заказов", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(OrdersActivity.this,
                                "❌ Ошибка загрузки заказов", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showOrderDetails(Order order) {
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(this);

        StringBuilder message = new StringBuilder();
        message.append("🆔 Заказ #").append(order.getId().substring(0, 8)).append("\n\n");
        message.append("📅 Дата: ").append(order.getFormattedOrderTime()).append("\n");
        message.append("📦 Статус: ").append(order.getStatusWithEmoji()).append("\n\n");

        if (order.isPreorder()) {
            message.append("⏰ Предзаказ на: ").append(order.getFormattedDesiredTime()).append("\n\n");
        }

        message.append("💰 Итого: ").append(String.format("%.2f руб.", order.getTotalPrice())).append("\n");

        if (order.getNotes() != null && !order.getNotes().isEmpty()) {
            message.append("\n📝 Примечание: ").append(order.getNotes());
        }

        builder.setTitle("Детали заказа")
                .setMessage(message.toString())
                .setPositiveButton("OK", null);

        if (order.getStatus().equals("pending")) {
            builder.setNegativeButton("❌ Отменить", (dialog, which) -> {
                cancelOrder(order.getId());
            });
        }

        builder.show();
    }

    private void cancelOrder(String orderId) {
        firebaseHelper.getOrdersRef().child(orderId).child("status")
                .setValue("cancelled")
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "✅ Заказ отменен", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "❌ Ошибка отмены", Toast.LENGTH_SHORT).show();
                });
    }
}