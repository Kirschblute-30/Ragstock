package com.example.inventorydashboard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private List<Product> productList;
    private final OnProductClickListener listener;

    public ProductAdapter(List<Product> productList, OnProductClickListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    public void setProducts(List<Product> productList) {
        this.productList = productList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.bind(product, listener);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvCategory, tvPrice, tvStatus, tvStockLeft;
        MaterialCardView cvStatus;
        ImageView ivStatusIcon;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tv_product_name);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvStockLeft = itemView.findViewById(R.id.tv_stock_left);
            cvStatus = itemView.findViewById(R.id.cv_status);
            ivStatusIcon = itemView.findViewById(R.id.iv_status_icon);
        }

        public void bind(final Product product, final OnProductClickListener listener) {
            tvProductName.setText(product.getName());
            tvCategory.setText(product.getCategory() + "  •  " + product.getUnit());
            tvPrice.setText("₱" + (int)product.getPrice());
            tvStockLeft.setText(product.getStockLabel());

            if (product.isLowStock()) {
                cvStatus.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.warning_light));
                tvStatus.setText("Low Stock");
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.warning));
                ivStatusIcon.setImageResource(R.drawable.ic_warning);
                ivStatusIcon.setColorFilter(ContextCompat.getColor(itemView.getContext(), R.color.warning));
            } else {
                cvStatus.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.success_light));
                tvStatus.setText("In Stock");
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.success));
                ivStatusIcon.setImageResource(R.drawable.ic_check);
                ivStatusIcon.setColorFilter(ContextCompat.getColor(itemView.getContext(), R.color.success));
            }

            itemView.setOnClickListener(v -> listener.onProductClick(product));
        }
    }
}