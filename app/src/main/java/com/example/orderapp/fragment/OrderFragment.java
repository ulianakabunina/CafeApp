package com.example.orderapp.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.adapter.OrderAdapter;
import com.example.orderapp.model.Order;
import com.example.orderapp.utils.FirebaseHelper;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class OrderFragment extends Fragment {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private Spinner spinnerFilter;
    private FirebaseHelper firebaseHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order, container, false);

        firebaseHelper = FirebaseHelper.getInstance();

        recyclerView = view.findViewById(R.id.recyclerView);
        spinnerFilter = view.findViewById(R.id.spinnerFilter);

        setupRecyclerView();
        setupSpinner();
        loadOrders();

        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderAdapter(orderList, order -> {
            // Обработка клика по заказу - изменение статуса
            showStatusDialog(order);
        });
        recyclerView.setAdapter(adapter);
    }

    private void setupSpinner() {
        // Массив статусов для фильтрации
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
                    // "Все заказы" - показываем все
                    adapter.updateList(orderList);
                } else {
                    // Фильтруем по статусу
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

    private void loadOrders() {
        firebaseHelper.getOrdersRef().addValueEventListener(new ValueEventListener() {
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

    private void showStatusDialog(Order order) {
        String[] statuses = {"pending", "accepted", "preparing", "ready", "completed", "cancelled"};
        String[] displayStatuses = {"⏳ Ожидает", "✅ Принят", "👨‍🍳 Готовится", "🚀 Готов", "🏁 Завершен", "❌ Отменен"};

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle("Изменить статус заказа");
        builder.setItems(displayStatuses, (dialog, which) -> {
            updateOrderStatus(order.getId(), statuses[which]);
        });
        builder.setNegativeButton("Отмена", null);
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