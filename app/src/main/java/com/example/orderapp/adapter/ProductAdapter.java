package com.example.orderapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.orderapp.R;
import com.example.orderapp.model.Product;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<Product> productList;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(List<Product> productList, OnProductClickListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvName.setText(product.getName());
        holder.tvDescription.setText(product.getDescription());
        holder.tvPrice.setText(String.format("%.2f руб.", product.getPrice()));

        // Устанавливаем смайлик в зависимости от категории или названия
        holder.tvEmoji.setText(getEmojiForProduct(product));

        // Обработчик клика на кнопку добавления
        holder.btnAdd.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product);
            }
        });
    }

    private String getEmojiForProduct(Product product) {
        String name = product.getName().toLowerCase();
        String category = product.getCategory() != null ? product.getCategory().toLowerCase() : "";

        // Определяем эмодзи по названию или категории
        if (name.contains("кофе") || name.contains("чай") || name.contains("сок") ||
                name.contains("напиток") || category.contains("напитки")) {
            return "☕";
        } else if (name.contains("бургер") || name.contains("сэндвич") || name.contains("гамбургер")) {
            return "🍔";
        } else if (name.contains("пицца")) {
            return "🍕";
        } else if (name.contains("салат") || category.contains("салаты")) {
            return "🥗";
        } else if (name.contains("суп")) {
            return "🍜";
        } else if (name.contains("картош") || name.contains("фри")) {
            return "🍟";
        } else if (name.contains("десерт") || name.contains("торт") || name.contains("пирож") ||
                name.contains("морожен") || category.contains("десерты")) {
            return "🍰";
        } else if (name.contains("шашлык") || name.contains("стейк") || name.contains("мясо")) {
            return "🍖";
        } else if (name.contains("рыба") || name.contains("суши")) {
            return "🍣";
        } else if (name.contains("куриц") || name.contains("цыплен")) {
            return "🍗";
        } else if (name.contains("блин") || name.contains("панкейк")) {
            return "🥞";
        } else if (name.contains("яйц") || name.contains("омлет") || category.contains("завтраки")) {
            return "🍳";
        } else if (name.contains("сыр")) {
            return "🧀";
        } else if (name.contains("пиво") || name.contains("алкоголь")) {
            return "🍺";
        } else if (name.contains("вода") || name.contains("лимонад")) {
            return "🥤";
        } else if (name.contains("морков") || name.contains("овощ")) {
            return "🥕";
        } else if (name.contains("фрукт") || name.contains("яблоко") || name.contains("банан")) {
            return "🍎";
        } else if (name.contains("мороженое")) {
            return "🍦";
        } else if (name.contains("попкорн")) {
            return "🍿";
        } else if (name.contains("пончик") || name.contains("донат")) {
            return "🍩";
        } else if (name.contains("шоколад") || name.contains("конфет")) {
            return "🍫";
        } else if (name.contains("мед")) {
            return "🍯";
        } else if (name.contains("хлеб") || name.contains("булка")) {
            return "🍞";
        } else if (name.contains("ягода") || name.contains("клубник")) {
            return "🍓";
        }

        // Смайлик по умолчанию
        return "🍽️";
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName, tvDescription, tvPrice;
        View btnAdd;

        ViewHolder(View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvDescription = itemView.findViewById(R.id.tvProductDescription);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}