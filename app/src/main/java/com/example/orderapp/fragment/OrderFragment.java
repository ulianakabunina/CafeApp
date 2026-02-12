package com.example.orderapp.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.adapter.OrderAdapter;
import com.example.orderapp.model.Order;
import com.example.orderapp.model.Product;
import com.example.orderapp.utils.FirebaseHelper;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderFragment extends Fragment {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private Spinner spinnerFilter;
    private FirebaseHelper firebaseHelper;
    private Map<String, Product> productCache = new HashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order, container, false);

        firebaseHelper = FirebaseHelper.getInstance();

        recyclerView = view.findViewById(R.id.recyclerView);
        spinnerFilter = view.findViewById(R.id.spinnerFilter);

        setupRecyclerView();
        setupSpinner();
        loadProducts();
        loadOrders();

        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderAdapter(orderList, order -> {
            showOrderDetails(order);
        });
        recyclerView.setAdapter(adapter);
    }

    private void setupSpinner() {
        String[] statusArray = {"Все заказы", "⏳ Ожидает", "✅ Принят", "👨‍🍳 Готовится", "🚀 Готов", "🏁 Завершен", "❌ Отменен"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_spinner_item,
                statusArray
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(spinnerAdapter);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    adapter.updateList(orderList);
                } else {
                    filterOrders(getStatusFromDisplayText(statusArray[position]));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private String getStatusFromDisplayText(String displayText) {
        switch (displayText) {
            case "⏳ Ожидает": return "pending";
            case "✅ Принят": return "accepted";
            case "👨‍🍳 Готовится": return "preparing";
            case "🚀 Готов": return "ready";
            case "🏁 Завершен": return "completed";
            case "❌ Отменен": return "cancelled";
            default: return "";
        }
    }

    private void loadProducts() {
        firebaseHelper.getProductsRef().addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                productCache.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        product.setId(snapshot.getKey());
                        productCache.put(snapshot.getKey(), product);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(getContext(), "❌ Ошибка загрузки товаров", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadOrders() {
        firebaseHelper.getOrdersRef().addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                orderList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    try {
                        Order order = snapshot.getValue(Order.class);
                        if (order != null) {
                            // Исправляем время, если оно пришло в неправильном формате
                            if (order.getOrderTime() == null || order.getOrderTime() instanceof HashMap) {
                                order.setOrderTime(System.currentTimeMillis());
                            }
                            if (order.getDesiredTime() instanceof HashMap) {
                                order.setDesiredTime(null);
                            }
                            order.setId(snapshot.getKey());
                            orderList.add(order);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(getContext(), "❌ Ошибка загрузки заказов", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterOrders(String status) {
        List<Order> filtered = new ArrayList<>();
        for (Order order : orderList) {
            if (order.getStatus().equals(status)) {
                filtered.add(order);
            }
        }
        adapter.updateList(filtered);
    }

    private void showOrderDetails(Order order) {
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(getContext());

        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_order_details, null);
        builder.setView(dialogView);

        TextView tvOrderId = dialogView.findViewById(R.id.tvOrderId);
        TextView tvCustomer = dialogView.findViewById(R.id.tvCustomer);
        TextView tvStatus = dialogView.findViewById(R.id.tvStatus);
        TextView tvTime = dialogView.findViewById(R.id.tvTime);
        TextView tvPreorder = dialogView.findViewById(R.id.tvPreorder);
        TextView tvItemsList = dialogView.findViewById(R.id.tvItemsList);
        TextView tvTotal = dialogView.findViewById(R.id.tvTotal);
        TextView tvNotes = dialogView.findViewById(R.id.tvNotes);

        String shortId = order.getId() != null && order.getId().length() > 8 ?
                order.getId().substring(0, 8) : "00000000";
        tvOrderId.setText("Заказ #" + shortId);
        tvCustomer.setText("👤 " + order.getUserName() + "\n📧 " + order.getUserEmail());
        tvStatus.setText("📦 Статус: " + order.getStatusWithEmoji());
        tvTime.setText("🕐 Заказ: " + order.getFormattedOrderTime());

        if (order.isPreorder() && order.getDesiredTime() != null) {
            tvPreorder.setVisibility(View.VISIBLE);
            tvPreorder.setText("⏰ Предзаказ на: " + order.getFormattedDesiredTime());
        } else {
            tvPreorder.setVisibility(View.GONE);
        }

        StringBuilder itemsText = new StringBuilder();
        double calculatedTotal = 0;

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
                String productId = entry.getKey();
                int quantity = entry.getValue();

                Product product = productCache.get(productId);
                if (product != null) {
                    String productName = product.getName();
                    double price = product.getPrice();
                    double subtotal = price * quantity;
                    calculatedTotal += subtotal;

                    itemsText.append("• ")
                            .append(productName)
                            .append(" × ").append(quantity)
                            .append(" = ").append(String.format("%.2f", subtotal))
                            .append(" руб.\n");
                } else {
                    itemsText.append("• Товар ID: ")
                            .append(productId.substring(0, Math.min(6, productId.length())))
                            .append(" × ").append(quantity)
                            .append(" шт.\n");
                }
            }
        } else {
            itemsText.append("❌ Нет товаров в заказе");
        }

        tvItemsList.setText(itemsText.toString());

        double displayTotal = order.getTotalPrice() > 0 ? order.getTotalPrice() : calculatedTotal;
        tvTotal.setText("💰 ИТОГО: " + String.format("%.2f", displayTotal) + " руб.");

        if (order.getNotes() != null && !order.getNotes().isEmpty()) {
            tvNotes.setVisibility(View.VISIBLE);
            tvNotes.setText("📝 Примечание: " + order.getNotes());
        } else {
            tvNotes.setVisibility(View.GONE);
        }

        // Кнопки управления статусом
        if (!"completed".equals(order.getStatus()) && !"cancelled".equals(order.getStatus())) {
            builder.setPositiveButton("✅ Принять", (dialog, which) -> {
                updateOrderStatus(order.getId(), "accepted");
            });

            builder.setNeutralButton("👨‍🍳 Готовится", (dialog, which) -> {
                updateOrderStatus(order.getId(), "preparing");
            });

            builder.setNegativeButton("🚀 Готов", (dialog, which) -> {
                updateOrderStatus(order.getId(), "ready");
            });
        } else if ("ready".equals(order.getStatus())) {
            builder.setPositiveButton("🏁 Завершить", (dialog, which) -> {
                updateOrderStatus(order.getId(), "completed");
            });
            builder.setNegativeButton("Закрыть", null);
        } else {
            builder.setPositiveButton("Закрыть", null);
        }

        // Кнопка отмены для неотмененных заказов
        if (!"cancelled".equals(order.getStatus()) && !"completed".equals(order.getStatus())) {
            builder.setNeutralButton("❌ Отменить", (dialog, which) -> {
                updateOrderStatus(order.getId(), "cancelled");
            });
        }

        builder.show();
    }

    private void updateOrderStatus(String orderId, String newStatus) {
        firebaseHelper.getOrdersRef().child(orderId).child("status")
                .setValue(newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "✅ Статус обновлен", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "❌ Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}