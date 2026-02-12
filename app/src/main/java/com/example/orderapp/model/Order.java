package com.example.orderapp.model;

import java.util.HashMap;
import java.util.Map;

public class Order {
    private String id;
    private String userId;
    private String userName;
    private String userEmail;
    private Map<String, Integer> items;
    private double totalPrice;
    private String status;
    private Object orderTime;     // ИЗМЕНЕНО: было Long, стало Object
    private Object desiredTime;   // ИЗМЕНЕНО: было Long, стало Object
    private boolean isPreorder;
    private String notes;
    private String cafeId;
    private String cafeName;

    public Order() {
        this.items = new HashMap<>();
        this.status = "pending";
        this.orderTime = System.currentTimeMillis();
        this.isPreorder = false;
        this.totalPrice = 0.0;
    }

    public Order(String userId, String userName, String userEmail) {
        this();
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public Map<String, Integer> getItems() { return items; }
    public void setItems(Map<String, Integer> items) { this.items = items; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Object getOrderTime() { return orderTime; }
    public void setOrderTime(Object orderTime) { this.orderTime = orderTime; }

    public Object getDesiredTime() { return desiredTime; }
    public void setDesiredTime(Object desiredTime) {
        this.desiredTime = desiredTime;
        this.isPreorder = true;
    }

    public boolean isPreorder() { return isPreorder; }
    public void setPreorder(boolean preorder) { isPreorder = preorder; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCafeId() { return cafeId; }
    public void setCafeId(String cafeId) { this.cafeId = cafeId; }

    public String getCafeName() { return cafeName; }
    public void setCafeName(String cafeName) { this.cafeName = cafeName; }

    // Вспомогательные методы для работы с датой
    public long getOrderTimeMillis() {
        if (orderTime instanceof Long) {
            return (Long) orderTime;
        } else if (orderTime instanceof Double) {
            return ((Double) orderTime).longValue();
        } else {
            return System.currentTimeMillis();
        }
    }

    public long getDesiredTimeMillis() {
        if (desiredTime instanceof Long) {
            return (Long) desiredTime;
        } else if (desiredTime instanceof Double) {
            return ((Double) desiredTime).longValue();
        } else {
            return 0;
        }
    }

    public String getFormattedOrderTime() {
        return formatTime(getOrderTimeMillis());
    }

    public String getFormattedDesiredTime() {
        if (getDesiredTimeMillis() == 0) return "";
        return formatTime(getDesiredTimeMillis());
    }

    private String formatTime(long millis) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm");
        return sdf.format(new java.util.Date(millis));
    }

    public String getStatusWithEmoji() {
        switch (status) {
            case "pending": return "⏳ Ожидает";
            case "accepted": return "✅ Принят";
            case "preparing": return "👨‍🍳 Готовится";
            case "ready": return "🚀 Готов";
            case "completed": return "🏁 Завершен";
            case "cancelled": return "❌ Отменен";
            default: return status;
        }
    }
}