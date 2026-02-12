package com.example.orderapp.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseHelper {
    private static FirebaseHelper instance;
    private FirebaseAuth auth;
    private FirebaseDatabase database;

    private FirebaseHelper() {
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
    }

    public static FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public DatabaseReference getUsersRef() {
        return database.getReference("users");
    }

    public DatabaseReference getProductsRef() {
        return database.getReference("products");
    }

    // ДОБАВЬ ЭТОТ МЕТОД:
    public DatabaseReference getMenuRef() {
        return database.getReference("menu"); // или "products" - как у тебя в базе
    }

    public DatabaseReference getOrdersRef() {
        return database.getReference("orders");
    }

    public DatabaseReference getCafeRef() {
        return database.getReference("cafe");
    }
}