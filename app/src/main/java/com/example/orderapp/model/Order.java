package com.example.orderapp.model;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Order {
    private String id;
    private String userId;
    private String userName;
    private String userEmail;
    private Map<String, Integer> items; // productId -> quantity
    private double totalPrice;
    private String status; // "pending", "accepted", "preparing", "ready", "completed", "cancelled"
    private Date orderTime;
    private Date desiredTime; // для предзаказа
    private boolean isPreorder;
    private String notes;
    private String cafeId;
    private String cafeName;

    public Order() {
        this.items = new HashMap<>();
        this.status = "pending";
        this.orderTime = new Date();
        this.isPreorder = false;
    }

    public Order(String userId, String userName, String userEmail) {
        this();
        this.userId = userId;
        this.userName = userName;
        this.userEmail = userEmail;
    }

    // Геттеры и сеттеры
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Map<String, Integer> getItems() {
        return items;
    }

    public void setItems(Map<String, Integer> items) {
        this.items = items;
        calculateTotal();
    }

    public void addItem(String productId, int quantity) {
        if (this.items == null) {
            this.items = new HashMap<>();
        }
        this.items.put(productId, quantity);
        calculateTotal();
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    private void calculateTotal() {
        // Этот метод должен вызываться после получения данных о продуктах
        // Здесь просто сбрасываем на 0, реальный расчет будет в другом месте
        this.totalPrice = 0;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    public Date getDesiredTime() {
        return desiredTime;
    }

    public void setDesiredTime(long desiredTime) {
        this.desiredTime = new Date(desiredTime);
        this.isPreorder = true;
    }

    public boolean isPreorder() {
        return isPreorder;
    }

    public void setPreorder(boolean preorder) {
        isPreorder = preorder;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCafeId() {
        return cafeId;
    }

    public void setCafeId(String cafeId) {
        this.cafeId = cafeId;
    }

    public String getCafeName() {
        return cafeName;
    }

    public void setCafeName(String cafeName) {
        this.cafeName = cafeName;
    }

    // Вспомогательные методы
    public String getFormattedOrderTime() {
        if (orderTime == null) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm");
        return sdf.format(orderTime);
    }

    public String getFormattedDesiredTime() {
        if (desiredTime == null) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm");
        return sdf.format(desiredTime);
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