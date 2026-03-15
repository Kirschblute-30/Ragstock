package com.example.inventorydashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

public class HomeFragment extends Fragment {

    private TextView tvTotalStockValue;
    private TextView tvLowStockCount;
    private ProductViewModel productViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvTotalStockValue = view.findViewById(R.id.tv_total_stock_value);
        tvLowStockCount = view.findViewById(R.id.tv_low_stock_count);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            if (products == null) {
                return;
            }

            double totalStockValue = 0;
            int lowStockCount = 0;

            for (Product product : products) {
                totalStockValue += product.getPrice() * product.getStockCount();
                if (product.isLowStock()) {
                    lowStockCount++;
                }
            }

            tvTotalStockValue.setText("₱ " + String.format("%,.0f", totalStockValue));
            tvLowStockCount.setText(String.valueOf(lowStockCount));
        });

        return view;
    }
}