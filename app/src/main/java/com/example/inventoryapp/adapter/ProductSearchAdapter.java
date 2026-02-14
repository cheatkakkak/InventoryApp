package com.example.inventoryapp.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.inventoryapp.R;
import com.example.inventoryapp.model.Product;
import java.util.List;

public class ProductSearchAdapter extends ArrayAdapter<Product> {

    private final Context context;
    private final List<Product> products;

    public ProductSearchAdapter(Context context, List<Product> products) {
        super(context, 0, products);
        this.context = context;
        this.products = products;
    }

    @SuppressLint("DefaultLocale")
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_product_search, parent, false);
            holder = new ViewHolder();
            holder.ivProductImage = convertView.findViewById(R.id.ivProductImage);
            holder.tvProductName = convertView.findViewById(R.id.tvProductName);
            holder.tvSku = convertView.findViewById(R.id.tvSku);
            holder.tvQuantity = convertView.findViewById(R.id.tvQuantity);
            holder.tvPrice = convertView.findViewById(R.id.tvPrice);
            holder.ivLowStock = convertView.findViewById(R.id.ivLowStock);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Product product = products.get(position);

        holder.tvProductName.setText(product.getName());
        holder.tvSku.setText(context.getString(R.string.product_sku, product.getSku()));
        holder.tvQuantity.setText(context.getString(R.string.product_quantity, product.getQuantity()));
        holder.tvPrice.setText(context.getString(R.string.product_price, product.getPrice()));

        // Show low stock warning
        if (product.isLowStock()) {
            holder.ivLowStock.setVisibility(View.VISIBLE);
        } else {
            holder.ivLowStock.setVisibility(View.GONE);
        }

        return convertView;
    }

    @Override
    public int getCount() {
        return products.size();
    }

    @Nullable
    @Override
    public Product getItem(int position) {
        return products.get(position);
    }

    static class ViewHolder {
        ImageView ivProductImage;
        TextView tvProductName;
        TextView tvSku;
        TextView tvQuantity;
        TextView tvPrice;
        ImageView ivLowStock;
    }
}
