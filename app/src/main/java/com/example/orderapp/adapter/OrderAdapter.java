package com.example.orderapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.model.Order;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private List<Order> orderList;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(List<Order> orderList, OnOrderClickListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orderList.get(position);

        // Устанавливаем данные
        holder.tvOrderId.setText("Заказ #" + getShortId(order.getId()));
        holder.tvStatus.setText(order.getStatusWithEmoji());
        holder.tvStatus.setBackgroundResource(getStatusBackground(order.getStatus()));

        holder.tvCustomerName.setText("👤 " + (order.getUserName() != null ? order.getUserName() : "Клиент"));
        holder.tvCustomerEmail.setText("📧 " + (order.getUserEmail() != null ? order.getUserEmail() : ""));
        holder.tvTime.setText("🕐 " + order.getFormattedOrderTime());
        holder.tvTotal.setText("💰 Итого: " + String.format("%.2f руб.", order.getTotalPrice()));

        // Товары
        int itemsCount = order.getItems() != null ? order.getItems().size() : 0;
        holder.tvItemsCount.setText("🍽️ Товаров: " + itemsCount);

        // Предзаказ
        if (order.isPreorder() && order.getDesiredTime() != null) {
            holder.tvPreorder.setText("⏰ На " + order.getFormattedDesiredTime());
            holder.tvPreorder.setVisibility(View.VISIBLE);
        } else {
            holder.tvPreorder.setVisibility(View.GONE);
        }

        // Примечание
        if (order.getNotes() != null && !order.getNotes().isEmpty()) {
            holder.tvNotes.setText("📝 " + order.getNotes());
            holder.tvNotes.setVisibility(View.VISIBLE);
        } else {
            holder.tvNotes.setVisibility(View.GONE);
        }

        // Обработчик клика
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onOrderClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public void updateList(List<Order> newList) {
        orderList = newList;
        notifyDataSetChanged();
    }

    private String getShortId(String id) {
        if (id == null || id.length() < 8) return "00000000";
        return id.substring(0, 8);
    }

    private int getStatusBackground(String status) {
        switch (status) {
            case "pending": return R.drawable.status_pending_bg;
            case "accepted": return R.drawable.status_accepted_bg;
            case "preparing": return R.drawable.status_preparing_bg;
            case "ready": return R.drawable.status_ready_bg;
            case "completed": return R.drawable.status_completed_bg;
            case "cancelled": return R.drawable.status_cancelled_bg;
            default: return R.drawable.status_pending_bg;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvStatus, tvCustomerName, tvCustomerEmail, tvTime;
        TextView tvPreorder, tvItemsCount, tvTotal, tvNotes;

        ViewHolder(View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvCustomerEmail = itemView.findViewById(R.id.tvCustomerEmail);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvPreorder = itemView.findViewById(R.id.tvPreorder);
            tvItemsCount = itemView.findViewById(R.id.tvItemsCount);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvNotes = itemView.findViewById(R.id.tvNotes);
        }
    }
}