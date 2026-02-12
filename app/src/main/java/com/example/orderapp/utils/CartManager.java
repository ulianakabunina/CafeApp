package com.example.orderapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.orderapp.model.CartItem;
import com.example.orderapp.model.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class CartManager {
    private static CartManager instance;
    private SharedPreferences prefs;
    private List<CartItem> cartItems;
    private static final String CART_PREFS = "cart_prefs";
    private static final String CART_ITEMS_COUNT = "cart_count";
    private static final String CART_PREFIX = "cart_item_";

    private CartManager(Context context) {
        prefs = context.getSharedPreferences(CART_PREFS, Context.MODE_PRIVATE);
        cartItems = new ArrayList<>();
        loadCart();
    }

    public static synchronized CartManager getInstance(Context context) {
        if (instance == null) {
            instance = new CartManager(context.getApplicationContext());
        }
        return instance;
    }

    // Добавить товар в корзину
    public void addToCart(Product product, int quantity) {
        boolean found = false;
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }
        if (!found) {
            cartItems.add(new CartItem(product, quantity));
        }
        saveCart();
    }

    // Удалить товар из корзины
    public void removeFromCart(int position) {
        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
            saveCart();
        }
    }

    // Изменить количество товара
    public void updateQuantity(int position, int newQuantity) {
        if (position >= 0 && position < cartItems.size()) {
            if (newQuantity <= 0) {
                cartItems.remove(position);
            } else {
                cartItems.get(position).setQuantity(newQuantity);
            }
            saveCart();
        }
    }

    // Получить все товары в корзине
    public List<CartItem> getCartItems() {
        return cartItems;
    }

    // Очистить корзину
    public void clearCart() {
        cartItems.clear();
        saveCart();
    }

    // Получить общую сумму
    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        return total;
    }

    // Получить количество товаров
    public int getItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }

    // Сохранить корзину в SharedPreferences (без Gson)
    private void saveCart() {
        SharedPreferences.Editor editor = prefs.edit();

        // Сохраняем количество товаров
        editor.putInt(CART_ITEMS_COUNT, cartItems.size());

        // Сохраняем каждый товар
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            Product product = item.getProduct();

            // Формат: productId|name|description|price|category|available|quantity
            String itemData = product.getId() + "|" +
                    product.getName() + "|" +
                    product.getDescription() + "|" +
                    product.getPrice() + "|" +
                    product.getCategory() + "|" +
                    product.isAvailable() + "|" +
                    item.getQuantity();

            editor.putString(CART_PREFIX + i, itemData);
        }

        // Удаляем старые записи, если товаров стало меньше
        for (int i = cartItems.size(); i < prefs.getInt(CART_ITEMS_COUNT, 0); i++) {
            editor.remove(CART_PREFIX + i);
        }

        editor.apply();
    }

    // Загрузить корзину из SharedPreferences (без Gson)
    private void loadCart() {
        cartItems.clear();

        int count = prefs.getInt(CART_ITEMS_COUNT, 0);

        for (int i = 0; i < count; i++) {
            String itemData = prefs.getString(CART_PREFIX + i, "");
            if (!itemData.isEmpty()) {
                StringTokenizer st = new StringTokenizer(itemData, "|");

                if (st.countTokens() >= 7) {
                    try {
                        String productId = st.nextToken();
                        String name = st.nextToken();
                        String description = st.nextToken();
                        double price = Double.parseDouble(st.nextToken());
                        String category = st.nextToken();
                        boolean available = Boolean.parseBoolean(st.nextToken());
                        int quantity = Integer.parseInt(st.nextToken());

                        Product product = new Product(name, description, price);
                        product.setId(productId);
                        product.setCategory(category);
                        product.setAvailable(available);

                        cartItems.add(new CartItem(product, quantity));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}