package com.example.orderapp.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.adapter.ProductAdminAdapter;
import com.example.orderapp.model.Product;
import com.example.orderapp.utils.FirebaseHelper;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class MenuFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProductAdminAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private Button btnAddProduct;
    private FirebaseHelper firebaseHelper;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu, container, false);

        firebaseHelper = FirebaseHelper.getInstance();

        recyclerView = view.findViewById(R.id.recyclerView);
        btnAddProduct = view.findViewById(R.id.btnAddProduct);

        setupRecyclerView();
        loadProducts();

        btnAddProduct.setOnClickListener(v -> showAddProductDialog());

        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ProductAdminAdapter(productList, product -> {
            // Редактирование продукта
            showEditProductDialog(product);
        }, product -> {
            // Удаление продукта
            deleteProduct(product.getId());
        });
        recyclerView.setAdapter(adapter);
    }

    private void loadProducts() {
        firebaseHelper.getProductsRef().addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                productList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    Product product = snapshot.getValue(Product.class);
                    if (product != null) {
                        product.setId(snapshot.getKey());
                        productList.add(product);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(getContext(), "Ошибка загрузки меню", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddProductDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle("➕ Добавить блюдо");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        builder.setView(dialogView);

        android.widget.EditText etName = dialogView.findViewById(R.id.etName);
        android.widget.EditText etDescription = dialogView.findViewById(R.id.etDescription);
        android.widget.EditText etPrice = dialogView.findViewById(R.id.etPrice);
        android.widget.EditText etCategory = dialogView.findViewById(R.id.etCategory);

        builder.setPositiveButton("Добавить", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String category = etCategory.getText().toString().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(getContext(), "Заполните название и цену", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                addProduct(name, description, price, category);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Некорректная цена", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showEditProductDialog(Product product) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle("✏️ Редактировать блюдо");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        builder.setView(dialogView);

        android.widget.EditText etName = dialogView.findViewById(R.id.etName);
        android.widget.EditText etDescription = dialogView.findViewById(R.id.etDescription);
        android.widget.EditText etPrice = dialogView.findViewById(R.id.etPrice);
        android.widget.EditText etCategory = dialogView.findViewById(R.id.etCategory);

        // Заполняем текущие данные
        etName.setText(product.getName());
        etDescription.setText(product.getDescription());
        etPrice.setText(String.valueOf(product.getPrice()));
        etCategory.setText(product.getCategory());

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String category = etCategory.getText().toString().trim();

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(getContext(), "Заполните название и цену", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double price = Double.parseDouble(priceStr);
                updateProduct(product.getId(), name, description, price, category);
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Некорректная цена", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void addProduct(String name, String description, double price, String category) {
        String productId = firebaseHelper.getProductsRef().push().getKey();
        Product product = new Product(name, description, price);
        product.setCategory(category);
        product.setAvailable(true);

        firebaseHelper.getProductsRef().child(productId)
                .setValue(product)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "✅ Блюдо добавлено", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "❌ Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateProduct(String productId, String name, String description, double price, String category) {
        firebaseHelper.getProductsRef().child(productId).child("name").setValue(name);
        firebaseHelper.getProductsRef().child(productId).child("description").setValue(description);
        firebaseHelper.getProductsRef().child(productId).child("price").setValue(price);
        firebaseHelper.getProductsRef().child(productId).child("category").setValue(category);

        Toast.makeText(getContext(), "✅ Блюдо обновлено", Toast.LENGTH_SHORT).show();
    }

    private void deleteProduct(String productId) {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Удаление")
                .setMessage("Удалить это блюдо?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    firebaseHelper.getProductsRef().child(productId).removeValue()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "🗑️ Блюдо удалено", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "❌ Ошибка удаления", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}